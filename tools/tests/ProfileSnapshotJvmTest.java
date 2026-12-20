package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.ProfileSnapshotValidator;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.DeviceProfile;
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
                "valid effective snapshot");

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
