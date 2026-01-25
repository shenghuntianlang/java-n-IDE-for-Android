package com.sun.tools.javac.jvm;

import java.util.HashMap;
import java.util.Map;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Options;

/**
 * Classfile version target enumeration. Extended to support modern targets
 * up to Java 22 (major version 66).
 */
public enum Target {
    JDK1_1("1.1", 45, 3),
    JDK1_2("1.2", 46, 0),
    JDK1_3("1.3", 47, 0),
    JDK1_4("1.4", 48, 0),
    JDK1_5("1.5", 49, 0),
    JDK1_6("1.6", 50, 0),
    JDK1_7("1.7", 51, 0),
    JDK1_8("1.8", 52, 0),
    JDK1_9("9", 53, 0),
    JDK1_10("10", 54, 0),
    JDK1_11("11", 55, 0),
    JDK1_12("12", 56, 0),
    JDK1_13("13", 57, 0),
    JDK1_14("14", 58, 0),
    JDK1_15("15", 59, 0),
    JDK1_16("16", 60, 0),
    JDK1_17("17", 61, 0),
    JDK1_18("18", 62, 0),
    JDK1_19("19", 63, 0),
    JDK1_20("20", 64, 0),
    JDK1_21("21", 65, 0),
    JDK1_22("22", 66, 0);

    private static final Context.Key<Target> targetKey = new Context.Key<Target>();

    public static Target instance(Context context) {
        Target instance = context.get(targetKey);
        if (instance == null) {
            Options options = Options.instance(context);
            String targetString = options.get(TARGET);
            if (targetString != null) instance = lookup(targetString);
            if (instance == null) instance = DEFAULT;
            context.put(targetKey, instance);
        }
        return instance;
    }

    private static Target MIN;
    private static Target MAX;
    public static Target MIN() { return MIN; }
    public static Target MAX() { return MAX; }

    private static Map<String, Target> tab = new HashMap<String, Target>();

    static {
        for (Target t : values()) {
            if (MIN == null) MIN = t;
            MAX = t;
            tab.put(t.name, t);
        }
        tab.put("5", JDK1_5);
        tab.put("6", JDK1_6);
        tab.put("7", JDK1_7);
        tab.put("8", JDK1_8);
        tab.put("9", JDK1_9);
        tab.put("10", JDK1_10);
        tab.put("11", JDK1_11);
        tab.put("12", JDK1_12);
        tab.put("13", JDK1_13);
        tab.put("14", JDK1_14);
        tab.put("15", JDK1_15);
        tab.put("16", JDK1_16);
        tab.put("17", JDK1_17);
        tab.put("18", JDK1_18);
        tab.put("19", JDK1_19);
        tab.put("20", JDK1_20);
        tab.put("21", JDK1_21);
        tab.put("22", JDK1_22);
    }

    public final String name;
    public final int majorVersion;
    public final int minorVersion;

    private Target(String name, int majorVersion, int minorVersion) {
        this.name = name;
        this.majorVersion = majorVersion;
        this.minorVersion = minorVersion;
    }

    public static final Target DEFAULT = JDK1_17;

    public static Target lookup(String name) {
        return tab.get(name);
    }

    public boolean requiresIproxy() {
        return compareTo(JDK1_1) <= 0;
    }

    public boolean initializeFieldsBeforeSuper() {
        return compareTo(JDK1_4) >= 0;
    }

    public boolean obeyBinaryCompatibility() {
        return compareTo(JDK1_2) >= 0;
    }

    public boolean arrayBinaryCompatibility() {
        return compareTo(JDK1_5) >= 0;
    }

    // Add more helpers, backward-compat rules, etc., as necessary.
}