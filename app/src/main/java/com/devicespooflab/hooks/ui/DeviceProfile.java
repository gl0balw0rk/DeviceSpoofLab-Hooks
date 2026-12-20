package com.devicespooflab.hooks.ui;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.utils.ConfigManager;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// One device identity. toProperties() fans every field out to all the config
// keys that must agree with it, so switching devices can't leave a stale
// partition model or fingerprint behind.
public final class DeviceProfile {

    // Partitions with their own ro.product.<partition>.* identity copy.
    private static final String[] PARTITIONS = {
            "product", "system", "system_ext", "vendor", "vendor_dlkm", "odm",
            "bootimage", "system_dlkm", "odm_dlkm"};

    // Facts about one exact build or device that only a preset knows (it sets
    // them in props). Blank = derived, unset or passed through, never left
    // over from the device that was configured before.
    private static final String[] PRESET_ONLY_KEYS = {
            "ro.build.host", "ro.build.user", "ro.build.version.base_os",
            "ro.product.first_api_level", "gsm.version.baseband",
            "ro.product.cpu.abilist", "ro.product.cpu.abilist64", "ro.product.cpu.abilist32",
            "ro.strongbox.manufacturer", "ro.strongbox.model",
            "kernel.osrelease", "kernel.version"};

    public String brand = "";
    public String manufacturer = "";
    public String model = "";
    // Retail name for preset labels ("Galaxy S25 Ultra"); never written.
    public String marketName = "";
    public String name = "";
    public String device = "";
    public String board = "";
    public String hardware = "";
    public String platform = "";
    public String socManufacturer = "";
    public String socModel = "";
    public String buildId = "";
    public String incremental = "";
    public String securityPatch = "";
    public String release = "";
    public int sdk;
    // Blank = brand/name/device:release/id/incremental:user/release-keys.
    public String fingerprint = "";
    public String characteristics = "";
    public String bootloaderPrefix = "";
    public String gpuVendor = "";
    public String gpuRenderer = "";
    public String egl = "";
    // Blank = same as egl.
    public String vulkan = "";
    public int screenW;
    public int screenH;
    public int density;
    public long memoryKb;
    public int cpuCores;
    // Applied last, e.g. a Samsung display ID, bootloader or vendor fingerprint.
    public final Map<String, String> props = new LinkedHashMap<>();
    public final Map<String, PropertyState> stateOverrides = new LinkedHashMap<>();
    public final Map<String, PropertyState.Kind> partitionPolicies = new LinkedHashMap<>();

    private Map<String, String> expandProperties(boolean includeProps) {
        Map<String, String> out = new LinkedHashMap<>();

        out.put("ro.product.brand", brand);
        out.put("ro.product.manufacturer", manufacturer);
        out.put("ro.product.model", model);
        out.put("ro.product.name", name);
        out.put("ro.product.device", device);
        out.put("ro.product.board", board);
        for (String partition : PARTITIONS) {
            out.put("ro.product." + partition + ".brand", brand);
            out.put("ro.product." + partition + ".manufacturer", manufacturer);
            out.put("ro.product." + partition + ".model", model);
            out.put("ro.product." + partition + ".name", name);
            out.put("ro.product." + partition + ".device", device);
        }
        out.put("ro.hardware", hardware);
        out.put("ro.boot.hardware", hardware);
        out.put("ro.board.platform", platform);
        out.put("ro.soc.manufacturer", socManufacturer);
        out.put("ro.soc.model", socModel);
        // HAL names are platform-specific, so the old profile's would contradict
        // the new one. Presets that have them set them in props.
        out.put("ro.hardware.gralloc", "");
        out.put("ro.hardware.power", "");

        out.put("ro.build.id", buildId);
        out.put("ro.build.display.id", buildId);
        out.put("ro.product.build.id", buildId);
        out.put("build.id.prefix", AndroidVersionTable.buildIdPrefix(buildId));
        out.put("ro.build.version.incremental", incremental);
        out.put("ro.product.build.version.incremental", incremental);
        out.put("ro.build.version.security_patch", securityPatch);
        AndroidVersionTable.putVersion(out, release, sdk);
        out.put("ro.build.description", allSet(name, release, buildId, incremental)
                ? name + "-user " + release + " " + buildId + " " + incremental + " release-keys"
                : "");
        out.put("ro.build.flavor", name.isEmpty() ? "" : name + "-user");
        out.put("ro.build.product", device);
        out.put("ro.build.device", device);
        out.put("ro.build.characteristics", characteristics);
        String fp = fingerprint();
        for (String key : AndroidVersionTable.FINGERPRINT_KEYS) {
            out.put(key, fp);
        }

        out.put("bootloader.prefix", bootloaderPrefix);
        // Blank regenerates from bootloader.prefix; Samsung presets pin it in props.
        out.put("ro.bootloader", "");
        out.put("gpu.vendor", gpuVendor);
        out.put("gpu.renderer", gpuRenderer);
        out.put("gpu.unmasked_vendor", gpuVendor);
        out.put("gpu.unmasked_renderer", gpuRenderer);
        String vulkanName = vulkan.isEmpty() ? egl : vulkan;
        out.put("ro.hardware.egl", egl);
        out.put("ro.hardware.vulkan", vulkanName);
        out.put("ro.boot.hardware.vulkan", vulkanName);
        out.put("screen.width", number(screenW));
        out.put("screen.height", number(screenH));
        out.put("screen.density", number(density));
        out.put("ro.sf.lcd_density", number(density));
        out.put("memory.total_kb", number(memoryKb));
        // Blank = derived from the total.
        out.put("memory.available_kb", "");
        out.put("hardware.cpu.cores", number(cpuCores));

        for (String key : AndroidVersionTable.BUILD_DATE_KEYS) {
            out.put(key, "");
        }
        for (String key : PRESET_ONLY_KEYS) {
            out.put(key, "");
        }

        if (includeProps) out.putAll(props);
        return out;
    }

    public Map<String, String> toProperties() {
        return toSnapshot().toLegacyPropertyMap();
    }

    public ProfileSnapshot toSnapshot() {
        Map<String, String> expanded = expandProperties(true);
        Map<String, String> values = new LinkedHashMap<>();
        Map<String, PropertyState> states = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : expanded.entrySet()) {
            String key = entry.getKey();
            PropertyState state = defaultStateFor(key, expanded);
            states.put(key, state);
            if (state.kind() == PropertyState.Kind.EXACT) {
                values.put(key, entry.getValue());
            }
        }

        Map<String, PropertyState.Kind> effectivePolicies = new LinkedHashMap<>();
        for (String partition : PARTITIONS) {
            PropertyState.Kind fallback = "odm_dlkm".equals(partition)
                    ? PropertyState.Kind.PASSTHROUGH : PropertyState.Kind.DERIVED;
            effectivePolicies.put(partition, partitionPolicies.containsKey(partition)
                    ? partitionPolicies.get(partition) : fallback);
        }
        for (Map.Entry<String, PropertyState.Kind> partition : effectivePolicies.entrySet()) {
            if (partition.getValue() == PropertyState.Kind.DERIVED) continue;
            PropertyState state = partition.getValue() == PropertyState.Kind.ABSENT
                    ? PropertyState.absent() : PropertyState.passthrough();
            for (String key : states.keySet()) {
                // Exact props remain visible to the validator so an absent
                // partition with an exact override is rejected, not hidden.
                if (!props.containsKey(key) && belongsToPartition(key, partition.getKey())) {
                    states.put(key, state);
                    values.remove(key);
                }
            }
        }
        for (Map.Entry<String, PropertyState> entry : stateOverrides.entrySet()) {
            String key = entry.getKey();
            PropertyState state = entry.getValue();
            if (state.kind() == PropertyState.Kind.EXACT) {
                if (!expanded.containsKey(key)) {
                    throw new IllegalArgumentException("exact override has no value for " + key);
                }
                values.put(key, expanded.get(key));
            } else {
                values.remove(key);
            }
            states.put(key, state);
        }
        return new ProfileSnapshot(values, states, effectivePolicies);
    }

    private PropertyState defaultStateFor(String key, Map<String, String> expanded) {
        String value = expanded.get(key);
        if (props.containsKey(key)) return PropertyState.exact();
        if ("ro.build.fingerprint".equals(key)) {
            return fingerprint.isEmpty() || fingerprint.equals(derivedFingerprint())
                    ? PropertyState.derived("main_fingerprint") : PropertyState.exact();
        }
        if (isOneOf(key, AndroidVersionTable.FINGERPRINT_KEYS)) {
            return PropertyState.derived("partition_fingerprint");
        }
        if ("build.id.prefix".equals(key)) {
            return PropertyState.derived("build_id_prefix");
        }
        if ("ro.build.version.sdk_full".equals(key)) {
            final int effectiveSdk;
            try {
                effectiveSdk = Integer.parseInt(expanded.get("ro.build.version.sdk").trim());
            } catch (NumberFormatException error) {
                return PropertyState.passthrough();
            }
            if (effectiveSdk < 36) return PropertyState.absent();
            return value.isEmpty() ? PropertyState.derived("sdk_full") : PropertyState.exact();
        }
        if ("ro.product.cpu.abilist64".equals(key)) {
            return PropertyState.derived("abi64");
        }
        if ("ro.product.cpu.abilist32".equals(key)) {
            return PropertyState.derived("abi32");
        }
        if ("ro.hardware.vulkan".equals(key) || "ro.boot.hardware.vulkan".equals(key)) {
            return vulkan.isEmpty() ? PropertyState.derived("vulkan_from_egl")
                    : PropertyState.exact();
        }
        if ("ro.build.description".equals(key)) {
            return PropertyState.derived("build_description");
        }
        if ("ro.build.flavor".equals(key)) {
            return PropertyState.derived("build_flavor");
        }
        if (isPartitionReleaseKey(key)) {
            return PropertyState.derived("partition_release");
        }
        if ("ro.build.date".equals(key)) {
            if (!value.isEmpty()) return PropertyState.exact();
            return !expanded.get("ro.build.date.utc").isEmpty()
                    ? PropertyState.derived("build_date") : PropertyState.passthrough();
        }
        if ("ro.vendor.build.date.utc".equals(key) && value.isEmpty()
                && !expanded.get("ro.build.date.utc").isEmpty()) {
            return PropertyState.derived("build_date_utc");
        }
        if ("ro.build.date.utc".equals(key) || "ro.vendor.build.date.utc".equals(key)
                || "ro.odm.build.date.utc".equals(key)
                || "ro.build.host".equals(key) || "ro.build.user".equals(key)
                || "ro.hardware.gralloc".equals(key) || "ro.hardware.power".equals(key)
                || "kernel.osrelease".equals(key) || "kernel.version".equals(key)
                || "memory.total_kb".equals(key) || "memory.available_kb".equals(key)
                || "screen.width".equals(key) || "screen.height".equals(key)
                || "screen.density".equals(key) || "ro.sf.lcd_density".equals(key)
                || "hardware.cpu.cores".equals(key)
                || "ro.product.cpu.abilist".equals(key)) {
            return value.isEmpty() ? PropertyState.passthrough() : PropertyState.exact();
        }
        if ("ro.product.first_api_level".equals(key)
                || "gsm.version.baseband".equals(key)
                || "ro.strongbox.manufacturer".equals(key)
                || "ro.strongbox.model".equals(key)) {
            return value.isEmpty() ? PropertyState.absent() : PropertyState.exact();
        }
        return PropertyState.exact();
    }

    private static boolean isPartitionReleaseKey(String key) {
        for (String partition : new String[]{
                "vendor", "vendor_dlkm", "odm", "odm_dlkm", "bootimage", "system_dlkm"}) {
            if (key.equals("ro." + partition + ".build.version.release")
                    || key.equals("ro." + partition + ".build.version.release_or_codename")) {
                return true;
            }
        }
        return false;
    }

    private static boolean belongsToPartition(String key, String partition) {
        return key.startsWith("ro.product." + partition + ".")
                || key.startsWith("ro." + partition + ".build.");
    }

    private static boolean isOneOf(String key, String[] keys) {
        for (String candidate : keys) {
            if (candidate.equals(key)) return true;
        }
        return false;
    }

    // Only the keys whose value the edit changes. The rest of the config stays
    // as it is, so preset extras (a Samsung display ID, bootloader or vendor
    // fingerprint) survive edits to unrelated fields.
    public static Map<String, String> changedProperties(DeviceProfile before, DeviceProfile after) {
        Map<String, String> old = before.toProperties();
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : after.toProperties().entrySet()) {
            if (!e.getValue().equals(old.get(e.getKey()))) {
                out.put(e.getKey(), e.getValue());
            }
        }
        // A different build wasn't made on the old one's date.
        if (out.containsKey("ro.build.id") || out.containsKey("ro.build.version.security_patch")) {
            for (String key : AndroidVersionTable.BUILD_DATE_KEYS) {
                if (!raw(key).isEmpty()) {
                    out.put(key, "");
                }
            }
        }
        return out;
    }

    public static DeviceProfile fromConfig() {
        return fromProperties(ConfigManager.getRawProperties());
    }

    public static DeviceProfile fromProperties(Map<String, String> values) {
        DeviceProfile p = new DeviceProfile();
        p.brand = value(values, "ro.product.brand");
        p.manufacturer = value(values, "ro.product.manufacturer");
        p.model = value(values, "ro.product.model");
        p.name = value(values, "ro.product.name");
        p.device = value(values, "ro.product.device");
        p.board = value(values, "ro.product.board");
        p.hardware = value(values, "ro.hardware");
        p.platform = value(values, "ro.board.platform");
        p.socManufacturer = value(values, "ro.soc.manufacturer");
        p.socModel = value(values, "ro.soc.model");
        p.buildId = value(values, "ro.build.id");
        p.incremental = value(values, "ro.build.version.incremental");
        p.securityPatch = value(values, "ro.build.version.security_patch");
        p.release = value(values, "ro.build.version.release");
        p.sdk = (int) parse(value(values, "ro.build.version.sdk"));
        p.characteristics = value(values, "ro.build.characteristics");
        p.bootloaderPrefix = value(values, "bootloader.prefix");
        p.gpuVendor = value(values, "gpu.vendor");
        p.gpuRenderer = value(values, "gpu.renderer");
        p.egl = value(values, "ro.hardware.egl");
        String vulkanName = value(values, "ro.hardware.vulkan");
        p.vulkan = vulkanName.equals(p.egl) ? "" : vulkanName;
        p.screenW = (int) parse(value(values, "screen.width"));
        p.screenH = (int) parse(value(values, "screen.height"));
        p.density = (int) parse(value(values, "screen.density"));
        p.memoryKb = parse(value(values, "memory.total_kb"));
        p.cpuCores = (int) parse(value(values, "hardware.cpu.cores"));
        // Blank (auto) while it still matches the fields, so edits re-derive it.
        String fp = value(values, "ro.build.fingerprint");
        p.fingerprint = fp.equals(p.derivedFingerprint()) ? "" : fp;
        return p;
    }

    public String fingerprint() {
        return fingerprint.isEmpty() ? derivedFingerprint() : fingerprint;
    }

    // "Samsung · Galaxy S25 Ultra (SM-S938B) · Android 16"
    public String label() {
        String product = marketName.isEmpty() || marketName.equals(model)
                ? model : marketName + " (" + model + ")";
        return displayBrand() + " · " + product + " · Android " + release;
    }

    // "Google Pixel 7 Pro"; no brand prefix when the model already has it.
    public String displayName() {
        if (model.toLowerCase(Locale.ROOT).startsWith(brand.toLowerCase(Locale.ROOT))) {
            return model;
        }
        return (displayBrand() + " " + model).trim();
    }

    private String derivedFingerprint() {
        if (!allSet(brand, name, device, release, buildId, incremental)) return "";
        return brand + "/" + name + "/" + device + ":" + release + "/" + buildId + "/"
                + incremental + ":user/release-keys";
    }

    private String displayBrand() {
        if (brand.isEmpty()) return "";
        return brand.substring(0, 1).toUpperCase(Locale.ROOT) + brand.substring(1);
    }

    private static boolean allSet(String... values) {
        for (String v : values) {
            if (v.isEmpty()) return false;
        }
        return true;
    }

    private static String raw(String key) {
        return ConfigManager.getRawProperty(key);
    }

    private static String value(Map<String, String> values, String key) {
        String value = values.get(key);
        return value == null ? "" : value;
    }

    private static long parse(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static String number(long value) {
        return value > 0 ? Long.toString(value) : "";
    }
}
