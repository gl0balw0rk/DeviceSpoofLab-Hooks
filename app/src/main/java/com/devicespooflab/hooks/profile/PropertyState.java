package com.devicespooflab.hooks.profile;

import java.util.Locale;

public final class PropertyState {
    public enum Kind { EXACT, DERIVED, PASSTHROUGH, ABSENT }

    private static final PropertyState EXACT = new PropertyState(Kind.EXACT, "");
    private static final PropertyState PASSTHROUGH = new PropertyState(Kind.PASSTHROUGH, "");
    private static final PropertyState ABSENT = new PropertyState(Kind.ABSENT, "");

    private final Kind kind;
    private final String algorithm;

    private PropertyState(Kind kind, String algorithm) {
        this.kind = kind;
        this.algorithm = algorithm;
    }

    public static PropertyState exact() { return EXACT; }
    public static PropertyState passthrough() { return PASSTHROUGH; }
    public static PropertyState absent() { return ABSENT; }

    public static PropertyState derived(String algorithm) {
        if (algorithm == null || algorithm.trim().isEmpty()) {
            throw new IllegalArgumentException("derived algorithm required");
        }
        return new PropertyState(Kind.DERIVED, algorithm.trim());
    }

    public Kind kind() { return kind; }
    public String algorithm() { return algorithm; }

    public String serialize() {
        if (kind == Kind.DERIVED) return "derived:" + algorithm;
        return kind.name().toLowerCase(Locale.ROOT);
    }

    public static PropertyState parse(String value) {
        if (value == null) throw new IllegalArgumentException("state is null");
        if (value.equals("exact")) return exact();
        if (value.equals("passthrough")) return passthrough();
        if (value.equals("absent")) return absent();
        if (value.startsWith("derived:")) return derived(value.substring(8));
        throw new IllegalArgumentException("unknown property state: " + value);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof PropertyState)) return false;
        PropertyState that = (PropertyState) other;
        return kind == that.kind && algorithm.equals(that.algorithm);
    }

    @Override
    public int hashCode() {
        return 31 * kind.hashCode() + algorithm.hashCode();
    }
}
