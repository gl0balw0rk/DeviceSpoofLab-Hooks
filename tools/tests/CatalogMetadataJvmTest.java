package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import com.devicespooflab.hooks.utils.ConfigManager;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CatalogMetadataJvmTest {
    private static final String[] RUNTIME_COUNTERS = {
            "memory.total_kb", "memory.available_kb",
            "battery.capacity_uah", "battery.charge_counter_uah",
            "battery.energy_counter_nwh", "storage.total_bytes",
            "storage.available_bytes",
    };

    private static List<DeviceProfile> profiles;
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        profiles = readProfiles();
        run("all unresolved runtime counters are explicit passthrough",
                CatalogMetadataJvmTest::testUnresolvedRuntimeCounters);
        run("S23 CPU evidence survives selection and is removed on replacement",
                CatalogMetadataJvmTest::testS23CpuEvidenceAndRemoval);
        run("verified absent partitions and unknown partitions are not synthesized",
                CatalogMetadataJvmTest::testPartitionPolicies);
        run("missing fields on present partitions use targeted passthrough",
                CatalogMetadataJvmTest::testTargetedPartitionStates);
        run("moto g54 keeps its exact GSI bootimage identity",
                CatalogMetadataJvmTest::testMotoG54Bootimage);
        run("Sony keeps effective identities and DLKM exceptions",
                CatalogMetadataJvmTest::testSonyRuntimeIdentity);
        run("Samsung basebands are absent without direct evidence",
                CatalogMetadataJvmTest::testSamsungBasebands);
        run("direct non-Samsung baseband evidence remains exact",
                CatalogMetadataJvmTest::testDirectBasebandEvidence);
        run("documented exact-empty values remain exact",
                CatalogMetadataJvmTest::testExactEmptyBaseOs);

        System.out.println("Catalog metadata result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void testUnresolvedRuntimeCounters() {
        for (DeviceProfile profile : profiles) {
            require(profile.memoryKb == 0, "unexpected memory evidence fixture: " + profile.model);
            ProfileSnapshot snapshot = profile.toSnapshot();
            for (String key : RUNTIME_COUNTERS) {
                PropertyState override = profile.stateOverrides.get(key);
                require(override != null && override.kind() == PropertyState.Kind.PASSTHROUGH,
                        "missing explicit counter passthrough for " + profile.model + ": " + key);
                PropertyState state = snapshot.states().get(key);
                require(state != null && state.kind() == PropertyState.Kind.PASSTHROUGH,
                        "counter is not passthrough for " + profile.model + ": " + key);
                require(!snapshot.resolvedValues().containsKey(key),
                        "counter has an invented value for " + profile.model + ": " + key);
            }
            for (String key : new String[]{"kernel.osrelease", "kernel.version"}) {
                if (!profile.props.containsKey(key)) {
                    requireKind(snapshot, key, PropertyState.Kind.PASSTHROUGH,
                            profile.model + " missing kernel evidence");
                }
            }
            if (!profile.props.containsKey("gsm.version.baseband")) {
                requireKind(snapshot, "gsm.version.baseband", PropertyState.Kind.ABSENT,
                        profile.model + " missing baseband evidence");
            }
            require(profile.partitionPolicies.get("odm_dlkm") == PropertyState.Kind.PASSTHROUGH,
                    "odm_dlkm must have an explicit no-fanout policy for " + profile.model);
            for (Map.Entry<String, String> entry : profile.props.entrySet()) {
                if (entry.getKey().contains(".odm_dlkm.")
                        || entry.getKey().startsWith("ro.odm_dlkm.")) {
                    require(entry.getValue().equals(snapshot.resolve(entry.getKey())),
                            "exact odm_dlkm metadata changed for " + profile.model);
                    requireKind(snapshot, entry.getKey(), PropertyState.Kind.EXACT,
                            profile.model + " exact odm_dlkm metadata");
                }
            }
        }
    }

    private static void testS23CpuEvidenceAndRemoval() throws Exception {
        DeviceProfile s23 = byModel("SM-S918B");
        String[][] expected = {
                {"cpuinfo.bogomips", "38.40"},
                {"cpuinfo.features", "fp asimd evtstrm aes pmull sha1 sha2 crc32 atomics fphp asimdhp"
                        + " cpuid asimdrdm jscvt fcma lrcpc dcpop sha3 sm3 sm4 asimddp"
                        + " sha512 asimdfhm dit uscat ilrcpc flagm ssbs sb paca pacg dcpodp"
                        + " flagm2 frint i8mm bf16 bti"},
                {"cpuinfo.implementer", "0x41"},
                {"cpuinfo.architecture", "8"},
                {"cpuinfo.variants", "0x1,0x1,0x1,0x1,0x1,0x2,0x2,0x1"},
                {"cpuinfo.parts", "0xd46,0xd46,0xd46,0xd4d,0xd4d,0xd47,0xd47,0xd4e"},
                {"cpuinfo.revisions", "1,1,1,0,0,0,0,0"},
        };
        for (String[] pair : expected) {
            require(pair[1].equals(s23.props.get(pair[0])),
                    "S23 is missing verified preset CPU value: " + pair[0]);
            require(pair[1].equals(s23.toSnapshot().resolve(pair[0])),
                    "S23 CPU value is not effective: " + pair[0]);
        }

        setConfig(new HashMap<>(s23.toSnapshot().toPersistedMap()));
        ConfigManager.replaceProfile(byModel("SM-S921B").toSnapshot());
        for (String[] pair : expected) {
            require(!ConfigManager.getRawProperties().containsKey(pair[0]),
                    "S23 CPU value survived replacement: " + pair[0]);
            require(!ConfigManager.getRawProperties().containsKey(
                            ProfileSnapshot.STATE_PREFIX + pair[0]),
                    "S23 CPU state survived replacement: " + pair[0]);
        }
    }

    private static void testPartitionPolicies() {
        for (String model : new String[]{"SM-A155F", "2312DRA50G", "23049PCD8G"}) {
            DeviceProfile profile = byModel(model);
            require(profile.partitionPolicies.get("system_dlkm") == PropertyState.Kind.ABSENT,
                    "verified absent system_dlkm missing for " + model);
            requireKind(profile.toSnapshot(), "ro.system_dlkm.build.fingerprint",
                    PropertyState.Kind.ABSENT, model + " absent fingerprint");
            requireKind(profile.toSnapshot(), "ro.product.system_dlkm.model",
                    PropertyState.Kind.ABSENT, model + " absent identity");
        }

        String[][] passthrough = {
                {"SM-A346E", "system_dlkm"},
                {"PHM110", "vendor_dlkm"},
                {"PHM110", "system_dlkm"},
                {"moto g54 5G", "system_dlkm"},
                {"A063", "vendor_dlkm"},
                {"A063", "system_dlkm"},
                {"XQ-FS54", "bootimage"},
        };
        for (String[] pair : passthrough) {
            DeviceProfile profile = byModel(pair[0]);
            String partition = pair[1];
            require(profile.partitionPolicies.get(partition) == PropertyState.Kind.PASSTHROUGH,
                    "missing no-evidence partition policy for " + pair[0] + ": " + partition);
            ProfileSnapshot snapshot = profile.toSnapshot();
            requireKind(snapshot, "ro." + partition + ".build.fingerprint",
                    PropertyState.Kind.PASSTHROUGH, pair[0] + " unknown partition fingerprint");
            requireKind(snapshot, "ro.product." + partition + ".model",
                    PropertyState.Kind.PASSTHROUGH, pair[0] + " unknown partition identity");
        }
    }

    private static void testTargetedPartitionStates() {
        assertPassthrough("PJX110",
                "ro.system_dlkm.build.fingerprint",
                "ro.odm.build.version.release",
                "ro.odm.build.version.release_or_codename");
        assertPassthrough("PKC110",
                "ro.system_dlkm.build.fingerprint",
                "ro.system_dlkm.build.version.release",
                "ro.system_dlkm.build.version.release_or_codename");
        assertPassthrough("PHM110",
                "ro.bootimage.build.version.release",
                "ro.bootimage.build.version.release_or_codename");
        assertPassthrough("moto g35 5G",
                "ro.odm.build.version.release",
                "ro.odm.build.version.release_or_codename",
                "ro.bootimage.build.fingerprint");
    }

    private static void testMotoG54Bootimage() {
        DeviceProfile profile = byModel("moto g54 5G");
        String[][] expected = {
                {"ro.bootimage.build.fingerprint",
                        "Android/gsi_arm64/generic_arm64:12/SGR1.240805.002.A5/12455839:user/release-keys"},
                {"ro.bootimage.build.id", "SGR1.240805.002.A5"},
                {"ro.bootimage.build.version.release", "12"},
                {"ro.bootimage.build.version.release_or_codename", "12"},
        };
        ProfileSnapshot snapshot = profile.toSnapshot();
        for (String[] pair : expected) {
            require(pair[1].equals(snapshot.resolve(pair[0])),
                    "moto g54 GSI mismatch for " + pair[0]);
            requireKind(snapshot, pair[0], PropertyState.Kind.EXACT,
                    "moto g54 exact GSI metadata");
        }
    }

    private static void testSonyRuntimeIdentity() {
        DeviceProfile profile = byModel("XQ-FS54");
        ProfileSnapshot snapshot = profile.toSnapshot();
        requireKind(snapshot, "ro.soc.model", PropertyState.Kind.PASSTHROUGH,
                "Sony SoC model has no direct evidence");
        require(!snapshot.resolvedValues().containsKey("ro.soc.model"),
                "Sony unknown SoC model became an exact-empty value");
        String[] partitions = {"system", "system_ext", "product", "vendor", "odm"};
        for (String partition : partitions) {
            String[][] identities = {
                    {"brand", "Sony"}, {"manufacturer", "Sony"},
                    {"model", "XQ-FS54"}, {"name", "XQ-FS54_EEA"}, {"device", "XQ-FS"},
            };
            for (String[] identity : identities) {
                String key = "ro.product." + partition + "." + identity[0];
                require(!profile.props.containsKey(key),
                        "Sony base identity was pinned despite the OEM overlay: " + key);
                require(identity[1].equals(snapshot.resolve(key)),
                        "Sony effective runtime identity mismatch: " + key);
            }
        }
        for (String partition : new String[]{"vendor_dlkm", "system_dlkm"}) {
            require("Pdx256".equals(snapshot.resolve("ro.product." + partition + ".model")),
                    "Sony DLKM model exception missing: " + partition);
            require("pdx256".equals(snapshot.resolve("ro.product." + partition + ".name")),
                    "Sony DLKM name exception missing: " + partition);
            require(("Sony/pdx256/pdx256:15/AQ3A.241126.002/"
                            + "SHIMANTO-1.0.0-REL-250402-1707:user/release-keys")
                            .equals(snapshot.resolve("ro." + partition + ".build.fingerprint")),
                    "Sony DLKM fingerprint exception missing: " + partition);
        }
    }

    private static void testSamsungBasebands() {
        for (String model : new String[]{
                "SM-S918B", "SM-S921B", "SM-A155F", "SM-A266B", "SM-A346E"}) {
            DeviceProfile profile = byModel(model);
            require(!profile.props.containsKey("gsm.version.baseband"),
                    "unsupported Samsung baseband value remains for " + model);
            require(profile.stateOverrides.get("gsm.version.baseband") != null
                            && profile.stateOverrides.get("gsm.version.baseband").kind()
                            == PropertyState.Kind.ABSENT,
                    "Samsung baseband is not explicitly absent for " + model);
            requireKind(profile.toSnapshot(), "gsm.version.baseband", PropertyState.Kind.ABSENT,
                    model + " unresolved baseband");
        }
    }

    private static void testDirectBasebandEvidence() {
        for (DeviceProfile profile : profiles) {
            if (profile.model.startsWith("SM-")) continue;
            String expected = profile.props.get("gsm.version.baseband");
            if (expected == null) continue;
            ProfileSnapshot snapshot = profile.toSnapshot();
            require(expected.equals(snapshot.resolve("gsm.version.baseband")),
                    "direct baseband evidence changed for " + profile.model);
            requireKind(snapshot, "gsm.version.baseband", PropertyState.Kind.EXACT,
                    profile.model + " direct baseband evidence");
        }
    }

    private static void testExactEmptyBaseOs() {
        ProfileSnapshot snapshot = byModel("SM-S918B").toSnapshot();
        requireKind(snapshot, "ro.build.version.base_os", PropertyState.Kind.EXACT,
                "S23 exact-empty base_os");
        require("".equals(snapshot.resolve("ro.build.version.base_os")),
                "S23 exact-empty base_os became absent or passthrough");
    }

    private static void assertPassthrough(String model, String... keys) {
        DeviceProfile profile = byModel(model);
        ProfileSnapshot snapshot = profile.toSnapshot();
        for (String key : keys) {
            require(profile.stateOverrides.get(key) != null
                            && profile.stateOverrides.get(key).kind()
                            == PropertyState.Kind.PASSTHROUGH,
                    "missing explicit field passthrough for " + model + ": " + key);
            requireKind(snapshot, key, PropertyState.Kind.PASSTHROUGH,
                    model + " targeted partition state");
            require(!snapshot.resolvedValues().containsKey(key),
                    "unknown field was synthesized for " + model + ": " + key);
        }
    }

    private static void requireKind(ProfileSnapshot snapshot, String key,
                                    PropertyState.Kind kind, String message) {
        PropertyState state = snapshot.states().get(key);
        require(state != null && state.kind() == kind,
                message + ": expected " + kind + ", got " + state);
    }

    private static DeviceProfile byModel(String model) {
        for (DeviceProfile profile : profiles) {
            if (model.equals(profile.model)) return profile;
        }
        throw new AssertionError("missing preset " + model);
    }

    private static List<DeviceProfile> readProfiles() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get(
                "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
        return DevicePresets.parse(json);
    }

    private static void setConfig(Map<String, String> config) throws Exception {
        Field all = ConfigManager.class.getDeclaredField("allProperties");
        all.setAccessible(true);
        all.set(null, config);
        Field snapshot = ConfigManager.class.getDeclaredField("profileSnapshot");
        snapshot.setAccessible(true);
        snapshot.set(null, null);
    }

    private static void run(String name, ThrowingRunnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable error) {
            failed++;
            System.out.println("FAIL: " + name + " -> " + error);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
