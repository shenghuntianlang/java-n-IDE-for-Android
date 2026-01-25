package com.sun.tools.javac.code;

import java.util.HashMap;
import java.util.Map;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Options;

/**
 * Language source level enumeration.
 *
 * Extended to include modern Java versions up to 22 and feature gates.
 */
public enum Source {
    JDK1_2("1.2"),
    JDK1_3("1.3"),
    JDK1_4("1.4"),
    JDK1_5("1.5"),
    JDK1_6("1.6"),
    JDK1_7("1.7"),
    JDK1_8("1.8"),
    JDK1_9("9"),
    JDK1_10("10"),
    JDK1_11("11"),
    JDK1_12("12"),
    JDK1_13("13"),
    JDK1_14("14"),
    JDK1_15("15"),
    JDK1_16("16"),
    JDK1_17("17"),
    JDK1_18("18"),
    JDK1_19("19"),
    JDK1_20("20"),
    JDK1_21("21"),
    JDK1_22("22");

    private static final Context.Key<Source> sourceKey = new Context.Key<Source>();

    public static Source instance(Context context) {
        Source instance = context.get(sourceKey);
        if (instance == null) {
            Options options = Options.instance(context);
            String sourceString = options.get(SOURCE);
            if (sourceString != null) instance = lookup(sourceString);
            if (instance == null) instance = DEFAULT;
            context.put(sourceKey, instance);
        }
        return instance;
    }

    public final String name;

    private static Map<String,Source> tab = new HashMap<String,Source>();
    static {
        for (Source s : values()) {
            tab.put(s.name, s);
        }
        // numeric aliases for convenience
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

    private Source(String name) {
        this.name = name;
    }

    // For safety leave default at a stable level; can be changed in settings.
    public static final Source DEFAULT = JDK1_17;

    public static Source lookup(String name) {
        return tab.get(name);
    }

    public Target requiredTarget() {
        if (this.compareTo(JDK1_22) >= 0) return Target.JDK1_22;
        if (this.compareTo(JDK1_21) >= 0) return Target.JDK1_21;
        if (this.compareTo(JDK1_20) >= 0) return Target.JDK1_20;
        if (this.compareTo(JDK1_19) >= 0) return Target.JDK1_19;
        if (this.compareTo(JDK1_18) >= 0) return Target.JDK1_18;
        if (this.compareTo(JDK1_17) >= 0) return Target.JDK1_17;
        if (this.compareTo(JDK1_16) >= 0) return Target.JDK1_16;
        if (this.compareTo(JDK1_15) >= 0) return Target.JDK1_15;
        if (this.compareTo(JDK1_14) >= 0) return Target.JDK1_14;
        if (this.compareTo(JDK1_13) >= 0) return Target.JDK1_13;
        if (this.compareTo(JDK1_12) >= 0) return Target.JDK1_12;
        if (this.compareTo(JDK1_11) >= 0) return Target.JDK1_11;
        if (this.compareTo(JDK1_10) >= 0) return Target.JDK1_10;
        if (this.compareTo(JDK1_9) >= 0) return Target.JDK1_9;
        if (this.compareTo(JDK1_8) >= 0) return Target.JDK1_8;
        if (this.compareTo(JDK1_7) >= 0) return Target.JDK1_7;
        if (this.compareTo(JDK1_6) >= 0) return Target.JDK1_6;
        if (this.compareTo(JDK1_5) >= 0) return Target.JDK1_5;
        if (this.compareTo(JDK1_4) >= 0) return Target.JDK1_4;
        return Target.JDK1_1;
    }

    public boolean allowEncodingErrors() {
        return compareTo(JDK1_6) < 0;
    }
    public boolean allowAsserts() {
        return compareTo(JDK1_4) >= 0;
    }
    public boolean allowCovariantReturns() {
        return compareTo(JDK1_5) >= 0;
    }
    public boolean allowGenerics() {
        return compareTo(JDK1_5) >= 0;
    }
    public boolean allowDiamond() {
        return compareTo(JDK1_7) >= 0;
    }

    // Feature gates for newer constructs; these are consultable by parser/attr code.
    public boolean allowLambda() {
        return compareTo(JDK1_8) >= 0;
    }
    public boolean allowMethodReferences() {
        return compareTo(JDK1_8) >= 0;
    }
    public boolean allowVar() {
        return compareTo(JDK1_10) >= 0;
    }
    public boolean allowModules() {
        return compareTo(JDK1_9) >= 0;
    }
    // Add other gates as required by later Java versions (records, patterns, sealed types, etc.)
}