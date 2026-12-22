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

    private static final String[] PIXEL_MODELS = {
            "Pixel 8", "Pixel 8 Pro", "Pixel 8a", "Pixel 9", "Pixel 9 Pro",
            "Pixel 9 Pro XL", "Pixel 9 Pro Fold", "Pixel 9a",
    };
    private static final String PIXEL_KERNEL =
            "6.1.99-android14-11-gd7dac4b14270-ab12946699";
    private static final String PIXEL_UNAME_VERSION =
            "#1 SMP PREEMPT Tue Jan 21 13:39:43 UTC 2025";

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
        run("eight additional profiles have verified core identity and build",
                CatalogMetadataJvmTest::testAdditionalProfileCore);
        run("additional profiles preserve verified GRF variants and unresolved states",
                CatalogMetadataJvmTest::testAdditionalProfileEvidence);
        run("Pixel profiles preserve exact builds, partitions and unresolved runtime state",
                CatalogMetadataJvmTest::testPixelProfiles);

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
            PropertyState.Kind expectedOdmDlkm = isPixelModel(profile.model)
                    ? PropertyState.Kind.ABSENT : PropertyState.Kind.PASSTHROUGH;
            require(profile.partitionPolicies.get("odm_dlkm") == expectedOdmDlkm,
                    "unexpected odm_dlkm no-fanout policy for " + profile.model);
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

    private static void testAdditionalProfileCore() {
        require(profiles.size() == 35,
                "catalog must contain 35 profiles, got " + profiles.size());
        String[][] expected = {
                {"BGX5", "NaturalAIPhone", "NaturalAIPhone", "AQ3A.250728.001",
                        "202603010850", "2026-01-05",
                        "Brain/NaturalAIPhone/NaturalAIPhone:15/AQ3A.250728.001/202603010850:user/release-keys"},
                {"SH-53D", "SH-53D", "SH-53D", "AP3A.240905.015.A2",
                        "38JP_3_320", "2026-01-05",
                        "DOCOMO/SH-53D/SH-53D:15/AP3A.240905.015.A2/38JP_3_320:user/release-keys"},
                {"A401KC", "A401KC", "KY24L-ST100", "AP3A.240905.015.A2",
                        "3.110BX.0226.a", "2026-04-01",
                        "KYOCERA/A401KC/KY24L-ST100:15/AP3A.240905.015.A2/3.110BX.0226.a:user/release-keys"},
                {"motorola razr 50", "aito_g_sysjp", "aito", "V2UCS35.55-108-9-11",
                        "c90c7-99ce84", "2026-04-01",
                        "motorola/aito_g_sysjp/aito:15/V2UCS35.55-108-9-11/c90c7-99ce84:user/release-keys"},
                {"RMX3820", "RMX3820", "RE5C33", "AP3A.240617.008",
                        "T.1fc6783-2-f6d31", "2025-09-01",
                        "realme/RMX3820/RE5C33:15/AP3A.240617.008/T.1fc6783-2-f6d31:user/release-keys"},
                {"XQ-DQ72", "XQ-DQ72", "XQ-DQ72", "67.2.A.3.163",
                        "067002A003016300521143226", "2026-03-01",
                        "Sony/XQ-DQ72/XQ-DQ72:15/67.2.A.3.163/067002A003016300521143226:user/release-keys"},
                {"A401SH", "SGA401SH", "Orga", "SB65C",
                        "02.00.15", "2025-08-01",
                        "SG/SGA401SH/Orga:15/SB65C/02.00.15:user/release-keys"},
                {"2203121C", "thor", "thor", "AQ3A.250226.002",
                        "OS3.0.6.0.VLACNXM", "2026-05-01",
                        "Xiaomi/thor/thor:15/AQ3A.250226.002/OS3.0.6.0.VLACNXM:user/release-keys"},
        };
        for (String[] row : expected) {
            DeviceProfile profile = byModel(row[0]);
            require(row[1].equals(profile.name), "name mismatch for " + row[0]);
            require(row[2].equals(profile.device), "device mismatch for " + row[0]);
            require(row[3].equals(profile.buildId), "build ID mismatch for " + row[0]);
            require(row[4].equals(profile.incremental), "incremental mismatch for " + row[0]);
            require(row[5].equals(profile.securityPatch), "security patch mismatch for " + row[0]);
            require(row[6].equals(profile.fingerprint), "fingerprint mismatch for " + row[0]);
            require("15".equals(profile.release) && profile.sdk == 35,
                    "not Android 15/SDK 35: " + row[0]);
            require(profile.toSnapshot().isMainFingerprintCanonical(),
                    "noncanonical main fingerprint for " + row[0]);
        }
        for (String excluded : new String[]{"23013PC75G", "25028RN03A", "XIG07"}) {
            for (DeviceProfile profile : profiles) {
                require(!excluded.equals(profile.model),
                        "profile needing more evidence was integrated: " + excluded);
            }
        }
    }

    private static void testAdditionalProfileEvidence() {
        DeviceProfile bgx5 = byModel("BGX5");
        assertExact(bgx5, "ro.product.system.name", "qssi_64");
        assertExact(bgx5, "ro.system.build.fingerprint",
                "Brain/qssi_64/qssi_64:15/AQ3A.250728.001/202603010850:user/release-keys");
        assertExact(bgx5, "ro.vendor.build.fingerprint",
                "Brain/NaturalAIPhone/NaturalAIPhone:14/UKQ1.250811.001/ubuntu03010806:user/release-keys");
        assertExact(bgx5, "ro.vendor.build.version.release", "14");
        requireKind(bgx5.toSnapshot(), "ro.bootimage.build.fingerprint",
                PropertyState.Kind.PASSTHROUGH, "BGX5 bootimage has no evidence");

        DeviceProfile sh53d = byModel("SH-53D");
        assertExact(sh53d, "ro.product.system.name", "SX3_00WW");
        assertExact(sh53d, "ro.system.build.fingerprint",
                "SHARP/SX3_00WW/SX3:15/AP3A.240905.015.A2/00WW_3_320:user/release-keys");
        assertExact(sh53d, "ro.build.display.id", "38JP_3_320");
        assertExact(sh53d, "ro.build.flavor", "SX3_00WW_FIH-user");
        assertExact(sh53d, "ro.vendor.build.date.utc", "1770066779");

        DeviceProfile a401kc = byModel("A401KC");
        assertExact(a401kc, "ro.vendor.build.fingerprint",
                "KYOCERA/KY24L-ST100/KY24L-ST100:13/TP1A.220624.014/3.110BX.0226.a:user/release-keys");
        assertExact(a401kc, "ro.vendor.build.version.release", "13");
        assertExact(a401kc, "ro.hardware.vulkan", "mali");
        assertExact(a401kc, "ro.build.display.id", "3.110BX");

        DeviceProfile razr = byModel("motorola razr 50");
        assertExact(razr, "ro.product.build.fingerprint",
                "motorola/aito_g_sys/aito:15/V2UCS35M.55-108-9-11/99ce84:user/release-keys");
        assertExact(razr, "ro.vendor.build.fingerprint",
                "motorola/aito_g_vext/aito:14/V2UCS35.55-108-9-11/c90c7:user/release-keys");
        assertExact(razr, "ro.hardware.vulkan", "mali");
        assertExact(razr, "ro.product.cpu.abilist32", "");

        DeviceProfile realme = byModel("RMX3820");
        assertExact(realme, "ro.vendor.build.id", "TP1A.220905.001");
        assertExact(realme, "ro.vendor.build.version.release", "13");
        assertExact(realme, "ro.vendor_dlkm.build.fingerprint",
                "oplus/ossi/ossi:13/TP1A.220905.001/1757666287837:user/release-keys");
        assertExact(realme, "ro.sf.lcd_density", "560");

        DeviceProfile sony = byModel("XQ-DQ72");
        assertExact(sony, "ro.system.build.fingerprint",
                "Sony/sssi/qssi:15/AQ3A.240812.002/QSSI-15.1.0-REL-260206-1445:user/release-keys");
        assertExact(sony, "ro.product.build.fingerprint",
                "Sony/product_pdx234_generic/qssi:15/AQ3A.240812.002/QSSI-15.1.0-REL-YODO-260206-1445:user/release-keys");
        assertExact(sony, "ro.product.system_ext.name", "systemext_pdx234_generic");
        assertExact(sony, "ro.product.vendor_dlkm.model", "Pdx234");
        assertExact(sony, "ro.product.system_dlkm.name", "pdx234");
        requireKind(sony.toSnapshot(), "ro.bootimage.build.fingerprint",
                PropertyState.Kind.PASSTHROUGH, "Sony XQ-DQ72 bootimage has no evidence");

        DeviceProfile a401sh = byModel("A401SH");
        assertExact(a401sh, "ro.product.build.fingerprint",
                "SHARP/Aquos_PEN2/Aquos:15/SB65C/02.00.15:user/release-keys");
        assertExact(a401sh, "ro.system.build.fingerprint",
                "Android/Aquos/Aquos:15/SB65C/02.00.15:user/release-keys");
        assertExact(a401sh, "ro.vendor.build.version.release", "14");
        assertExact(a401sh, "ro.vendor.build.version.sdk", "34");
        assertExact(a401sh, "gsm.version.baseband", "02.00.15,02.00.15");
        assertExact(a401sh, "ro.product.cpu.abilist32", "");

        DeviceProfile thor = byModel("2203121C");
        require("thor".equals(thor.board) && "taro".equals(thor.platform),
                "thor board/platform were mixed with another model");
        assertExact(thor, "ro.product.build.fingerprint",
                "Xiaomi/thor/miproduct:15/AQ3A.250226.002/OS3.0.6.0.VLACNXM:user/release-keys");
        assertExact(thor, "ro.vendor.build.fingerprint",
                "Xiaomi/thor/thor:12/SKQ1.230401.001/OS3.0.6.0.VLACNXM:user/release-keys");
        assertExact(thor, "ro.vendor.build.version.release", "12");
        assertExact(thor, "ro.vendor.build.version.sdk", "31");
        assertExact(thor, "ro.vendor.build.security_patch", "2026-02-01");
        assertExact(thor, "kernel.osrelease",
                "5.10.236-android12-9-00003-gfb24cf99ad97-ab14313284");
        for (String key : new String[]{"gpu.vendor", "gpu.renderer",
                "gpu.unmasked_vendor", "gpu.unmasked_renderer"}) {
            requireKind(thor.toSnapshot(), key, PropertyState.Kind.PASSTHROUGH,
                    "thor qualified GPU evidence must not become exact");
        }
        for (String key : new String[]{"ro.bootimage.build.fingerprint",
                "ro.system_dlkm.build.fingerprint", "ro.odm_dlkm.build.fingerprint"}) {
            requireKind(thor.toSnapshot(), key, PropertyState.Kind.PASSTHROUGH,
                    "thor missing partition evidence must be passthrough");
        }
    }

    private static void testPixelProfiles() throws Exception {
        String[][] expected = {
                {"Pixel 8", "shiba", "BP1A.250505.005.B1", "13277630", "zuma",
                        "Tensor G3", "420", "9", "34", "ripcurrent-15.3-13272266",
                        "g5300i-241205-250127-B-12973597"},
                {"Pixel 8 Pro", "husky", "BP1A.250505.005.B1", "13277630", "zuma",
                        "Tensor G3", "480", "9", "34", "ripcurrent-15.3-13272266",
                        "g5300i-241205-250127-B-12973597"},
                {"Pixel 8a", "akita", "BP1A.250505.005.B1", "13277630", "zuma",
                        "Tensor G3", "420", "9", "34", "akita-15.3-13266201",
                        "g5300o-241205-250127-B-12973597"},
                {"Pixel 9", "tokay", "BP1A.250505.005", "13277524", "zumapro",
                        "Tensor G4", "420", "8", "34", "ripcurrentpro-15.2-13237002",
                        "g5400c-241205-250127-B-12971716"},
                {"Pixel 9 Pro", "caiman", "BP1A.250505.005", "13277524", "zumapro",
                        "Tensor G4", "480", "8", "34", "ripcurrentpro-15.2-13237002",
                        "g5400c-241205-250127-B-12971716"},
                {"Pixel 9 Pro XL", "komodo", "BP1A.250505.005", "13277524", "zumapro",
                        "Tensor G4", "480", "8", "34", "ripcurrentpro-15.2-13237002",
                        "g5400c-241205-250127-B-12971716"},
                {"Pixel 9 Pro Fold", "comet", "BP1A.250505.005", "13277524", "zumapro",
                        "Tensor G4", "390", "8", "34", "ripcurrentpro-15.2-13237002",
                        "g5400c-241205-250127-B-12971716"},
                {"Pixel 9a", "tegu", "BD4A.250505.003", "13285625", "zumapro",
                        "Tensor G4", "420", "8", "35", "tegu-16.0-13238471",
                        "g5300t-241101-241226-B-12850354"},
        };
        String[] presentPartitions = {"system", "product", "system_ext", "vendor",
                "odm", "bootimage", "vendor_dlkm", "system_dlkm"};
        for (String[] row : expected) {
            DeviceProfile profile = byModel(row[0]);
            String fingerprint = "google/" + row[1] + "/" + row[1] + ":15/" + row[2]
                    + "/" + row[3] + ":user/release-keys";
            require("google".equals(profile.brand) && "Google".equals(profile.manufacturer),
                    "Pixel brand/manufacturer mismatch for " + row[0]);
            require(row[0].equals(profile.marketName), "Pixel market name mismatch for " + row[0]);
            require(row[1].equals(profile.name) && row[1].equals(profile.device)
                            && row[1].equals(profile.board) && row[1].equals(profile.hardware),
                    "Pixel codename identity mismatch for " + row[0]);
            require(row[2].equals(profile.buildId) && row[3].equals(profile.incremental)
                            && "2025-05-05".equals(profile.securityPatch),
                    "Pixel build mismatch for " + row[0]);
            require("15".equals(profile.release) && profile.sdk == 35
                            && "nosdcard".equals(profile.characteristics),
                    "Pixel platform version mismatch for " + row[0]);
            require(fingerprint.equals(profile.fingerprint),
                    "Pixel fingerprint mismatch for " + row[0]);
            require(row[4].equals(profile.platform) && row[5].equals(profile.socModel)
                            && "Google".equals(profile.socManufacturer),
                    "Pixel SoC identity mismatch for " + row[0]);
            require(profile.density == Integer.parseInt(row[6])
                            && profile.cpuCores == Integer.parseInt(row[7])
                            && profile.screenW == 0 && profile.screenH == 0
                            && profile.memoryKb == 0,
                    "Pixel optional hardware values were invented for " + row[0]);

            ProfileSnapshot snapshot = profile.toSnapshot();
            require(snapshot.isMainFingerprintCanonical(),
                    "Pixel main fingerprint is not canonical for " + row[0]);
            requireKind(snapshot, "ro.build.fingerprint", PropertyState.Kind.DERIVED,
                    row[0] + " main fingerprint must derive from its build");
            for (String partition : presentPartitions) {
                require(profile.partitionPolicies.get(partition) == PropertyState.Kind.DERIVED,
                        row[0] + " partition must be derived: " + partition);
                String key = "ro." + partition + ".build.fingerprint";
                require(fingerprint.equals(snapshot.resolve(key)),
                        row[0] + " partition fingerprint mismatch: " + key);
                requireKind(snapshot, key, PropertyState.Kind.DERIVED,
                        row[0] + " partition fingerprint state: " + key);
            }
            require(profile.partitionPolicies.get("odm_dlkm") == PropertyState.Kind.ABSENT,
                    row[0] + " verified missing odm_dlkm must be absent");
            requireKind(snapshot, "ro.odm_dlkm.build.fingerprint", PropertyState.Kind.ABSENT,
                    row[0] + " odm_dlkm fingerprint");
            requireKind(snapshot, "ro.product.odm_dlkm.model", PropertyState.Kind.ABSENT,
                    row[0] + " odm_dlkm identity");

            assertExact(profile, "ro.product.system.device", "generic");
            assertExact(profile, "ro.product.system.name", "mainline");
            assertExact(profile, "ro.product.system.model", "mainline");
            assertExact(profile, "ro.product.cpu.abilist", "arm64-v8a");
            assertExact(profile, "ro.product.cpu.abilist64", "arm64-v8a");
            assertExact(profile, "ro.product.cpu.abilist32", "");
            assertExact(profile, "ro.product.first_api_level", row[8]);
            assertExact(profile, "ro.soc.model", row[5]);
            assertExact(profile, "ro.hardware.egl", "mali");
            assertExact(profile, "ro.hardware.vulkan", "mali");
            assertExact(profile, "ro.sf.lcd_density", row[6]);
            assertExact(profile, "hardware.cpu.cores", row[7]);
            assertExact(profile, "kernel.osrelease", PIXEL_KERNEL);
            assertExact(profile, "kernel.version", PIXEL_UNAME_VERSION);
            setConfig(new HashMap<>(snapshot.toPersistedMap()));
            require(PIXEL_UNAME_VERSION.equals(ConfigManager.getKernelVersion()),
                    row[0] + " uname consumer received the /proc/version banner instead of uname -v");
            assertExact(profile, "ro.bootloader", row[9]);
            assertExact(profile, "gsm.version.baseband", row[10]);
            requireKind(snapshot, "ro.build.version.sdk_full", PropertyState.Kind.ABSENT,
                    row[0] + " Android 15 sdk_full");

            for (String key : new String[]{"gpu.vendor", "gpu.renderer",
                    "gpu.unmasked_vendor", "gpu.unmasked_renderer",
                    "screen.width", "screen.height"}) {
                requireKind(snapshot, key, PropertyState.Kind.PASSTHROUGH,
                        row[0] + " unresolved runtime field: " + key);
                require(!snapshot.resolvedValues().containsKey(key),
                        row[0] + " invented runtime value: " + key);
            }
        }
    }

    private static void assertExact(DeviceProfile profile, String key, String expected) {
        ProfileSnapshot snapshot = profile.toSnapshot();
        require(expected.equals(snapshot.resolve(key)),
                key + " mismatch for " + profile.model + ": expected <" + expected
                        + "> but was <" + snapshot.resolve(key) + ">");
        requireKind(snapshot, key, PropertyState.Kind.EXACT,
                profile.model + " requires exact evidence");
    }

    private static void requireKind(ProfileSnapshot snapshot, String key,
                                    PropertyState.Kind kind, String message) {
        PropertyState state = snapshot.states().get(key);
        require(state != null && state.kind() == kind,
                message + ": expected " + kind + ", got " + state);
    }

    private static boolean isPixelModel(String model) {
        for (String pixel : PIXEL_MODELS) {
            if (pixel.equals(model)) return true;
        }
        return false;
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
