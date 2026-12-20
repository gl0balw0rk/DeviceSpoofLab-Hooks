package com.devicespooflab.hooks.utils;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.IdentifierRegistry;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LegacyProfileSupport {
    static final String LEGACY_KERNEL_RELEASE =
            "5.10.157-android13-4-00006-g1234567-ab12345";
    static final String LEGACY_KERNEL_VERSION =
            "#1 SMP PREEMPT Tue Dec  3 21:01:46 UTC 2024";

    private static final String LEGACY_USER_AGENT_HEAD = "Mozilla/5.0 (Linux; Android ";
    private static final String LEGACY_USER_AGENT_TAIL = "; Pixel 7 Pro) AppleWebKit/537.36"
            + " (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    private static final String[] BUILD_STRING_KEYS = {
            "ro.build.id", "ro.build.display.id", "ro.product.build.id",
            "ro.build.version.incremental", "ro.product.build.version.incremental",
            "ro.build.description", "ro.build.fingerprint", "ro.product.build.fingerprint",
            "ro.system.build.fingerprint", "ro.system_ext.build.fingerprint",
            "ro.vendor.build.fingerprint", "ro.odm.build.fingerprint",
            "ro.bootimage.build.fingerprint", "ro.system_dlkm.build.fingerprint",
            "ro.vendor_dlkm.build.fingerprint"};

    public static Map<String, String> normalizeLegacy(Map<String, String> raw,
            ProfileSnapshot s23Default, Map<String, String> moduleDefaults) {
        if (raw == null || raw.isEmpty()) {
            Map<String, String> out = new HashMap<>();
            out.putAll(s23Default.toPersistedMap());
            applyModuleDefaults(out, moduleDefaults);
            out.put("_defaults_v13", "1");
            return out;
        }

        if (hasUnsupportedProfileSchema(raw)) {
            return new HashMap<>(raw);
        }

        Map<String, String> migrated = new HashMap<>(raw);
        if (!"1".equals(migrated.get("_profile.schema"))
                && !"1".equals(migrated.get("_defaults_v13"))) {
            migrated.putAll(getLegacyDefaultUpdates(migrated));
            migrated.put("_defaults_v13", "1");
        }
        if ("1".equals(migrated.get("_profile.schema"))) {
            applyModuleDefaults(migrated, moduleDefaults);
            ProfileSnapshot.fromPersistedMap(migrated);
            return migrated;
        }

        Map<String, String> profileValues;
        if (isLegacyPixel(migrated)) {
            profileValues = LegacyPixelBaseline.create();
            boolean usesBaselineBuild = usesBaselineBuild(profileValues, migrated);
            if (!usesBaselineBuild) {
                for (String key : new String[]{"ro.build.date", "ro.build.date.utc",
                        "ro.vendor.build.date.utc", "ro.build.host", "ro.build.user",
                        "ro.build.version.sdk_full", "ro.build.version.base_os",
                        "ro.build.version.release_or_preview_display", "build.id.prefix",
                        "gsm.version.baseband", "ro.bootloader", "bootloader.prefix",
                        "kernel.osrelease", "kernel.version"}) {
                    if (!raw.containsKey(key)) profileValues.put(key, "");
                }
            }
            profileValues.putAll(migrated);
            if (!usesBaselineBuild && !raw.containsKey("ro.build.version.release_or_preview_display")) {
                profileValues.put("ro.build.version.release_or_preview_display",
                        migrated.getOrDefault("ro.build.version.release", ""));
            }
        } else {
            profileValues = new HashMap<>(migrated);
        }
        applyModuleDefaults(profileValues, moduleDefaults);
        // Preserve the old alias only when there is no explicit hardware value
        // or passthrough decision. New-schema profiles return earlier.
        if (!profileValues.containsKey("hardware.cpu.cores")
                && profileValues.containsKey("cpuinfo.cores")) {
            profileValues.put("hardware.cpu.cores", profileValues.get("cpuinfo.cores"));
        }
        return toStatefulConfig(profileValues);
    }

    public static boolean hasUnsupportedProfileSchema(Map<String, String> raw) {
        if (raw == null) return false;
        String schema = raw.get(ProfileSnapshot.SCHEMA_KEY);
        return schema != null && !ProfileSnapshot.SCHEMA_VERSION.equals(schema);
    }

    public static boolean isModuleSettingKey(String key) {
        if (key == null) return true;
        if (key.startsWith("_") || key.startsWith("enabled.")
                || key.startsWith("identifier.") || key.startsWith("hooks.")
                || key.startsWith("debug.") || key.startsWith("install.")
                || key.startsWith("wifi.") || key.startsWith("bluetooth.")
                || key.startsWith("gsm.operator.") || key.startsWith("gsm.sim.")) {
            return true;
        }
        if ("SERIAL_NUMBER".equals(key) || "ANDROID_ID".equals(key)
                || "fingerprint.seed".equals(key) || "persist.sys.timezone".equals(key)
                || "locale.language".equals(key) || "locale.country".equals(key)
                || "persist.sys.locale".equals(key) || "webview.user_agent".equals(key)) {
            return true;
        }
        for (IdentifierRegistry.Definition definition : IdentifierRegistry.all()) {
            for (String configKey : definition.configKeys) {
                if (configKey.equals(key)) return true;
            }
        }
        return false;
    }

    static Map<String, String> getLegacyDefaultUpdates(Map<String, String> raw) {
        Map<String, String> defaults = LegacyPixelBaseline.create();
        Map<String, String> out = new HashMap<>();
        boolean usesBaselineBuild = usesBaselineBuild(defaults, raw);

        String userAgent = raw.getOrDefault("webview.user_agent", "");
        if ((LEGACY_USER_AGENT_HEAD + "15" + LEGACY_USER_AGENT_TAIL).equals(userAgent)
                || (LEGACY_USER_AGENT_HEAD + "16" + LEGACY_USER_AGENT_TAIL).equals(userAgent)) {
            out.put("webview.user_agent", "");
        }
        moveDefault(raw, out, "memory.class_mb", "512", "");
        moveDefault(raw, out, "memory.large_class_mb", "1024", "");
        moveDefault(raw, out, "dalvik.vm.heapsize", "576m", "");
        moveDefault(raw, out, "dalvik.vm.heapgrowthlimit", "256m", "");
        moveDefault(raw, out, "dalvik.vm.heapmaxfree", "8m", "");
        moveDefault(raw, out, "dalvik.vm.heapminfree", "512k", "");
        moveDefault(raw, out, "dalvik.vm.heapstartsize", "8m", "");
        moveDefault(raw, out, "dalvik.vm.heaptargetutilization", "0.75", "");

        if (!isLegacyPixel(raw)) {
            moveDefault(raw, out, "kernel.osrelease", LEGACY_KERNEL_RELEASE, "");
            moveDefault(raw, out, "kernel.version", LEGACY_KERNEL_VERSION, "");
            return out;
        }

        if (usesBaselineBuild && kernelValue(raw, "kernel.osrelease").isEmpty()
                && kernelValue(raw, "kernel.version").isEmpty()) {
            out.put("kernel.osrelease", defaults.get("kernel.osrelease"));
            out.put("kernel.version", defaults.get("kernel.version"));
        }
        moveDefault(raw, out, "ro.soc.model", "gs201", "GS201");
        moveDefault(raw, out, "ro.hardware.gralloc", "gs201", "");
        moveDefault(raw, out, "ro.hardware.power", "gs201-power", "");
        moveDefault(raw, out, "ro.sf.lcd_density", "512", "560");
        moveDefault(raw, out, "screen.density", "512", "560");
        moveDefault(raw, out, "gpu.renderer", "Mali-G710 MC10", "Mali-G710");
        moveDefault(raw, out, "gpu.unmasked_renderer", "Mali-G710 MC10", "Mali-G710");
        moveDefault(raw, out, "ro.product.cpu.abilist",
                "arm64-v8a,armeabi-v7a,armeabi", "arm64-v8a");
        moveDefault(raw, out, "ro.product.cpu.abilist64", "arm64-v8a", "");
        moveDefault(raw, out, "ro.product.cpu.abilist32", "armeabi-v7a,armeabi", "");

        String bootloaderPrefix = raw.getOrDefault("bootloader.prefix", "");
        if (usesBaselineBuild
                && (bootloaderPrefix.isEmpty() || "cheetah-1.2".equals(bootloaderPrefix))
                && raw.getOrDefault("ro.bootloader", "").isEmpty()) {
            out.put("bootloader.prefix", defaults.get("bootloader.prefix"));
            out.put("ro.bootloader", defaults.get("ro.bootloader"));
        }

        if (parseSdk(raw) >= 36
                && "cheetah".equals(raw.getOrDefault("ro.product.system.device", ""))
                && "cheetah".equals(raw.getOrDefault("ro.product.system.name", ""))
                && "Pixel 7 Pro".equals(raw.getOrDefault("ro.product.system.model", ""))) {
            for (String key : new String[]{"ro.product.system.device",
                    "ro.product.system.name", "ro.product.system.model"}) {
                out.put(key, defaults.get(key));
            }
        }
        if (usesBaselineBuild) fillUnset(raw, out, defaults, "gsm.version.baseband");
        fillUnset(raw, out, defaults, "ro.product.first_api_level");

        String newId = defaults.get("ro.build.id");
        String newIncremental = defaults.get("ro.build.version.incremental");
        String id = raw.getOrDefault("ro.build.id", "");
        boolean swapId = "BP4A.250605.009".equals(id);
        boolean swapIncremental = "12621605".equals(
                raw.getOrDefault("ro.build.version.incremental", ""))
                && !"AP4A.241205.013".equals(id);
        for (String key : BUILD_STRING_KEYS) {
            String value = raw.getOrDefault(key, "");
            String updated = value;
            if (swapId) updated = updated.replace("BP4A.250605.009", newId);
            if (swapIncremental) updated = updated.replace("12621605", newIncremental);
            if (!updated.equals(value)) out.put(key, updated);
        }
        if (swapId) {
            moveDefault(raw, out, "ro.build.version.security_patch", "2025-06-05",
                    defaults.get("ro.build.version.security_patch"));
        }
        if ((swapId || newId.equals(id)) && (swapIncremental
                || newIncremental.equals(raw.getOrDefault("ro.build.version.incremental", "")))) {
            fillUnset(raw, out, defaults, "ro.build.date", "ro.build.date.utc",
                    "ro.build.host", "ro.build.user", "ro.build.version.sdk_full");
        }
        return out;
    }

    private static Map<String, String> toStatefulConfig(Map<String, String> values) {
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() == null ? "" : entry.getValue();
            if (isModuleSettingKey(key)) {
                out.put(key, value);
                continue;
            }
            PropertyState state = legacyState(key, value, values);
            out.put(ProfileSnapshot.STATE_PREFIX + key, state.serialize());
            if (state.kind() == PropertyState.Kind.EXACT) out.put(key, value);
        }
        addPartitionPolicies(out, values);
        out.put(ProfileSnapshot.SCHEMA_KEY, ProfileSnapshot.SCHEMA_VERSION);
        return out;
    }

    private static PropertyState legacyState(String key, String value,
                                             Map<String, String> values) {
        if (!value.isEmpty()) return PropertyState.exact();
        if ("ro.build.fingerprint".equals(key)) {
            return PropertyState.derived("main_fingerprint");
        }
        if (key.startsWith("ro.") && key.endsWith("build.fingerprint")) {
            return PropertyState.derived("partition_fingerprint");
        }
        if ("build.id.prefix".equals(key)) return PropertyState.derived("build_id_prefix");
        if ("ro.build.version.sdk_full".equals(key)) {
            return parseSdk(values) >= 36 ? PropertyState.derived("sdk_full")
                    : PropertyState.absent();
        }
        if ("ro.product.cpu.abilist64".equals(key)) return PropertyState.derived("abi64");
        if ("ro.product.cpu.abilist32".equals(key)) return PropertyState.derived("abi32");
        if ("ro.hardware.vulkan".equals(key) || "ro.boot.hardware.vulkan".equals(key)) {
            return values.getOrDefault("ro.hardware.egl", "").isEmpty()
                    ? PropertyState.passthrough() : PropertyState.derived("vulkan_from_egl");
        }
        if ("ro.build.description".equals(key)) {
            return PropertyState.derived("build_description");
        }
        if ("ro.build.flavor".equals(key)) return PropertyState.derived("build_flavor");
        if (isPartitionReleaseKey(key)) return PropertyState.derived("partition_release");
        if ("ro.build.date".equals(key)) {
            return values.getOrDefault("ro.build.date.utc", "").isEmpty()
                    ? PropertyState.passthrough() : PropertyState.derived("build_date");
        }
        if ("ro.vendor.build.date.utc".equals(key)
                && !values.getOrDefault("ro.build.date.utc", "").isEmpty()) {
            return PropertyState.derived("build_date_utc");
        }
        if ("ro.product.first_api_level".equals(key)
                || "gsm.version.baseband".equals(key)
                || "ro.strongbox.manufacturer".equals(key)
                || "ro.strongbox.model".equals(key)) {
            return PropertyState.absent();
        }
        return PropertyState.passthrough();
    }

    private static void addPartitionPolicies(Map<String, String> out,
                                             Map<String, String> values) {
        for (String partition : new String[]{"product", "system", "system_ext", "vendor",
                "vendor_dlkm", "odm", "bootimage", "system_dlkm", "odm_dlkm"}) {
            for (String key : values.keySet()) {
                if (key.startsWith("ro.product." + partition + ".")
                        || key.startsWith("ro." + partition + ".build.")) {
                    out.put(ProfileSnapshot.PARTITION_PREFIX + partition, "derived");
                    break;
                }
            }
        }
    }

    private static boolean isPartitionReleaseKey(String key) {
        for (String partition : new String[]{"vendor", "vendor_dlkm", "odm", "odm_dlkm",
                "bootimage", "system_dlkm"}) {
            if (key.equals("ro." + partition + ".build.version.release")
                    || key.equals("ro." + partition + ".build.version.release_or_codename")) {
                return true;
            }
        }
        return false;
    }

    private static boolean usesBaselineBuild(Map<String, String> defaults,
                                             Map<String, String> values) {
        String id = values.getOrDefault("ro.build.id", "");
        String incremental = values.getOrDefault("ro.build.version.incremental", "");
        boolean currentDefault = defaults.get("ro.build.id").equals(id)
                && defaults.get("ro.build.version.incremental").equals(incremental);
        boolean invalidV12Default = "BP4A.250605.009".equals(id)
                && "12621605".equals(incremental);
        return currentDefault || invalidV12Default;
    }

    private static boolean isLegacyPixel(Map<String, String> values) {
        return "cheetah".equals(values.get("ro.product.device"))
                && "Pixel 7 Pro".equals(values.get("ro.product.model"));
    }

    private static String kernelValue(Map<String, String> values, String key) {
        String value = values.getOrDefault(key, "");
        if (LEGACY_KERNEL_RELEASE.equals(value) || LEGACY_KERNEL_VERSION.equals(value)) {
            return "";
        }
        return value;
    }

    private static int parseSdk(Map<String, String> values) {
        try {
            return Integer.parseInt(values.getOrDefault("ro.build.version.sdk", "").trim());
        } catch (NumberFormatException error) {
            return 36;
        }
    }

    private static void applyModuleDefaults(Map<String, String> target,
                                            Map<String, String> defaults) {
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            if (isModuleSettingKey(entry.getKey()) && !target.containsKey(entry.getKey())) {
                target.put(entry.getKey(), entry.getValue());
            }
        }
    }

    private static void moveDefault(Map<String, String> raw, Map<String, String> out,
                                    String key, String oldDefault, String newDefault) {
        if (oldDefault.equals(raw.getOrDefault(key, ""))) out.put(key, newDefault);
    }

    private static void fillUnset(Map<String, String> raw, Map<String, String> out,
                                  Map<String, String> defaults, String... keys) {
        for (String key : keys) {
            if (raw.getOrDefault(key, "").isEmpty()) out.put(key, defaults.get(key));
        }
    }

    private LegacyProfileSupport() {}
}
