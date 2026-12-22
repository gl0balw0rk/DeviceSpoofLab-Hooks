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
        testVersionChangeUpdatesMainDescription();
        testManualChangeMarksUnknownPropertyExact();
        testReplacementRecoversFromInvalidPreviousState();
        testAllBuildDatesAreInvalidated();
        testInvalidReplacementDoesNotMutateAndGenerationSurvives();
        testNullManualKeyIsIgnored();
        testExactSdkMinorSurvivesSameMajor();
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
        require(transitions == 1225, "expected 1225 transitions, got " + transitions);
        System.out.println("PASS: 1225 ordered preset transitions, idempotence and history independence");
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

    private static void testVersionChangeUpdatesMainDescription() {
        DeviceProfile bgx5 = null;
        for (DeviceProfile profile : readProfiles()) {
            if ("BGX5".equals(profile.model)) {
                bgx5 = profile;
                break;
            }
        }
        require(bgx5 != null, "BGX5 fixture missing");
        ProfileSnapshot current = bgx5.toSnapshot();
        String oldDescription = "qssi_64-user 15 AQ3A.250728.001 202603010850 release-keys";
        require(oldDescription.equals(current.resolve("ro.build.description")),
                "unexpected BGX5 description fixture");
        String oldVendorFingerprint = current.resolve("ro.vendor.build.fingerprint");

        ProfileSnapshot changed = AndroidVersionTable.withAndroidVersion(
                current, AndroidVersionTable.get(10));
        require("qssi_64-user 16 BP4A.251205.006 202603010850 release-keys"
                        .equals(changed.resolve("ro.build.description")),
                "exact main description retained the previous release/build: "
                        + changed.resolve("ro.build.description"));
        require(changed.states().get("ro.build.description").kind() == PropertyState.Kind.EXACT,
                "updated OEM description should remain exact");
        require(oldVendorFingerprint.equals(changed.resolve("ro.vendor.build.fingerprint")),
                "exact GRF fingerprint changed with main version");

        ProfileSnapshot s23 = readProfiles().get(0).toSnapshot();
        ProfileSnapshot derived = AndroidVersionTable.withAndroidVersion(
                s23, AndroidVersionTable.get(10));
        require("dm3qxxx-user 16 BP4A.251205.006 S918BXXU8DYD9 release-keys"
                        .equals(derived.resolve("ro.build.description")),
                "derived description did not rederive from the new build");
        require(derived.states().get("ro.build.description").kind()
                        == PropertyState.Kind.DERIVED,
                "derived description became exact unexpectedly");

        ProfileSnapshot ambiguousSource = withExactProperty(current,
                "ro.build.description", "custom-description-without-build-markers");
        ProfileSnapshot ambiguous = AndroidVersionTable.withAndroidVersion(
                ambiguousSource, AndroidVersionTable.get(10));
        require(ambiguous.states().get("ro.build.description").kind()
                        == PropertyState.Kind.PASSTHROUGH,
                "ambiguous exact description was kept or rewritten instead of passthrough");
        require(ambiguous.resolve("ro.build.description") == null,
                "ambiguous description still resolves after version change");

        ProfileSnapshot withGrfDescription = withExactProperty(current,
                "ro.vendor.build.description", "vendor-custom-15-AQ3A.250728.001");
        ProfileSnapshot grfChanged = AndroidVersionTable.withAndroidVersion(
                withGrfDescription, AndroidVersionTable.get(10));
        require("vendor-custom-15-AQ3A.250728.001".equals(
                        grfChanged.resolve("ro.vendor.build.description")),
                "main version change propagated into an exact GRF description");
        System.out.println("PASS: version change updates only the effective main description");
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

    private static void testReplacementRecoversFromInvalidPreviousState() throws Exception {
        ProfileSnapshot old = readProfiles().get(0).toSnapshot();
        Map<String, String> config = new HashMap<>(old.toPersistedMap());
        config.put("ro.boot.ddr_size", "old-value");
        config.put(ProfileSnapshot.STATE_PREFIX + "ro.boot.ddr_size", "bogus");
        setConfig(config);
        ProfileSnapshot replacement = readProfiles().get(1).toSnapshot();
        ConfigManager.replaceProfile(replacement);
        assertCurrentEquals(replacement, "invalid previous state");
        require(!ConfigManager.getRawProperties().containsKey("ro.boot.ddr_size"),
                "invalid previous value removed");
        require(!ConfigManager.getRawProperties().containsKey(
                        ProfileSnapshot.STATE_PREFIX + "ro.boot.ddr_size"),
                "invalid previous marker removed");
        System.out.println("PASS: replacement recovers from invalid previous state");
    }

    private static void testAllBuildDatesAreInvalidated() {
        ProfileSnapshot s23 = readProfiles().get(0).toSnapshot();
        ProfileSnapshot withPartitionDate = withExactProperty(s23,
                "ro.system.build.date.utc", "1744683569");
        ProfileSnapshot changed = AndroidVersionTable.withAndroidVersion(
                withPartitionDate, AndroidVersionTable.get(10));
        require(changed.resolve("ro.system.build.date.utc") == null,
                "partition build date from previous build is passthrough");
        require(changed.states().get("ro.system.build.date.utc").kind()
                        == PropertyState.Kind.PASSTHROUGH,
                "partition date state is passthrough");
        System.out.println("PASS: all supported build dates are invalidated");
    }

    private static void testInvalidReplacementDoesNotMutateAndGenerationSurvives()
            throws Exception {
        ProfileSnapshot current = readProfiles().get(0).toSnapshot();
        Map<String, String> config = new HashMap<>(current.toPersistedMap());
        config.put("_generation", "123");
        setConfig(config);
        Map<String, String> before = ConfigManager.getRawProperties();

        Map<String, String> values = new HashMap<>();
        Map<String, PropertyState> states = new HashMap<>();
        values.put("ro.build.version.release", "");
        states.put("ro.build.version.release", PropertyState.exact());
        ProfileSnapshot invalid = new ProfileSnapshot(values, states);
        boolean rejected = false;
        try {
            ConfigManager.replaceProfile(invalid);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        require(rejected, "invalid replacement rejected");
        require(before.equals(ConfigManager.getRawProperties()),
                "invalid replacement leaves current config unchanged");

        ConfigManager.replaceProfile(readProfiles().get(1).toSnapshot());
        require("123".equals(ConfigManager.getRawProperty("_generation")),
                "generation survives replacement until publication");
        System.out.println("PASS: invalid replacement is atomic and generation survives");
    }

    private static void testNullManualKeyIsIgnored() {
        Map<String, String> changes = new HashMap<>();
        changes.put(null, "value");
        ConfigManager.applyProfileChanges(changes);
        require(!ConfigManager.getRawProperties().containsKey("_profile.state.null"),
                "null manual key creates no marker");
        System.out.println("PASS: null manual key is ignored");
    }

    private static void testExactSdkMinorSurvivesSameMajor() {
        ProfileSnapshot s23 = readProfiles().get(0).toSnapshot();
        AndroidVersionTable.Entry android16 = AndroidVersionTable.get(10);
        ProfileSnapshot changed = AndroidVersionTable.withAndroidVersion(s23, android16);
        ProfileSnapshot exactMinor = withExactProperty(changed,
                "ro.build.version.sdk_full", "36.1");
        ProfileSnapshot sameMajor = AndroidVersionTable.withAndroidVersion(exactMinor, android16);
        require("36.1".equals(sameMajor.resolve("ro.build.version.sdk_full")),
                "exact minor survives same-major version selection");
        require(sameMajor.states().get("ro.build.version.sdk_full").kind()
                        == PropertyState.Kind.EXACT,
                "same-major minor remains exact");
        System.out.println("PASS: exact SDK minor survives same-major change");
    }

    private static ProfileSnapshot withExactProperty(ProfileSnapshot source,
                                                      String key, String value) {
        Map<String, String> values = new LinkedHashMap<>(source.values());
        Map<String, PropertyState> states = new LinkedHashMap<>(source.states());
        values.put(key, value);
        states.put(key, PropertyState.exact());
        return new ProfileSnapshot(values, states, source.partitionPolicies());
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
