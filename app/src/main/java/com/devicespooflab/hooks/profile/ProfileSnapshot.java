package com.devicespooflab.hooks.profile;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class ProfileSnapshot {
    public static final String SCHEMA_KEY = "_profile.schema";
    public static final String SCHEMA_VERSION = "1";
    public static final String STATE_PREFIX = "_profile.state.";

    private final Map<String, String> values;
    private final Map<String, PropertyState> states;

    public ProfileSnapshot(Map<String, String> values, Map<String, PropertyState> states) {
        if (values == null || states == null) {
            throw new IllegalArgumentException("values and states are required");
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
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
        this.states = Collections.unmodifiableMap(new LinkedHashMap<>(states));
    }

    public Map<String, String> values() { return values; }
    public Map<String, PropertyState> states() { return states; }
    public Set<String> profileKeys() { return states.keySet(); }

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
        return out;
    }

    public static ProfileSnapshot fromPersistedMap(Map<String, String> raw) {
        if (raw == null) throw new IllegalArgumentException("raw config is null");
        Map<String, String> values = new LinkedHashMap<>();
        Map<String, PropertyState> states = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String marker = entry.getKey();
            if (marker == null || !marker.startsWith(STATE_PREFIX)) continue;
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
        }
        return new ProfileSnapshot(values, states);
    }
}
