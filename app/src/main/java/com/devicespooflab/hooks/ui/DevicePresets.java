package com.devicespooflab.hooks.ui;

import android.content.Context;

import com.devicespooflab.hooks.profile.ProfileSnapshotValidator;
import com.devicespooflab.hooks.profile.PropertyState;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

// Built-in devices from assets/device_presets.json: an array of objects keyed
// like the DeviceProfile fields, plus optional props and state metadata.
public final class DevicePresets {

    private static final String ASSET = "device_presets.json";

    public static List<DeviceProfile> load(Context context) {
        try (InputStream in = context.getAssets().open(ASSET)) {
            return parse(readFully(in));
        } catch (IOException | JSONException e) {
            android.util.Log.w("DeviceSpoofLab",
                    "Failed to load " + ASSET + ": " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public static List<DeviceProfile> parse(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<DeviceProfile> presets = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            DeviceProfile profile;
            try {
                profile = parse(array.getJSONObject(i));
            } catch (JSONException error) {
                throw new JSONException("Preset " + i + ": " + error.getMessage());
            }
            try {
                List<String> errors = ProfileSnapshotValidator.validate(
                        profile.toSnapshot(),
                        ProfileSnapshotValidator.ValidationMode.BUILT_IN_PRESET);
                if (!errors.isEmpty()) {
                    throw new JSONException("Preset " + i + ": " + String.join("; ", errors));
                }
            } catch (IllegalArgumentException error) {
                throw new JSONException("Preset " + i + ": " + error.getMessage());
            }
            presets.add(profile);
        }
        return presets;
    }

    private static DeviceProfile parse(JSONObject o) throws JSONException {
        DeviceProfile p = new DeviceProfile();
        p.brand = o.optString("brand");
        p.manufacturer = o.optString("manufacturer");
        p.model = o.optString("model");
        p.marketName = o.optString("marketName");
        p.name = o.optString("name");
        p.device = o.optString("device");
        p.board = o.optString("board");
        p.hardware = o.optString("hardware");
        p.platform = o.optString("platform");
        p.socManufacturer = o.optString("socManufacturer");
        p.socModel = o.optString("socModel");
        p.buildId = o.optString("buildId");
        p.incremental = o.optString("incremental");
        p.securityPatch = o.optString("securityPatch");
        p.release = o.optString("release");
        p.sdk = o.optInt("sdk");
        p.fingerprint = o.optString("fingerprint");
        p.characteristics = o.optString("characteristics");
        p.bootloaderPrefix = o.optString("bootloaderPrefix");
        p.gpuVendor = o.optString("gpuVendor");
        p.gpuRenderer = o.optString("gpuRenderer");
        p.egl = o.optString("egl");
        p.vulkan = o.optString("vulkan");
        p.screenW = o.optInt("screenW");
        p.screenH = o.optInt("screenH");
        p.density = o.optInt("density");
        p.memoryKb = o.optLong("memoryKb");
        p.cpuCores = o.optInt("cpuCores");
        JSONObject props = o.optJSONObject("props");
        if (props != null) {
            for (Iterator<String> it = props.keys(); it.hasNext(); ) {
                String key = it.next();
                p.props.put(key, props.getString(key));
            }
        }
        if (o.has("states") && o.optJSONObject("states") == null) {
            throw new JSONException("states must be an object");
        }
        JSONObject states = o.optJSONObject("states");
        if (states != null) {
            for (Iterator<String> it = states.keys(); it.hasNext(); ) {
                String key = it.next();
                try {
                    p.stateOverrides.put(key, PropertyState.parse(states.getString(key)));
                } catch (IllegalArgumentException error) {
                    throw new JSONException("Invalid state for " + key + ": "
                            + error.getMessage());
                }
            }
        }
        if (o.has("partitions") && o.optJSONObject("partitions") == null) {
            throw new JSONException("partitions must be an object");
        }
        JSONObject partitions = o.optJSONObject("partitions");
        if (partitions != null) {
            for (Iterator<String> it = partitions.keys(); it.hasNext(); ) {
                String key = it.next();
                try {
                    PropertyState.Kind policy = PropertyState.Kind.valueOf(
                            partitions.getString(key).toUpperCase(Locale.ROOT));
                    if (policy == PropertyState.Kind.EXACT) {
                        throw new IllegalArgumentException("exact is not a partition policy");
                    }
                    p.partitionPolicies.put(key, policy);
                } catch (IllegalArgumentException error) {
                    throw new JSONException("Invalid partition policy for " + key + ": "
                            + error.getMessage());
                }
            }
        }
        return p;
    }

    public static int findPresetIndex(List<DeviceProfile> presets, String fingerprint) {
        if (fingerprint == null) return -1;
        for (int i = 0; i < presets.size(); i++) {
            if (fingerprint.equals(presets.get(i).fingerprint())) return i;
        }
        return -1;
    }

    private static String readFully(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }
        return out.toString("UTF-8");
    }

    private DevicePresets() {}
}
