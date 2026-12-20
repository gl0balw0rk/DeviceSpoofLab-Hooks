package com.devicespooflab.hooks.profile;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ProfileSnapshot {
    public static final String SCHEMA_KEY = "_profile.schema";
    public static final String SCHEMA_VERSION = "1";
    public static final String STATE_PREFIX = "_profile.state.";
    public static final String PARTITION_PREFIX = "_profile.partition.";

    private final Map<String, String> values;
    private final Map<String, PropertyState> states;
    private final Map<String, PropertyState.Kind> partitionPolicies;

    public ProfileSnapshot(Map<String, String> values, Map<String, PropertyState> states) {
        this(values, states, Collections.<String, PropertyState.Kind>emptyMap());
    }

    public ProfileSnapshot(Map<String, String> values, Map<String, PropertyState> states,
                           Map<String, PropertyState.Kind> partitionPolicies) {
        if (values == null || states == null || partitionPolicies == null) {
            throw new IllegalArgumentException("values, states and partitions are required");
        }
        for (Map.Entry<String, PropertyState> entry : states.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isEmpty()) {
                throw new IllegalArgumentException("profile key is empty");
            }
            if (entry.getValue() == null) {
                throw new IllegalArgumentException("state is null for " + key);
            }
        }
        for (String key : values.keySet()) {
            PropertyState state = states.get(key);
            if (state == null || state.kind() != PropertyState.Kind.EXACT) {
                throw new IllegalArgumentException("stored value is not exact for " + key);
            }
        }
        for (Map.Entry<String, PropertyState.Kind> entry : partitionPolicies.entrySet()) {
            String partition = entry.getKey();
            PropertyState.Kind policy = entry.getValue();
            if (partition == null || partition.isEmpty() || policy == null
                    || policy == PropertyState.Kind.EXACT) {
                throw new IllegalArgumentException("invalid partition policy for " + partition);
            }
        }
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
        this.states = Collections.unmodifiableMap(new LinkedHashMap<>(states));
        this.partitionPolicies = Collections.unmodifiableMap(
                new LinkedHashMap<>(partitionPolicies));
    }

    public Map<String, String> values() { return values; }
    public Map<String, PropertyState> states() { return states; }
    public Set<String> profileKeys() { return states.keySet(); }
    public Map<String, PropertyState.Kind> partitionPolicies() { return partitionPolicies; }

    public String resolve(String key) {
        return resolve(key, new HashSet<>());
    }

    String resolve(String key, Set<String> visiting) {
        PropertyState state = states.get(key);
        if (state == null) return null;
        if (state.kind() == PropertyState.Kind.EXACT) return values.get(key);
        if (state.kind() != PropertyState.Kind.DERIVED) return null;
        if (!visiting.add(key)) {
            throw new IllegalStateException("derivation cycle at " + key);
        }
        try {
            return ProfileDerivations.evaluate(state.algorithm(), key, this, visiting);
        } finally {
            visiting.remove(key);
        }
    }

    public Map<String, String> resolvedValues() {
        Map<String, String> out = new LinkedHashMap<>();
        for (String key : states.keySet()) {
            String value = resolve(key);
            if (value != null) out.put(key, value);
        }
        return out;
    }

    public Map<String, String> toLegacyPropertyMap() {
        Map<String, String> out = new LinkedHashMap<>();
        for (String key : states.keySet()) {
            String value;
            try {
                value = resolve(key);
            } catch (RuntimeException error) {
                value = null;
            }
            out.put(key, value == null ? "" : value);
        }
        return out;
    }

    public boolean isMainFingerprintCanonical() {
        try {
            String actual = resolve("ro.build.fingerprint");
            String expected = ProfileDerivations.evaluate(
                    "main_fingerprint", "ro.build.fingerprint", this, new HashSet<>());
            return actual != null && actual.equals(expected);
        } catch (RuntimeException error) {
            return false;
        }
    }

    public Map<String, String> toPersistedMap() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put(SCHEMA_KEY, SCHEMA_VERSION);
        for (Map.Entry<String, PropertyState> entry : states.entrySet()) {
            String key = entry.getKey();
            PropertyState state = entry.getValue();
            out.put(STATE_PREFIX + key, state.serialize());
            if (state.kind() == PropertyState.Kind.EXACT) {
                if (!values.containsKey(key)) {
                    throw new IllegalStateException("exact value missing for " + key);
                }
                out.put(key, values.get(key));
            }
        }
        for (Map.Entry<String, PropertyState.Kind> entry : partitionPolicies.entrySet()) {
            out.put(PARTITION_PREFIX + entry.getKey(),
                    entry.getValue().name().toLowerCase(Locale.ROOT));
        }
        return out;
    }

    public static ProfileSnapshot fromPersistedMap(Map<String, String> raw) {
        if (raw == null) throw new IllegalArgumentException("raw config is null");
        Map<String, String> values = new LinkedHashMap<>();
        Map<String, PropertyState> states = new LinkedHashMap<>();
        Map<String, PropertyState.Kind> partitions = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String marker = entry.getKey();
            if (marker == null) continue;
            if (marker.startsWith(STATE_PREFIX)) {
                String key = marker.substring(STATE_PREFIX.length());
                if (key.isEmpty()) throw new IllegalArgumentException("empty profile key");
                PropertyState state = PropertyState.parse(entry.getValue());
                states.put(key, state);
                if (state.kind() == PropertyState.Kind.EXACT) {
                    if (!raw.containsKey(key)) {
                        throw new IllegalArgumentException("exact value missing for " + key);
                    }
                    values.put(key, raw.get(key));
                }
            } else if (marker.startsWith(PARTITION_PREFIX)) {
                String partition = marker.substring(PARTITION_PREFIX.length());
                String policy = entry.getValue().toUpperCase(Locale.ROOT);
                partitions.put(partition, PropertyState.Kind.valueOf(policy));
            }
        }
        return new ProfileSnapshot(values, states, partitions);
    }
}
