package com.duy.tools;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Simple repository-local toolchain manager.
 *
 * Expected layout for embedded toolchains:
 *   third_party/jdk/<version>/bin/javac
 *   third_party/ndk/<version>/toolchains/.../bin/clang++
 *
 * The manager is offline-only: installToolchainFromArchive() expects a local
 * zip/tar file the user provided (no downloads).
 */
public class ToolchainManager {
    private final Path repoRoot;
    private final Path thirdPartyDir;
    private final Path configFile;

    public ToolchainManager(Path repoRoot) {
        this.repoRoot = repoRoot;
        this.thirdPartyDir = repoRoot.resolve("third_party");
        this.configFile = repoRoot.resolve("config").resolve("toolchains.json");
        try {
            Files.createDirectories(thirdPartyDir);
            Files.createDirectories(configFile.getParent());
            if (!Files.exists(configFile)) {
                // create default config
                Files.write(configFile, Collections.singleton("{\"selectedJdk\":\"\",\"selectedNdk\":\"\"}")).
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<String> discoverEmbeddedJdks() {
        List<String> jdks = new ArrayList<>();
        Path jdkRoot = thirdPartyDir.resolve("jdk");
        if (Files.exists(jdkRoot) && Files.isDirectory(jdkRoot)) {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(jdkRoot)) {
                for (Path p : ds) {
                    if (Files.isDirectory(p) && Files.exists(p.resolve("bin").resolve("javac"))) {
                        jdks.add(p.getFileName().toString());
                    }
                }
            } catch (IOException ignored) { }
        }
        return jdks;
    }

    public List<String> discoverEmbeddedNdks() {
        List<String> ndks = new ArrayList<>();
        Path ndkRoot = thirdPartyDir.resolve("ndk");
        if (Files.exists(ndkRoot) && Files.isDirectory(ndkRoot)) {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(ndkRoot)) {
                for (Path p : ds) {
                    if (Files.isDirectory(p)) {
                        // quick heuristic: check for any clang++ in subtree
                        boolean found = Files.walk(p)
                                .filter(Files::isRegularFile)
                                .anyMatch(f -> f.getFileName().toString().startsWith("clang++") || f.getFileName().toString().equals("clang"));
                        if (found) ndks.add(p.getFileName().toString());
                    }
                }
            } catch (IOException ignored) { }
        }
        return ndks;
    }

    /**
     * Install a toolchain archive into third_party/<type>/<name>.
     * The archive must be a zip file. Extraction is local only.
     */
    public void installToolchainFromZip(Path archiveZip, String type, String destName) throws IOException {
        if (!Files.exists(archiveZip) || !archiveZip.toString().endsWith(".zip")) {
            throw new IllegalArgumentException("Only zip archives supported for now and file must exist");
        }
        Path destRoot = thirdPartyDir.resolve(type).resolve(destName);
        if (Files.exists(destRoot)) {
            throw new IOException("Destination already exists: " + destRoot);
        }
        Files.createDirectories(destRoot.getParent());
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(Files.newInputStream(archiveZip)))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path out = destRoot.resolve(entry.getName()).normalize();
                if (!out.startsWith(destRoot)) throw new IOException("Zip entry outside destination");
                if (entry.isDirectory()) {
                    Files.createDirectories(out);
                } else {
                    Files.createDirectories(out.getParent());
                    try (OutputStream os = Files.newOutputStream(out)) {
                        byte[] buf = new byte[8192];
                        int r;
                        while ((r = zis.read(buf)) != -1) os.write(buf, 0, r);
                    }
                    // Try to preserve executable bit on *nix for bins
                    if (entry.getName().startsWith("bin/") || entry.getName().contains("/bin/")) {
                        out.toFile().setExecutable(true, false);
                    }
                }
            }
        }
    }

    public Path findJavacForJdk(String jdkName) {
        Path p = thirdPartyDir.resolve("jdk").resolve(jdkName).resolve("bin").resolve("javac");
        if (Files.exists(p)) return p;
        // also allow javac.exe on Windows
        Path pexe = thirdPartyDir.resolve("jdk").resolve(jdkName).resolve("bin").resolve("javac.exe");
        if (Files.exists(pexe)) return pexe;
        return null;
    }

    public Path findClangPPForNdk(String ndkName) throws IOException {
        Path root = thirdPartyDir.resolve("ndk").resolve(ndkName);
        if (!Files.exists(root)) return null;
        try {
            return Files.walk(root)
                    .filter(Files::isRegularFile)
                    .filter(f -> f.getFileName().toString().startsWith("clang++") ||
                                 f.getFileName().toString().equals("clang"))
                    .findFirst().orElse(null);
        } catch (IOException e) {
            throw e;
        }
    }

    // Settings helpers (simple key -> value store). Could be improved to JSON lib.
    public void saveSelectedToolchains(String selectedJdk, String selectedNdk) throws IOException {
        String json = "{\"selectedJdk\":\"" + escape(selectedJdk) + "\",\"selectedNdk\":\"" + escape(selectedNdk) + "\"}";
        Files.write(configFile, json.getBytes("UTF-8"), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public Map<String,String> loadSelectedToolchains() throws IOException {
        Map<String,String> map = new HashMap<>();
        if (!Files.exists(configFile)) return map;
        String s = new String(Files.readAllBytes(configFile), "UTF-8");
        // very small hand-rolled parse; acceptable for the tiny file shape we use
        String jdk = extractJsonValue(s, "selectedJdk");
        String ndk = extractJsonValue(s, "selectedNdk");
        map.put("selectedJdk", jdk);
        map.put("selectedNdk", ndk);
        return map;
    }

    private static String extractJsonValue(String json, String key) {
        String pat = \"\" + key + \"\"\s*:\s*\"\";
        int i = json.indexOf(pat);
        if (i < 0) return \"\";
        i += pat.length();
        int j = json.indexOf('\"', i);
        if (j < 0) return \"\";
        return json.substring(i, j);
    }

    private static String escape(String s) {
        if (s == null) return \"\";
        return s.replace("\"", "\\\"");
    }

    // Usage helpers (example)
    public static void main(String[] args) throws Exception {
        Path repoRoot = Paths.get(".").toAbsolutePath().normalize();
        ToolchainManager m = new ToolchainManager(repoRoot);
        System.out.println("Embedded JDKs: " + m.discoverEmbeddedJdks());
        System.out.println("Embedded NDKs: " + m.discoverEmbeddedNdks());
    }
}