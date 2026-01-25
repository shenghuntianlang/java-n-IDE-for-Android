package com.duy.native;

/**
 * Enum for supported C++ standards and the corresponding compiler flags.
 */
public enum CppStandard {
    CPP_11("c++11", "-std=c++11"),
    CPP_14("c++14", "-std=c++14"),
    CPP_17("c++17", "-std=c++17"),
    CPP_20("c++20", "-std=c++20"),
    CPP_23("c++23", "-std=c++2b"); // clang/gcc currently use -std=c++2b for forthcoming C++23

    public final String id;
    public final String flag;
    CppStandard(String id, String flag) {
        this.id = id;
        this.flag = flag;
    }

    public static CppStandard fromId(String id) {
        for (CppStandard s : values()) if (s.id.equals(id)) return s;
        return CPP_17;
    }
}