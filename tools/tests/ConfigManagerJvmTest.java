package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.AndroidVersionTable;
import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import com.devicespooflab.hooks.utils.ConfigManager;
import com.devicespooflab.hooks.utils.LegacyProfileSupport;
import com.devicespooflab.hooks.utils.XposedServiceBridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class ConfigManagerJvmTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        if (args.length == 1 && "--write-default-config".equals(args[0])) {
            try {
                byte[] generated = ConfigManager.getDefaultConfigText().getBytes(StandardCharsets.UTF_8);
                Files.write(Paths.get("device_profile.conf"), generated);
                System.out.println("Wrote device_profile.conf from getDefaultConfigText()");
                return;
            } catch (Exception error) {
                throw new AssertionError("cannot generate default config", error);
            }
        }
        run("built-in default is Galaxy S23 Ultra on Android 15",
                ConfigManagerJvmTest::testBuiltInDefaultIsGalaxyS23Ultra);
        run("built-in default uses verified Galaxy S23 Ultra CPU data",
                ConfigManagerJvmTest::testBuiltInDefaultUsesS23CpuData);
        run("default leaves unknown runtime counters passthrough",
                ConfigManagerJvmTest::testDefaultLeavesUnknownRuntimeCountersPassthrough);
        run("reference config matches every built-in default",
                ConfigManagerJvmTest::testReferenceConfigMatchesBuiltInDefaults);
        run("reference config and empty install normalize identically",
                ConfigManagerJvmTest::testReferenceAndEmptyInstallNormalizeIdentically);
        run("default and custom config text use accurate labels",
                ConfigManagerJvmTest::testDefaultAndCustomConfigTextLabels);
        run("Android version fallback selects SDK 35",
                ConfigManagerJvmTest::testAndroidVersionFallbackIsSdk35);
        run("invalid configured SDK falls back to 35",
                ConfigManagerJvmTest::testInvalidSdkFallsBackTo35);
        run("legacy Pixel migration keeps historical Pixel values",
                ConfigManagerJvmTest::testLegacyPixelMigrationUsesHistoricalValues);
        run("real legacy fixtures never inherit the S23 profile",
                ConfigManagerJvmTest::testRealLegacyFixturesDoNotInheritS23);
        run("custom partial config inherits no default device values",
                ConfigManagerJvmTest::testCustomPartialConfigDoesNotInheritDefaults);
        run("empty config produces the S23 snapshot",
                ConfigManagerJvmTest::testEmptyConfigProducesS23Snapshot);
        run("remote preferences preserve profile state round trip",
                ConfigManagerJvmTest::testRemotePreferencesStateRoundTrip);
        run("legacy preferences replace removed profile keys",
                ConfigManagerJvmTest::testLegacyPreferencesReplaceRemovedProfileKeys);
        run("unreadable config stays passthrough and is not replaced",
                ConfigManagerJvmTest::testUnreadableConfigStaysPassthrough);
        run("read failure cannot overwrite file or remote preferences",
                ConfigManagerJvmTest::testReadFailureCannotOverwriteOrPublish);
        run("remote legacy config normalizes after a file read failure",
                ConfigManagerJvmTest::testRemoteRecoveryAfterFileFailure);
        run("same build ID with different incremental does not use baseline metadata",
                ConfigManagerJvmTest::testSameBuildIdDifferentIncremental);
        run("invalid persisted metadata resolves defensively as passthrough",
                ConfigManagerJvmTest::testInvalidPersistedMetadata);
        run("future schema is preserved without runtime application or publication",
                ConfigManagerJvmTest::testFutureSchemaIsPreservedAndNotPublished);
        run("future schema blocks native maps and generated runtime specials",
                ConfigManagerJvmTest::testFutureSchemaBlocksRuntimeAndNativeState);

        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void testBuiltInDefaultIsGalaxyS23Ultra() throws Exception {
        Map<String, String> defaults = embeddedDefaults();
        assertEquals("samsung", defaults.get("ro.product.brand"), "default brand");
        assertEquals("SM-S918B", defaults.get("ro.product.model"), "default model");
        assertEquals("dm3qxxx", defaults.get("ro.product.name"), "default product");
        assertEquals("dm3q", defaults.get("ro.product.device"), "default device");
        assertEquals("15", defaults.get("ro.build.version.release"), "default release");
        assertEquals("35", defaults.get("ro.build.version.sdk"), "default SDK");
        assertEquals("", defaults.get("ro.build.version.sdk_full"), "Android 15 sdk_full");
        assertEquals("SM-S918B", defaults.get("ro.product.vendor.model"),
                "vendor partition model");
        assertEquals(
                "samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/"
                        + "S918BXXU8DYD9:user/release-keys",
                defaults.get("ro.build.fingerprint"),
                "default fingerprint");
    }

    private static void testBuiltInDefaultUsesS23CpuData() throws Exception {
        Map<String, String> defaults = embeddedDefaults();
        assertEquals("38.40", defaults.get("cpuinfo.bogomips"), "S23 BogoMIPS");
        assertEquals(
                "fp asimd evtstrm aes pmull sha1 sha2 crc32 atomics fphp asimdhp"
                        + " cpuid asimdrdm jscvt fcma lrcpc dcpop sha3 sm3 sm4 asimddp"
                        + " sha512 asimdfhm dit uscat ilrcpc flagm ssbs sb paca pacg dcpodp"
                        + " flagm2 frint i8mm bf16 bti",
                defaults.get("cpuinfo.features"),
                "S23 CPU features");
        assertEquals("0x41", defaults.get("cpuinfo.implementer"), "S23 CPU implementer");
        assertEquals("8", defaults.get("cpuinfo.architecture"), "S23 CPU architecture");
        assertEquals("0x1,0x1,0x1,0x1,0x1,0x2,0x2,0x1",
                defaults.get("cpuinfo.variants"), "S23 CPU variants");
        assertEquals("0xd46,0xd46,0xd46,0xd4d,0xd4d,0xd47,0xd47,0xd4e",
                defaults.get("cpuinfo.parts"), "S23 CPU parts");
        assertEquals("1,1,1,0,0,0,0,0",
                defaults.get("cpuinfo.revisions"), "S23 CPU revisions");
        assertEquals("", defaults.get("cpuinfo.hardware"),
                "S23 has no board-level cpuinfo Hardware line");
        assertEquals("", defaults.get("cpuinfo.revision"),
                "S23 has no board-level cpuinfo Revision line");
    }

    private static void testDefaultLeavesUnknownRuntimeCountersPassthrough() throws Exception {
        ProfileSnapshot snapshot = defaultS23Snapshot();
        String[] keys = {
                "memory.total_kb", "memory.available_kb",
                "battery.capacity_uah", "battery.charge_counter_uah",
                "battery.energy_counter_nwh", "storage.total_bytes",
                "storage.available_bytes",
        };
        setConfig(snapshot.toPersistedMap());
        Map<String, String> defaults = embeddedDefaults();
        for (String key : keys) {
            PropertyState state = snapshot.states().get(key);
            require(state != null && state.kind() == PropertyState.Kind.PASSTHROUGH,
                    "default counter is not explicit passthrough: " + key);
            require(!snapshot.resolvedValues().containsKey(key),
                    "default counter has a fabricated value: " + key);
            assertEquals(null, ConfigManager.getProfileLong(key),
                    "default numeric counter resolves through profile state");
            assertEquals("", defaults.get(key), "embedded default leaves counter unresolved");
        }
        System.out.println("PASS: default memory, battery and storage counters are passthrough");
    }

    private static void testReferenceAndEmptyInstallNormalizeIdentically() throws Exception {
        Map<String, String> empty = LegacyProfileSupport.normalizeLegacy(
                new HashMap<>(), defaultS23Snapshot(), embeddedDefaults());
        Map<String, String> referenceRaw = readFlatConfig(Paths.get("device_profile.conf"));
        Map<String, String> fromReference = LegacyProfileSupport.normalizeLegacy(
                referenceRaw, defaultS23Snapshot(), embeddedDefaults());

        require(empty.equals(fromReference),
                "empty install and normalized reference differ: empty-only="
                        + mapDifference(fromReference, empty) + "; reference-only="
                        + mapDifference(empty, fromReference));
        require("green".equals(empty.get("ro.boot.verifiedbootstate")),
                "empty install lost the S23 verified boot state");
        require("0".equals(empty.get("ro.debuggable")),
                "empty install lost the S23 debuggable state");
        require("arm64-v8a".equals(empty.get("ro.product.cpu.abi")),
                "empty install lost the S23 primary ABI");
        ProfileSnapshot emptyProfile = ProfileSnapshot.fromPersistedMap(empty);
        ProfileSnapshot referenceProfile = ProfileSnapshot.fromPersistedMap(fromReference);
        require(emptyProfile.states().equals(referenceProfile.states())
                        && emptyProfile.resolvedValues().equals(referenceProfile.resolvedValues()),
                "empty install and reference effective states/values differ");
        System.out.println("PASS: empty install and reference share the canonical default");
    }

    private static void testDefaultAndCustomConfigTextLabels() throws Exception {
        String defaultText = ConfigManager.getDefaultConfigText();
        require(defaultText.startsWith("# DeviceSpoofLab-Hooks Config\n"
                        + "# Default profile: Samsung Galaxy S23 Ultra (SM-S918B, Android 15)\n"),
                "default text does not identify the S23 default accurately");

        Path directory = Files.createTempDirectory("device-profile-custom-label");
        Path target = directory.resolve("custom.conf");
        try {
            Map<String, String> custom = new HashMap<>();
            custom.put("_profile.schema", "1");
            custom.put("ro.product.model", "Custom Phone");
            custom.put("_profile.state.ro.product.model", "exact");
            setConfig(custom);
            ConfigManager.saveConfig(target.toFile());
            String saved = new String(Files.readAllBytes(target), StandardCharsets.UTF_8);
            require(saved.startsWith("# DeviceSpoofLab-Hooks Config\n"
                            + "# User-selected or custom profile\n"),
                    "custom save does not use the neutral heading");
            require(!saved.contains("Default profile: Samsung Galaxy S23 Ultra"),
                    "custom save claims to be the S23 default");
        } finally {
            Files.deleteIfExists(target);
            Files.deleteIfExists(directory);
        }
        System.out.println("PASS: default and custom config labels");
    }

    private static void testReferenceConfigMatchesBuiltInDefaults() throws Exception {
        byte[] generated = ConfigManager.getDefaultConfigText().getBytes(StandardCharsets.UTF_8);
        byte[] referenceBytes = Files.readAllBytes(Paths.get("device_profile.conf"));
        require(java.util.Arrays.equals(generated, referenceBytes),
                "reference config is not byte-identical to getDefaultConfigText()");
        require(generated.length >= 2 && generated[generated.length - 1] == '\n'
                        && generated[generated.length - 2] != '\n',
                "default config must have exactly one final newline");

        Map<String, String> reference = new HashMap<>();
        for (String line : Files.readAllLines(Paths.get("device_profile.conf"))) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
            int separator = trimmed.indexOf('=');
            if (separator > 0) {
                reference.put(trimmed.substring(0, separator).trim(),
                        trimmed.substring(separator + 1).trim());
            }
        }

        Map<String, String> defaults = LegacyProfileSupport.normalizeLegacy(
                new HashMap<>(), defaultS23Snapshot(), embeddedDefaults());
        StringBuilder differences = new StringBuilder();
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            String key = entry.getKey();
            if (!reference.containsKey(key)) {
                differences.append("missing ").append(key).append("; ");
            } else if (!entry.getValue().equals(reference.get(key))) {
                differences.append(key).append(": expected <").append(entry.getValue())
                        .append("> but was <").append(reference.get(key)).append(">; ");
            }
        }
        for (String key : reference.keySet()) {
            if (!defaults.containsKey(key)) differences.append("extra ").append(key).append("; ");
        }
        if (differences.length() > 0) {
            throw new AssertionError("reference config differences: " + differences);
        }
        System.out.println("PASS: reference config bytes and both key directions");
    }

    private static void testAndroidVersionFallbackIsSdk35() {
        assertEquals(35, AndroidVersionTable.get(AndroidVersionTable.DEFAULT_INDEX).sdk,
                "default Android version table entry");
    }

    private static void testInvalidSdkFallsBackTo35() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("ro.build.version.sdk", "invalid");
        setConfig(config);
        assertEquals(35, ConfigManager.getBuildVersionSdk(), "invalid SDK fallback");
    }

    private static void testLegacyPixelMigrationUsesHistoricalValues() throws Exception {
        Map<String, String> config = legacyPixelConfig();
        setConfig(config);

        Map<String, String> updates = ConfigManager.getLegacyDefaultUpdates();
        config.putAll(updates);

        assertEquals("BP4A.251205.006", config.get("ro.build.id"),
                "legacy Pixel build ID");
        assertEquals("14401865", config.get("ro.build.version.incremental"),
                "legacy Pixel incremental");
        assertEquals("2025-12-05", config.get("ro.build.version.security_patch"),
                "legacy Pixel security patch");
        assertEquals("36.1", config.get("ro.build.version.sdk_full"),
                "legacy Pixel sdk_full");
        assertEquals(
                "google/cheetah/cheetah:16/BP4A.251205.006/14401865:user/release-keys",
                config.get("ro.build.fingerprint"),
                "legacy Pixel fingerprint");
        assertEquals("Generic System", config.get("ro.product.system.model"),
                "legacy Pixel system model");
        assertEquals("generic_system_google", config.get("ro.product.system.name"),
                "legacy Pixel system product");
        assertEquals("cloudripper-16.4-14097579", config.get("ro.bootloader"),
                "legacy Pixel bootloader");
        assertEquals("g5300q-250909-251024-B-14326967", config.get("gsm.version.baseband"),
                "legacy Pixel baseband");
        assertEquals("33", config.get("ro.product.first_api_level"),
                "legacy Pixel first API level");
        assertEquals("5e9b4618686f", config.get("ro.build.host"),
                "legacy Pixel build host");
    }

    private static void testRealLegacyFixturesDoNotInheritS23() throws Exception {
        String[] fixtures = {"pixel-v1.1.conf", "pixel-v1.2.conf", "pixel-v1.3.conf"};
        String[] releases = {"15", "16", "16"};
        for (int i = 0; i < fixtures.length; i++) {
            Map<String, String> result = normalizeFixture(fixtures[i]);
            assertEquals(releases[i], result.get("ro.build.version.release"),
                    fixtures[i] + " release");
            assertEquals("1", result.get("_defaults_v13"),
                    fixtures[i] + " historical migration marker");
            ProfileSnapshot.fromPersistedMap(result);
            for (String value : result.values()) {
                require(!value.contains("SM8550") && !value.contains("Adreno (TM) 740")
                                && !value.contains("0xd46") && !value.contains("dm3q"),
                        fixtures[i] + " contains S23 residue: " + value);
            }
        }
        Map<String, String> v11 = normalizeFixture("pixel-v1.1.conf");
        assertEquals("GS201", v11.get("ro.soc.model"), "v1.1 Pixel SoC baseline");
        assertEquals("ARM", v11.get("gpu.vendor"), "v1.1 Pixel GPU vendor baseline");
        assertEquals("Mali-G710", v11.get("gpu.renderer"), "v1.1 Pixel GPU renderer");
        require(!v11.containsKey("ro.build.date.utc"),
                "different Pixel build gets no baseline epoch");
        require(!v11.containsKey("gsm.version.baseband"),
                "different Pixel build gets no baseline baseband");
        require(!v11.containsKey("kernel.osrelease"),
                "different Pixel build gets no baseline kernel");
        require("absent".equals(v11.get("_profile.state.ro.build.version.sdk_full")),
                "Android 15 sdk_full is absent, not Pixel 36.1");
        ProfileSnapshot v11Snapshot = ProfileSnapshot.fromPersistedMap(v11);
        assertEquals("AP4A", v11Snapshot.resolve("build.id.prefix"),
                "v1.1 uses its own build prefix");
        assertEquals("15", v11Snapshot.resolve("ro.build.version.release_or_preview_display"),
                "v1.1 preview display release stays 15");
        System.out.println("PASS: real v1.1/v1.2/v1.3 fixtures have no S23 residue");
    }

    private static void testCustomPartialConfigDoesNotInheritDefaults() throws Exception {
        Map<String, String> result = normalizeFixture("custom-partial.conf");
        require(!result.containsKey("ro.soc.model"), "custom SoC remains unknown");
        require(!result.containsKey("gpu.vendor"), "custom GPU remains unknown");
        assertEquals("14", result.get("ro.build.version.release"), "custom release preserved");
        assertEquals("es", result.get("locale.language"), "module setting preserved");
        require(!ProfileSnapshot.fromPersistedMap(result).states().containsKey("ro.soc.model"),
                "unknown custom field needs no synthetic ownership marker");
        setConfig(result);
        require(ConfigManager.getProfileState("ro.soc.model").kind()
                        == PropertyState.Kind.PASSTHROUGH,
                "unknown profile field is passthrough");
        System.out.println("PASS: custom partial config inherits no default device values");
    }

    private static void testEmptyConfigProducesS23Snapshot() throws Exception {
        ProfileSnapshot expected = defaultS23Snapshot();
        ConfigManager.reload();
        ProfileSnapshot actual = ConfigManager.currentProfile();
        require(actual.toPersistedMap().equals(expected.toPersistedMap()),
                "ConfigManager empty-load snapshot must equal the real S23 preset");
        System.out.println("PASS: ConfigManager empty load produces S23 snapshot");
    }

    private static void testRemotePreferencesStateRoundTrip() throws Exception {
        ProfileSnapshot original = defaultS23Snapshot();
        InMemorySharedPreferences remote = new InMemorySharedPreferences();
        XposedServiceBridge.setRemotePreferencesForTest(remote);
        try {
            setConfig(original.toPersistedMap());
            require(ConfigManager.publishToRemotePreferences(), "remote publish succeeds");
            require(remote.getAll().containsKey("_profile.state.ro.build.fingerprint"),
                    "state marker published");
            setConfig(new HashMap<>());
            require(ConfigManager.loadFromRemotePreferences(), "remote reload succeeds");
            ProfileSnapshot restored = ConfigManager.currentProfile();
            require(restored.states().equals(original.states()),
                    "remote state round trip");
            require(restored.values().equals(original.values()),
                    "remote exact values round trip");
        } finally {
            XposedServiceBridge.setRemotePreferencesForTest(null);
        }
        System.out.println("PASS: remote preferences preserve profile state");
    }

    private static void testLegacyPreferencesReplaceRemovedProfileKeys() throws Exception {
        ProfileSnapshot pkc = presetSnapshot("PKC110");
        InMemorySharedPreferences preferences = new InMemorySharedPreferences();
        Map<String, String> initial = new HashMap<>(pkc.toPersistedMap());
        initial.put("identifier.gaid", "keep-me");
        setConfig(initial);
        require(ConfigManager.getRawProperties().containsKey("ro.boot.ddr_size"),
                "PKC110 fixture lacks the key used for the residue check");
        require(ConfigManager.publishToLegacyPreferences(preferences),
                "initial legacy publication failed");
        require(preferences.getAll().containsKey("ro.boot.ddr_size"),
                "initial legacy publication lacks PKC110 key");

        ProfileSnapshot s23 = defaultS23Snapshot();
        Map<String, String> replacement = new HashMap<>(s23.toPersistedMap());
        replacement.put("identifier.gaid", "keep-me");
        setConfig(replacement);
        require(ConfigManager.publishToLegacyPreferences(preferences),
                "replacement legacy publication failed");
        require(!preferences.getAll().containsKey("ro.boot.ddr_size"),
                "removed PKC110 value survived in legacy preferences");
        require(!preferences.getAll().containsKey("_profile.state.ro.boot.ddr_size"),
                "removed PKC110 state survived in legacy preferences");
        require("keep-me".equals(preferences.getString("identifier.gaid", null)),
                "module identifier was not preserved");
        require(ProfileSnapshot.fromPersistedMap(stringMap(preferences.getAll()))
                        .toPersistedMap().equals(s23.toPersistedMap()),
                "legacy preferences do not contain exactly the S23 snapshot");
        System.out.println("PASS: legacy preferences remove stale profile keys");
    }

    private static void testUnreadableConfigStaysPassthrough() throws Exception {
        Field flag = ConfigManager.class.getDeclaredField("configReadFailed");
        flag.setAccessible(true);
        flag.setBoolean(null, true);
        try {
            Method normalize = ConfigManager.class.getDeclaredMethod(
                    "normalizeLoadedConfig", Map.class);
            normalize.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> result = (Map<String, String>) normalize.invoke(
                    null, new HashMap<String, String>());
            require(result.isEmpty(), "unreadable config does not become a new S23 install");
            setConfig(result);
            require(ConfigManager.currentProfile().profileKeys().isEmpty(),
                    "unreadable config resolves as passthrough");
        } finally {
            flag.setBoolean(null, false);
        }
        System.out.println("PASS: unreadable config stays passthrough");
    }

    private static void testReadFailureCannotOverwriteOrPublish() throws Exception {
        java.nio.file.Path target = Files.createTempFile("device-profile-read-failure", ".conf");
        byte[] original = "sentinel=true\n".getBytes("UTF-8");
        Files.write(target, original);
        InMemorySharedPreferences remote = new InMemorySharedPreferences();
        remote.edit().putString("sentinel", "keep").commit();
        Field flag = ConfigManager.class.getDeclaredField("configReadFailed");
        flag.setAccessible(true);
        flag.setBoolean(null, true);
        XposedServiceBridge.setRemotePreferencesForTest(remote);
        try {
            setConfig(new HashMap<>());
            ConfigManager.saveConfig(target.toFile());
            require(java.util.Arrays.equals(original, Files.readAllBytes(target)),
                    "saveConfig must not replace an unreadable source");
            require(!ConfigManager.publishToRemotePreferences(),
                    "publish must refuse a read-failed config");
            require("keep".equals(remote.getString("sentinel", null)),
                    "remote sentinel must survive");
        } finally {
            flag.setBoolean(null, false);
            XposedServiceBridge.setRemotePreferencesForTest(null);
            Files.deleteIfExists(target);
        }
        System.out.println("PASS: read failure cannot overwrite file or remote preferences");
    }

    private static void testRemoteRecoveryAfterFileFailure() throws Exception {
        InMemorySharedPreferences remote = new InMemorySharedPreferences();
        Map<String, String> raw = readFixture("custom-partial.conf");
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            remote.edit().putString(entry.getKey(), entry.getValue()).commit();
        }
        Field flag = ConfigManager.class.getDeclaredField("configReadFailed");
        flag.setAccessible(true);
        flag.setBoolean(null, true);
        XposedServiceBridge.setRemotePreferencesForTest(remote);
        try {
            setConfig(new HashMap<>());
            require(ConfigManager.loadFromRemotePreferences(), "valid remote source loads");
            require(!ConfigManager.isConfigReadFailed(),
                    "valid remote source clears prior file failure");
            require("Custom Phone".equals(ConfigManager.currentProfile()
                            .resolve("ro.product.model")),
                    "remote custom profile normalized after file failure");
        } finally {
            flag.setBoolean(null, false);
            XposedServiceBridge.setRemotePreferencesForTest(null);
        }
        System.out.println("PASS: remote legacy config recovers after file failure");
    }

    private static void testSameBuildIdDifferentIncremental() throws Exception {
        Map<String, String> raw = readFixture("pixel-v1.1.conf");
        raw.put("ro.build.id", "BP4A.251205.006");
        raw.put("ro.build.version.incremental", "custom-incremental");
        raw.remove("ro.build.date");
        raw.remove("ro.build.date.utc");
        Map<String, String> result = LegacyProfileSupport.normalizeLegacy(
                raw, defaultS23Snapshot(), embeddedDefaults());
        require(!result.containsKey("ro.build.date.utc"),
                "same ID with different incremental gets no baseline date");
        System.out.println("PASS: build identity requires ID and incremental");
    }

    private static void testInvalidPersistedMetadata() throws Exception {
        Map<String, String> raw = new HashMap<>();
        raw.put("ro.product.model", "Custom Phone");
        raw.put("_profile.state.ro.product.model", "exact");
        raw.put("ro.build.version.sdk", "35");
        raw.put("_profile.state.ro.build.version.sdk", "derived:not_a_rule");
        setConfig(raw);
        ProfileSnapshot snapshot = ConfigManager.currentProfile();
        require("Custom Phone".equals(snapshot.resolve("ro.product.model")),
                "valid exact values survive invalid metadata elsewhere");
        require(ConfigManager.getProfileState("ro.build.version.sdk").kind()
                        == PropertyState.Kind.PASSTHROUGH,
                "unknown derived algorithm becomes passthrough");

        raw.clear();
        raw.put("_profile.state.ro.product.model", "unknown-state");
        setConfig(raw);
        require(ConfigManager.currentProfile().profileKeys().isEmpty(),
                "unknown state falls back without crash");
        System.out.println("PASS: invalid persisted metadata resolves defensively");
    }

    private static Map<String, String> normalizeFixture(String name) throws Exception {
        return LegacyProfileSupport.normalizeLegacy(
                readFixture(name), defaultS23Snapshot(), embeddedDefaults());
    }

    private static void testFutureSchemaIsPreservedAndNotPublished() throws Exception {
        Map<String, String> future = new HashMap<>();
        future.put("_profile.schema", "2");
        future.put("_profile.state.ro.product.model", "exact");
        future.put("ro.product.model", "Future Phone");
        future.put("_profile.future.mode", "preserve-me");
        future.put("_generation", "future-generation");

        Map<String, String> normalized = LegacyProfileSupport.normalizeLegacy(
                future, defaultS23Snapshot(), embeddedDefaults());
        require(future.equals(normalized),
                "future schema was migrated destructively: " + normalized);

        Method normalize = ConfigManager.class.getDeclaredMethod("normalizeLoadedConfig", Map.class);
        normalize.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) normalize.invoke(null, future);
        require(future.equals(result), "ConfigManager changed the future schema map");
        require(ConfigManager.isConfigWriteBlocked(),
                "future schema did not enter the non-publishable state");
        setConfig(result);
        require(ConfigManager.currentProfile().profileKeys().isEmpty(),
                "unknown future profile states became effective");
        require("host-model".equals(ConfigManager.getSystemProperty(
                        "ro.product.model", "host-model")),
                "future raw value was applied through the legacy fallback");
        require(ConfigManager.getProfileState("ro.product.model").kind()
                        == PropertyState.Kind.PASSTHROUGH,
                "future profile field is not defensive passthrough");

        Path target = Files.createTempFile("future-schema", ".conf");
        byte[] original = "sentinel=true\n".getBytes(StandardCharsets.UTF_8);
        Files.write(target, original);
        InMemorySharedPreferences remote = new InMemorySharedPreferences();
        remote.edit().putString("sentinel", "keep").commit();
        InMemorySharedPreferences legacy = new InMemorySharedPreferences();
        legacy.edit().putString("sentinel", "keep").commit();
        XposedServiceBridge.setRemotePreferencesForTest(remote);
        try {
            ConfigManager.saveConfig(target.toFile());
            require(java.util.Arrays.equals(original, Files.readAllBytes(target)),
                    "future schema overwrote the config file");
            require(!ConfigManager.publishToRemotePreferences(),
                    "future schema published to RemotePreferences");
            require("keep".equals(remote.getString("sentinel", null)),
                    "future schema changed remote preferences");
            require(!ConfigManager.publishToLegacyPreferences(legacy),
                    "future schema published to legacy preferences");
            require("keep".equals(legacy.getString("sentinel", null)),
                    "future schema changed legacy preferences");
        } finally {
            XposedServiceBridge.setRemotePreferencesForTest(null);
            Files.deleteIfExists(target);
        }

        Map<String, String> valid = defaultS23Snapshot().toPersistedMap();
        normalize.invoke(null, valid);
        require(!ConfigManager.isConfigWriteBlocked(),
                "a later schema-1 source did not clear the publication block");
        System.out.println("PASS: future schema preserved and all publication paths blocked");
    }

    private static void testFutureSchemaBlocksRuntimeAndNativeState() throws Exception {
        Map<String, String> future = new HashMap<>();
        future.put("_profile.schema", "2");
        future.put("_profile.state.ro.product.model", "exact");
        future.put("ro.product.model", "Future Phone");
        future.put("_profile.state.ro.build.id", "exact");
        future.put("ro.build.id", "FUTURE.BUILD.ID");
        Method normalize = ConfigManager.class.getDeclaredMethod("normalizeLoadedConfig", Map.class);
        normalize.setAccessible(true);
        normalize.invoke(null, future);
        require(ConfigManager.isConfigWriteBlocked(), "future schema is not blocked");
        setConfig(future);

        Map<String, String> nativeValues = ConfigManager.getAllSpoofedProperties();
        Set<String> nativeAbsent = ConfigManager.getAbsentProfileKeys();
        Map<String, String> nativeSettings = ConfigManager.getNativeSettings();
        String buildId = ConfigManager.getSystemProperty("ro.build.id", "host-id");
        require(nativeValues.isEmpty(),
                "future raw values reached native properties: " + nativeValues);
        require(nativeAbsent.isEmpty(),
                "future config manufactured legacy absent masks: " + nativeAbsent);
        require(nativeSettings.isEmpty(),
                "future config produced native settings: " + nativeSettings);
        require("host-id".equals(buildId),
                "future build ID was generated/applied instead of passthrough: " + buildId);
        System.out.println("PASS: future schema has no native/generated runtime state");
    }

    private static String mapDifference(Map<String, String> actual,
                                        Map<String, String> expected) {
        StringBuilder out = new StringBuilder();
        int count = 0;
        for (Map.Entry<String, String> entry : expected.entrySet()) {
            String key = entry.getKey();
            if (actual.containsKey(key) && entry.getValue().equals(actual.get(key))) continue;
            if (count++ == 500) {
                out.append("...");
                break;
            }
            out.append('\n').append(key).append(" <expected=").append(entry.getValue())
                    .append(", actual=").append(actual.get(key)).append(">");
        }
        return out.toString();
    }

    private static Map<String, String> readFlatConfig(Path path) throws Exception {
        Map<String, String> values = new HashMap<>();
        for (String line : Files.readAllLines(path)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
            int separator = trimmed.indexOf('=');
            if (separator > 0) {
                values.put(trimmed.substring(0, separator).trim(),
                        trimmed.substring(separator + 1).trim());
            }
        }
        return values;
    }

    private static Map<String, String> readFixture(String name) throws Exception {
        Map<String, String> values = new HashMap<>();
        for (String line : Files.readAllLines(Paths.get("tools", "tests", "fixtures", name))) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
            int separator = trimmed.indexOf('=');
            if (separator > 0) {
                values.put(trimmed.substring(0, separator).trim(),
                        trimmed.substring(separator + 1).trim());
            }
        }
        return values;
    }

    private static ProfileSnapshot presetSnapshot(String model) throws Exception {
        String json = new String(Files.readAllBytes(Paths.get(
                "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
        for (DeviceProfile profile : DevicePresets.parse(json)) {
            if (model.equals(profile.model)) return profile.toSnapshot();
        }
        throw new AssertionError("missing preset " + model);
    }

    private static Map<String, String> stringMap(Map<String, ?> input) {
        Map<String, String> out = new HashMap<>();
        for (Map.Entry<String, ?> entry : input.entrySet()) {
            out.put(entry.getKey(), entry.getValue() == null ? "" : entry.getValue().toString());
        }
        return out;
    }

    private static ProfileSnapshot defaultS23Snapshot() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get(
                "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
        return DevicePresets.parse(json).get(0).toSnapshot();
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final class InMemorySharedPreferences
            implements android.content.SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public String getString(String key, String defaultValue) {
            Object value = values.get(key);
            return value instanceof String ? (String) value : defaultValue;
        }

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, String> pending = new HashMap<>();
                private boolean clear;

                @Override
                public Editor clear() {
                    clear = true;
                    return this;
                }

                @Override
                public Editor putString(String key, String value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public boolean commit() {
                    if (clear) values.clear();
                    values.putAll(pending);
                    return true;
                }
            };
        }
    }

    private static Map<String, String> legacyPixelConfig() {
        String oldId = "BP4A.250605.009";
        String oldIncremental = "12621605";
        String oldFingerprint = "google/cheetah/cheetah:16/" + oldId + "/"
                + oldIncremental + ":user/release-keys";
        Map<String, String> config = new HashMap<>();
        config.put("ro.product.device", "cheetah");
        config.put("ro.product.model", "Pixel 7 Pro");
        config.put("ro.build.version.sdk", "36");
        config.put("ro.build.id", oldId);
        config.put("ro.build.display.id", oldId);
        config.put("ro.product.build.id", oldId);
        config.put("ro.build.version.incremental", oldIncremental);
        config.put("ro.product.build.version.incremental", oldIncremental);
        config.put("ro.build.description",
                "cheetah-user 16 " + oldId + " " + oldIncremental + " release-keys");
        config.put("ro.build.version.security_patch", "2025-06-05");
        config.put("ro.build.version.sdk_full", "");
        config.put("ro.build.date", "");
        config.put("ro.build.date.utc", "");
        config.put("ro.build.host", "");
        config.put("ro.build.user", "");
        config.put("ro.product.first_api_level", "");
        config.put("gsm.version.baseband", "");
        config.put("ro.bootloader", "");
        config.put("bootloader.prefix", "cheetah-1.2");
        config.put("kernel.osrelease", "legacy-kernel");
        config.put("kernel.version", "legacy-kernel-version");
        config.put("ro.product.system.device", "cheetah");
        config.put("ro.product.system.name", "cheetah");
        config.put("ro.product.system.model", "Pixel 7 Pro");
        config.put("ro.soc.model", "GS201");
        config.put("ro.hardware.gralloc", "");
        config.put("ro.hardware.power", "");
        config.put("ro.sf.lcd_density", "560");
        config.put("screen.density", "560");
        config.put("gpu.renderer", "Mali-G710");
        config.put("gpu.unmasked_renderer", "Mali-G710");
        config.put("ro.product.cpu.abilist", "arm64-v8a");
        config.put("ro.product.cpu.abilist64", "");
        config.put("ro.product.cpu.abilist32", "");
        config.put("webview.user_agent", "");
        config.put("memory.class_mb", "");
        config.put("memory.large_class_mb", "");
        config.put("dalvik.vm.heapsize", "");
        config.put("dalvik.vm.heapgrowthlimit", "");
        config.put("dalvik.vm.heapmaxfree", "");
        config.put("dalvik.vm.heapminfree", "");
        config.put("dalvik.vm.heapstartsize", "");
        config.put("dalvik.vm.heaptargetutilization", "");

        String[] fingerprintKeys = {
                "ro.build.fingerprint",
                "ro.product.build.fingerprint",
                "ro.system.build.fingerprint",
                "ro.system_ext.build.fingerprint",
                "ro.vendor.build.fingerprint",
                "ro.odm.build.fingerprint",
                "ro.bootimage.build.fingerprint",
                "ro.system_dlkm.build.fingerprint",
                "ro.vendor_dlkm.build.fingerprint",
        };
        for (String key : fingerprintKeys) config.put(key, oldFingerprint);
        return config;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> embeddedDefaults() throws Exception {
        Method method = ConfigManager.class.getDeclaredMethod("getEmbeddedDefaults");
        method.setAccessible(true);
        return (Map<String, String>) method.invoke(null);
    }

    private static void setConfig(Map<String, String> config) throws Exception {
        Field field = ConfigManager.class.getDeclaredField("allProperties");
        field.setAccessible(true);
        field.set(null, config);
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

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(
                    label + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
