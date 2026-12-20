package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.AndroidVersionTable;
import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import com.devicespooflab.hooks.utils.ConfigManager;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ProfileTransitionJvmTest {
    public static void main(String[] args) throws Exception {
        testAllOrderedTransitions();
        testStateAwareAndroidVersionChange();
        testManualChangeMarksUnknownPropertyExact();
        System.out.println("PASS: profile transition, version and manual-edit tests");
    }

    private static void testAllOrderedTransitions() throws Exception {
        List<DeviceProfile> profiles = readProfiles();
        int transitions = 0;
        for (int a = 0; a < profiles.size(); a++) {
            ProfileSnapshot snapshotA = profiles.get(a).toSnapshot();
            for (int b = 0; b < profiles.size(); b++) {
                ProfileSnapshot snapshotB = profiles.get(b).toSnapshot();
                Map<String, String> initial = new HashMap<>(snapshotA.toPersistedMap());
                initial.put("identifier.gaid", "keep-me");
                initial.put("locale.language", "es");
                String customKey = "profile.custom." + a;
                initial.put(customKey, "stale-" + a);
                initial.put(ProfileSnapshot.STATE_PREFIX + customKey, "exact");
                setConfig(initial);

                ConfigManager.replaceProfile(snapshotB);
                assertCurrentEquals(snapshotB, "A=" + a + ", B=" + b);
                assertModuleValues("identifier.gaid", "keep-me", "locale.language", "es");
                require(!ConfigManager.getRawProperties().containsKey(customKey),
                        "A-only custom key survived: " + customKey);

                ConfigManager.replaceProfile(snapshotB);
                assertCurrentEquals(snapshotB, "idempotence A=" + a + ", B=" + b);

                ProfileSnapshot snapshotC = profiles.get((b + 1) % profiles.size()).toSnapshot();
                ConfigManager.replaceProfile(snapshotC);
                Map<String, String> viaB = ConfigManager.currentProfile().toPersistedMap();

                setConfig(initial);
                ConfigManager.replaceProfile(snapshotC);
                Map<String, String> direct = ConfigManager.currentProfile().toPersistedMap();
                require(viaB.equals(direct), "history dependence A=" + a + ", B=" + b);
                transitions++;
            }
        }
        require(transitions == 361, "expected 361 transitions, got " + transitions);
        System.out.println("PASS: 361 ordered preset transitions, idempotence and history independence");
    }

    private static void testStateAwareAndroidVersionChange() {
        ProfileSnapshot s23 = readProfiles().get(0).toSnapshot();
        AndroidVersionTable.Entry android16 = AndroidVersionTable.get(10);
        ProfileSnapshot changed = AndroidVersionTable.withAndroidVersion(s23, android16);
        require("16".equals(changed.resolve("ro.build.version.release")),
                "main release updated");
        require("36".equals(changed.resolve("ro.build.version.sdk")), "main SDK updated");
        require("samsung/dm3qxxx/dm3q:16/BP4A.251205.006/S918BXXU8DYD9:user/release-keys"
                        .equals(changed.resolve("ro.build.fingerprint")),
                "canonical main fingerprint re-derived");
        require("samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys"
                        .equals(changed.resolve("ro.vendor.build.fingerprint")),
                "exact GRF fingerprint preserved");
        require(changed.resolve("ro.build.date") == null,
                "previous build date becomes passthrough");
        require(changed.resolve("ro.build.host") == null,
                "previous build host becomes passthrough");
        require(!changed.resolvedValues().containsKey("ro.odm_dlkm.build.version.release"),
                "odm_dlkm remains passthrough without evidence");

        ProfileSnapshot custom = withExactMainFingerprint(s23,
                "custom/product/device:15/CUSTOM/abc:user/release-keys");
        ProfileSnapshot customChanged = AndroidVersionTable.withAndroidVersion(custom, android16);
        require("custom/product/device:15/CUSTOM/abc:user/release-keys"
                        .equals(customChanged.resolve("ro.build.fingerprint")),
                "noncanonical exact fingerprint is preserved");
        System.out.println("PASS: version change preserves GRF and custom fingerprint");
    }

    private static void testManualChangeMarksUnknownPropertyExact() throws Exception {
        Map<String, String> config = new HashMap<>(readProfiles().get(0).toSnapshot().toPersistedMap());
        config.remove("ro.soc.model");
        config.remove(ProfileSnapshot.STATE_PREFIX + "ro.soc.model");
        setConfig(config);
        Map<String, String> change = new HashMap<>();
        change.put("ro.soc.model", "custom-soc");
        ConfigManager.applyProfileChanges(change);
        require("custom-soc".equals(ConfigManager.getRawProperty("ro.soc.model")),
                "manual value stored");
        require("exact".equals(ConfigManager.getRawProperty(
                        ProfileSnapshot.STATE_PREFIX + "ro.soc.model")),
                "manual value marked exact");
        System.out.println("PASS: manual edit marks previously unknown property exact");
    }

    private static ProfileSnapshot withExactMainFingerprint(ProfileSnapshot source, String value) {
        Map<String, String> values = new LinkedHashMap<>(source.values());
        Map<String, PropertyState> states = new LinkedHashMap<>(source.states());
        values.put("ro.build.fingerprint", value);
        states.put("ro.build.fingerprint", PropertyState.exact());
        return new ProfileSnapshot(values, states, source.partitionPolicies());
    }

    private static void assertCurrentEquals(ProfileSnapshot expected, String context) {
        require(ConfigManager.currentProfile().toPersistedMap().equals(expected.toPersistedMap()),
                "snapshot mismatch at " + context);
    }

    private static void assertModuleValues(String key1, String value1, String key2, String value2) {
        require(value1.equals(ConfigManager.getRawProperty(key1)), "module key changed: " + key1);
        require(value2.equals(ConfigManager.getRawProperty(key2)), "module key changed: " + key2);
    }

    private static List<DeviceProfile> readProfiles() {
        try {
            String json = new String(Files.readAllBytes(Paths.get(
                    "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
            return DevicePresets.parse(json);
        } catch (Exception error) {
            throw new AssertionError("cannot parse real presets", error);
        }
    }

    private static void setConfig(Map<String, String> config) throws Exception {
        Field all = ConfigManager.class.getDeclaredField("allProperties");
        all.setAccessible(true);
        all.set(null, config);
        Field snapshot = ConfigManager.class.getDeclaredField("profileSnapshot");
        snapshot.setAccessible(true);
        snapshot.set(null, null);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
