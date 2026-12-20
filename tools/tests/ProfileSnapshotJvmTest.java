package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import java.util.HashMap;
import java.util.Map;

public final class ProfileSnapshotJvmTest {
    public static void main(String[] args) {
        Map<String, String> values = new HashMap<>();
        values.put("ro.test.exact_empty", "");
        values.put("ro.build.version.release", "15");
        Map<String, PropertyState> states = new HashMap<>();
        states.put("ro.test.exact_empty", PropertyState.exact());
        states.put("ro.build.version.release", PropertyState.exact());
        states.put("memory.total_kb", PropertyState.passthrough());
        states.put("ro.vendor_dlkm.build.fingerprint", PropertyState.absent());
        states.put("ro.build.fingerprint", PropertyState.derived("main_fingerprint"));

        ProfileSnapshot snapshot = new ProfileSnapshot(values, states);
        Map<String, String> persisted = snapshot.toPersistedMap();
        require("1".equals(persisted.get("_profile.schema")), "schema");
        require("".equals(persisted.get("ro.test.exact_empty")), "exact empty");
        require("exact".equals(persisted.get("_profile.state.ro.test.exact_empty")), "exact state");
        require(!persisted.containsKey("memory.total_kb"), "passthrough value omitted");
        require("passthrough".equals(persisted.get("_profile.state.memory.total_kb")), "passthrough state");
        require("derived:main_fingerprint".equals(persisted.get("_profile.state.ro.build.fingerprint")), "derived state");

        ProfileSnapshot restored = ProfileSnapshot.fromPersistedMap(persisted);
        require(restored.states().equals(states), "state round trip");
        require(restored.values().equals(values), "value round trip");
        require(restored.profileKeys().equals(states.keySet()), "ownership round trip");

        boolean rejected = false;
        try {
            PropertyState.parse("derived:");
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        require(rejected, "derived algorithm required");
        System.out.println("PASS: profile snapshot state and persistence matrix");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
