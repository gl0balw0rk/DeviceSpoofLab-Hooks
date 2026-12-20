package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.ProfileSnapshotValidator;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.AndroidVersionTable;
import com.devicespooflab.hooks.ui.DeviceProfile;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ProfileSnapshotJvmTest {
    public static void main(String[] args) {
        testStatePersistence();
        testDerivationAndValidation();
        testAbsentPartitionContradiction();
        testUnknownDerivation();
        testPartitionPolicyRoundTrip();
        testEffectiveSdkFullState();
        testNumericValidation();
        testIncompleteManualEdit();
        testCycleValidation();
        testAbiAndDateDerivations();
        testUserProfileAllowsPartialCustomConfig();
        testUserProfileRejectsPresentEmptyValues();
        testNoImplicitOdmDlkmVersionFanout();
        System.out.println("PASS: profile snapshot state, derivation and validation matrix");
    }

    private static void testStatePersistence() {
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

    private static void testDerivationAndValidation() {
        DeviceProfile profile = completeS23();
        ProfileSnapshot snapshot = profile.toSnapshot();
        String expected = "samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/"
                + "S918BXXU8DYD9:user/release-keys";
        require(expected.equals(snapshot.resolve("ro.build.fingerprint")),
                "derived fingerprint");
        require(snapshot.isMainFingerprintCanonical(), "canonical fingerprint");
        require(snapshot.states().get("memory.total_kb").kind()
                == PropertyState.Kind.PASSTHROUGH, "unknown memory is passthrough");
        require(!snapshot.resolvedValues().containsKey("memory.total_kb"),
                "no fabricated memory");
        require("adreno".equals(snapshot.resolvedValues().get("ro.hardware.vulkan")),
                "vulkan derives from egl");
        require(snapshot.states().get("ro.build.version.sdk_full").kind()
                == PropertyState.Kind.ABSENT, "sdk_full absent below 36");
        require(ProfileSnapshotValidator.validate(snapshot).isEmpty(),
                "valid effective snapshot: " + ProfileSnapshotValidator.validate(snapshot));

        DeviceProfile contradictory = completeS23();
        contradictory.props.put("ro.build.version.sdk", "34");
        List<String> errors = ProfileSnapshotValidator.validate(contradictory.toSnapshot());
        require(hasError(errors, "ro.build.version.sdk"),
                "effective SDK override is rejected: " + errors);
        System.out.println("PASS: derivation and effective validation");
    }

    private static void testAbsentPartitionContradiction() {
        DeviceProfile profile = completeS23();
        profile.partitionPolicies.put("system_dlkm", PropertyState.Kind.ABSENT);
        profile.props.put("ro.system_dlkm.build.fingerprint",
                "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys");
        List<String> errors = ProfileSnapshotValidator.validate(profile.toSnapshot());
        require(hasError(errors, "absent partition"),
                "absent partition override is rejected: " + errors);
        System.out.println("PASS: absent partition contradiction");
    }

    private static void testUnknownDerivation() {
        DeviceProfile profile = completeS23();
        profile.stateOverrides.put("ro.build.id", PropertyState.derived("not_a_rule"));
        List<String> errors = ProfileSnapshotValidator.validate(profile.toSnapshot());
        require(hasError(errors, "ro.build.id"),
                "unknown derivation names its key: " + errors);
        System.out.println("PASS: unknown derivation validation");
    }

    private static void testPartitionPolicyRoundTrip() {
        DeviceProfile profile = completeS23();
        profile.partitionPolicies.put("system_dlkm", PropertyState.Kind.ABSENT);
        profile.partitionPolicies.put("odm_dlkm", PropertyState.Kind.PASSTHROUGH);
        ProfileSnapshot original = profile.toSnapshot();
        Map<String, String> persisted = original.toPersistedMap();
        require("absent".equals(persisted.get("_profile.partition.system_dlkm")),
                "absent partition is persisted");
        ProfileSnapshot restored = ProfileSnapshot.fromPersistedMap(persisted);
        require(restored.partitionPolicies().equals(original.partitionPolicies()),
                "partition policy round trip");
        System.out.println("PASS: partition policy persistence");
    }

    private static void testEffectiveSdkFullState() {
        DeviceProfile higherFieldLowerEffective = completeS23();
        higherFieldLowerEffective.sdk = 36;
        higherFieldLowerEffective.props.put("ro.build.version.sdk", "35");
        require(higherFieldLowerEffective.toSnapshot().states()
                        .get("ro.build.version.sdk_full").kind() == PropertyState.Kind.ABSENT,
                "effective SDK 35 removes sdk_full despite field 36");

        DeviceProfile lowerFieldHigherEffective = completeS23();
        lowerFieldHigherEffective.props.put("ro.build.version.sdk", "36");
        require(lowerFieldHigherEffective.toSnapshot().states()
                        .get("ro.build.version.sdk_full").kind() == PropertyState.Kind.DERIVED,
                "effective SDK 36 derives sdk_full despite field 35");

        DeviceProfile exactMinor = completeS23();
        exactMinor.sdk = 36;
        exactMinor.props.put("ro.build.version.sdk_full", "36.1");
        require(exactMinor.toSnapshot().states().get("ro.build.version.sdk_full").kind()
                == PropertyState.Kind.EXACT, "exact SDK minor remains exact");
        System.out.println("PASS: effective sdk_full state");
    }

    private static void testNumericValidation() {
        String[] invalidKeys = {
                "ro.build.date.utc",
                "ro.vendor.build.date.utc",
                "ro.product.build.version.sdk",
                "ro.product.first_api_level",
        };
        for (String key : invalidKeys) {
            DeviceProfile profile = completeS23();
            profile.props.put(key, "junk");
            require(hasError(ProfileSnapshotValidator.validate(profile.toSnapshot()), key),
                    "invalid numeric value rejected for " + key);
        }

        DeviceProfile zeroScreen = completeS23();
        zeroScreen.props.put("screen.width", "0");
        zeroScreen.props.put("screen.height", "0");
        require(hasError(ProfileSnapshotValidator.validate(zeroScreen.toSnapshot()),
                        "screen.width"),
                "exact zero dimensions are rejected");
        System.out.println("PASS: expanded numeric validation");
    }

    private static void testIncompleteManualEdit() {
        DeviceProfile profile = completeS23();
        profile.name = "";
        profile.fingerprint = "";
        Map<String, String> legacy = profile.toProperties();
        require(legacy.containsKey("ro.build.fingerprint"),
                "incomplete edit returns a legacy map without throwing");
        List<String> errors = ProfileSnapshotValidator.validate(profile.toSnapshot());
        require(hasError(errors, "ro.build.fingerprint"), "fingerprint error is named");
        require(hasError(errors, "ro.product.name"), "missing input key is named");
        System.out.println("PASS: incomplete manual edit validation");
    }

    private static void testCycleValidation() {
        Map<String, PropertyState> states = new HashMap<>();
        states.put("ro.hardware.egl", PropertyState.derived("vulkan_from_egl"));
        ProfileSnapshot cyclic = new ProfileSnapshot(
                Collections.<String, String>emptyMap(), states);
        require(hasError(ProfileSnapshotValidator.validate(cyclic), "ro.hardware.egl"),
                "derivation cycle names its key");
        System.out.println("PASS: derivation cycle validation");
    }

    private static void testAbiAndDateDerivations() {
        DeviceProfile profile = completeS23();
        profile.props.put("ro.build.date.utc", "1744683569");
        ProfileSnapshot snapshot = profile.toSnapshot();
        require("arm64-v8a".equals(snapshot.resolve("ro.product.cpu.abilist64")),
                "ABI 64 derivation");
        require("armeabi-v7a,armeabi".equals(snapshot.resolve("ro.product.cpu.abilist32")),
                "ABI 32 derivation");
        require("Tue Apr 15 02:19:29 UTC 2025".equals(snapshot.resolve("ro.build.date")),
                "build date derivation");
        System.out.println("PASS: ABI and build date derivations");
    }

    private static void testUserProfileAllowsPartialCustomConfig() {
        ProfileSnapshot custom = new ProfileSnapshot(
                Collections.<String, String>emptyMap(),
                Collections.<String, PropertyState>emptyMap());
        require(ProfileSnapshotValidator.validate(custom,
                        ProfileSnapshotValidator.ValidationMode.USER_PROFILE).isEmpty(),
                "custom partial profile remains valid without default rehydration");
        System.out.println("PASS: partial custom user profile");
    }

    private static void testUserProfileRejectsPresentEmptyValues() {
        String[] keys = {"ro.build.version.release", "ro.build.version.sdk", "ro.product.model"};
        for (String key : keys) {
            Map<String, String> values = new HashMap<>();
            Map<String, PropertyState> states = new HashMap<>();
            values.put(key, "");
            states.put(key, PropertyState.exact());
            ProfileSnapshot profile = new ProfileSnapshot(values, states);
            require(hasError(ProfileSnapshotValidator.validate(profile,
                            ProfileSnapshotValidator.ValidationMode.USER_PROFILE), key),
                    "present exact empty value is rejected for " + key);
        }

        Map<String, PropertyState> states = new HashMap<>();
        states.put("ro.build.version.release", PropertyState.passthrough());
        states.put("ro.build.version.sdk", PropertyState.absent());
        ProfileSnapshot partial = new ProfileSnapshot(
                Collections.<String, String>emptyMap(), states);
        require(ProfileSnapshotValidator.validate(partial,
                        ProfileSnapshotValidator.ValidationMode.USER_PROFILE).isEmpty(),
                "absent and passthrough main fields remain valid");
        System.out.println("PASS: present-empty user fields rejected without requiring absent fields");
    }

    private static void testNoImplicitOdmDlkmVersionFanout() {
        Map<String, String> updates = AndroidVersionTable.buildUpdates(
                AndroidVersionTable.get(10));
        require(!updates.containsKey("ro.odm_dlkm.build.version.release"),
                "odm_dlkm release requires evidence");
        require(!updates.containsKey("ro.odm_dlkm.build.version.release_or_codename"),
                "odm_dlkm release_or_codename requires evidence");
        System.out.println("PASS: no implicit odm_dlkm version fanout");
    }

    private static DeviceProfile completeS23() {
        DeviceProfile profile = new DeviceProfile();
        profile.brand = "samsung";
        profile.manufacturer = "samsung";
        profile.model = "SM-S918B";
        profile.marketName = "Galaxy S23 Ultra";
        profile.name = "dm3qxxx";
        profile.device = "dm3q";
        profile.board = "kalama";
        profile.hardware = "qcom";
        profile.platform = "kalama";
        profile.socManufacturer = "QTI";
        profile.socModel = "SM8550";
        profile.buildId = "AP3A.240905.015.A2";
        profile.incremental = "S918BXXU8DYD9";
        profile.securityPatch = "2025-04-01";
        profile.release = "15";
        profile.sdk = 35;
        profile.fingerprint = "samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/"
                + "S918BXXU8DYD9:user/release-keys";
        profile.characteristics = "phone";
        profile.bootloaderPrefix = "";
        profile.gpuVendor = "Qualcomm";
        profile.gpuRenderer = "Adreno (TM) 740";
        profile.egl = "adreno";
        profile.vulkan = "";
        profile.screenW = 1440;
        profile.screenH = 3088;
        profile.density = 450;
        profile.memoryKb = 0;
        profile.cpuCores = 8;
        profile.props.put("ro.product.cpu.abilist", "arm64-v8a,armeabi-v7a,armeabi");
        return profile;
    }

    private static boolean hasError(List<String> errors, String fragment) {
        for (String error : errors) {
            if (error.contains(fragment)) return true;
        }
        return false;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
