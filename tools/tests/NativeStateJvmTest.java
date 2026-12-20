package com.devicespooflab.hooks;

import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import com.devicespooflab.hooks.utils.ConfigManager;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class NativeStateJvmTest {
    public static void main(String[] args) throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("ro.test.empty", "");
        config.put("_profile.state.ro.test.empty", "exact");
        config.put("ro.test.value", "15");
        config.put("_profile.state.ro.test.value", "exact");
        config.put("_profile.state.ro.test.host", "passthrough");
        config.put("_profile.state.ro.test.absent", "absent");
        setConfig(config);

        Map<String, String> properties = ConfigManager.getAllSpoofedProperties();
        require(properties.containsKey("ro.test.empty")
                        && properties.get("ro.test.empty").isEmpty(),
                "exact empty was not transported");
        require("15".equals(properties.get("ro.test.value")), "exact value was not transported");
        require(!properties.containsKey("ro.test.host"), "passthrough was transported");
        require(!properties.containsKey("ro.test.absent"), "absent was transported as a value");

        Set<String> absent = ConfigManager.getAbsentProfileKeys();
        require(absent.contains("ro.test.absent"), "absent key missing from native set");
        require(!absent.contains("ro.test.host"), "passthrough entered absent set");
        require(!absent.contains("ro.test.empty"), "exact empty entered absent set");
        testDerivedMaskedAndSerialTransport();
        testDisabledSpecialsAreNotReintroduced();
        testDisabledAbsentFingerprintPassesThrough();
        testSuppressedAbsentPropertyPassesThrough();
        System.out.println("PASS: Java native transport preserves exact-empty and separates absent");
    }

    private static void testDerivedMaskedAndSerialTransport() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "ro.product.brand", "samsung");
        exact(config, "ro.product.name", "dm3qxxx");
        exact(config, "ro.product.device", "dm3q");
        exact(config, "ro.build.version.release", "15");
        exact(config, "ro.build.id", "AP3A.240905.015.A2");
        exact(config, "ro.build.version.incremental", "S918BXXU8DYD9");
        derived(config, "ro.build.fingerprint", "main_fingerprint");
        derived(config, "ro.build.description", "build_description");
        derived(config, "ro.system.build.fingerprint", "partition_fingerprint");
        exact(config, "ro.hardware.egl", "adreno");
        derived(config, "ro.hardware.vulkan", "vulkan_from_egl");

        exact(config, "gsm.version.baseband", "modem-exact");
        exact(config, "ro.boot.product.hardware.sku", "");
        pass(config, "ro.boot.hardware.sku");
        exact(config, "ro.serialno", "");
        exact(config, "ro.boot.serialno", "");
        config.put("ro.test.collision", "must-not-be-used");
        config.put("_profile.state.ro.test.collision", "absent");
        setConfig(config);

        Map<String, String> properties = ConfigManager.getAllSpoofedProperties();
        require(properties.containsKey("ro.build.description")
                        && properties.get("ro.build.description").startsWith("dm3qxxx-user 15"),
                "derived build description missing from native map: " + properties);
        require("adreno".equals(properties.get("ro.hardware.vulkan")),
                "derived Vulkan missing from native map");
        require(properties.containsKey("ro.system.build.fingerprint")
                        && properties.get("ro.system.build.fingerprint").contains("dm3q:15/"),
                "derived partition fingerprint missing from native map");
        require("modem-exact".equals(properties.get("gsm.version.baseband")),
                "exact masked baseband missing from native map");
        require(properties.containsKey("ro.boot.product.hardware.sku")
                        && properties.get("ro.boot.product.hardware.sku").isEmpty(),
                "exact-empty masked property missing");
        require(properties.containsKey("ro.serialno")
                        && properties.get("ro.serialno").isEmpty()
                        && properties.containsKey("ro.boot.serialno")
                        && properties.get("ro.boot.serialno").isEmpty(),
                "serial generated value overwrote exact-empty");
        require(!properties.containsKey("ro.test.collision"),
                "absent collision value reached native map");

        Set<String> absent = ConfigManager.getAbsentProfileKeys();
        require(!absent.contains("gsm.version.baseband"),
                "exact masked baseband became absent");
        require(!absent.contains("ro.boot.product.hardware.sku"),
                "exact-empty masked property became absent");
        require(!absent.contains("ro.boot.hardware.sku"),
                "masked passthrough became absent");
        require(absent.contains("ro.test.collision"), "collision absent state missing");
        System.out.println("PASS: derived, masked and serial transport states");
    }

    private static void testDisabledSpecialsAreNotReintroduced() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "ro.serialno", "serial-exact");
        exact(config, "ro.boot.serialno", "");
        exact(config, "ro.product.brand", "samsung");
        exact(config, "ro.product.name", "dm3qxxx");
        exact(config, "ro.product.device", "dm3q");
        exact(config, "ro.build.version.release", "15");
        exact(config, "ro.build.id", "AP3A.240905.015.A2");
        exact(config, "ro.build.version.incremental", "S918BXXU8DYD9");
        derived(config, "ro.build.fingerprint", "main_fingerprint");
        exact(config, "ro.build.display.id", "AP3A.240905.015.A2");
        exact(config, "ro.build.version.security_patch", "2025-04-01");
        exact(config, "ro.bootloader", "S918BXXU8DYD9");
        config.put("enabled.serial", "0");
        config.put("enabled.build_fingerprint", "0");
        config.put("enabled.build_id", "0");
        config.put("enabled.build_incremental", "0");
        config.put("enabled.security_patch", "0");
        config.put("enabled.bootloader", "0");
        setConfig(config);

        Map<String, String> properties = ConfigManager.getAllSpoofedProperties();
        String[] disabledKeys = {
                "ro.serialno", "ro.boot.serialno", "ro.build.fingerprint",
                "ro.build.id", "ro.build.display.id", "ro.build.version.incremental",
                "ro.build.version.security_patch", "ro.bootloader",
        };
        for (String key : disabledKeys) {
            require(!properties.containsKey(key),
                    "disabled special was reintroduced: " + key + ": " + properties);
        }
        System.out.println("PASS: disabled serial/build specials are not reintroduced");
    }

    private static void testDisabledAbsentFingerprintPassesThrough() throws Exception {
        Map<String, String> config = new HashMap<>(
                readProfile("SM-A155F").toSnapshot().toPersistedMap());
        config.put("enabled.build_fingerprint", "0");
        setConfig(config);

        Set<String> absent = ConfigManager.getAbsentProfileKeys();
        require(!absent.contains("ro.system_dlkm.build.fingerprint"),
                "disabled fingerprint remained native absent");
        require(absent.contains("ro.product.system_dlkm.model")
                        && absent.contains("ro.system_dlkm.build.version.release"),
                "unrelated absent partition states were removed with the fingerprint toggle");
        require(!ConfigManager.getAllSpoofedProperties().containsKey(
                        "ro.system_dlkm.build.fingerprint"),
                "disabled fingerprint entered native values");
        System.out.println("PASS: disabled absent fingerprint is native passthrough");
    }

    private static void testSuppressedAbsentPropertyPassesThrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("_profile.state.ro.product.cpu.abilist32", "absent");
        setConfig(config);
        require(ConfigManager.isAbiSpoofSuppressed(),
                "test fixture did not activate ABI suppression");
        require(!ConfigManager.getAbsentProfileKeys().contains("ro.product.cpu.abilist32"),
                "suppressed ABI remained native absent");
        System.out.println("PASS: suppressed absent property is native passthrough");
    }

    private static DeviceProfile readProfile(String model) throws Exception {
        String json = new String(Files.readAllBytes(Paths.get(
                "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
        for (DeviceProfile profile : DevicePresets.parse(json)) {
            if (model.equals(profile.model)) return profile;
        }
        throw new AssertionError("missing preset " + model);
    }

    private static void exact(Map<String, String> config, String key, String value) {
        config.put(key, value);
        config.put("_profile.state." + key, "exact");
    }

    private static void derived(Map<String, String> config, String key, String algorithm) {
        config.put("_profile.state." + key, "derived:" + algorithm);
    }

    private static void pass(Map<String, String> config, String key) {
        config.put("_profile.state." + key, "passthrough");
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
