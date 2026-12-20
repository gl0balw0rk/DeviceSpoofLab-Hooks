package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.json.JSONException;

public final class DevicePresetsJvmTest {
    public static void main(String[] args) throws Exception {
        parseRealJsonMetadata();
        rejectMalformedJson();
        rejectInvalidStateWithContext();
        rejectMetadataErrorsWithProfileIndex();
        rejectEffectiveVersionOverrides();
        selectCurrentPresetWithDerivedFingerprint();
        System.out.println("PASS: real DevicePresets org.json parser tests");
    }

    private static void parseRealJsonMetadata() throws Exception {
        List<DeviceProfile> profiles = DevicePresets.parse(
                "[{\"brand\":\"samsung\",\"manufacturer\":\"samsung\",\"model\":\"SM-S918B\","
                + "\"name\":\"dm3qxxx\",\"device\":\"dm3q\",\"board\":\"kalama\","
                + "\"hardware\":\"qcom\",\"platform\":\"kalama\","
                + "\"buildId\":\"AP3A.240905.015.A2\","
                + "\"incremental\":\"S918BXXU8DYD9\",\"securityPatch\":\"2025-04-01\","
                + "\"release\":\"15\",\"sdk\":35,"
                + "\"fingerprint\":\"samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys\","
                + "\"memoryKb\":0,\"states\":{\"memory.total_kb\":\"passthrough\"},"
                + "\"partitions\":{\"system_dlkm\":\"absent\"}}]"
        );
        require(profiles.size() == 1, "one profile");
        require(profiles.get(0).stateOverrides.get("memory.total_kb").kind()
                == PropertyState.Kind.PASSTHROUGH, "real state parser");
        require(profiles.get(0).partitionPolicies.get("system_dlkm")
                == PropertyState.Kind.ABSENT, "real partition parser");
        System.out.println("PASS: real org.json metadata parsing");
    }

    private static void rejectMalformedJson() {
        boolean rejected = false;
        try {
            DevicePresets.parse("[{");
        } catch (JSONException expected) {
            rejected = true;
        }
        require(rejected, "malformed JSON rejected");
        System.out.println("PASS: malformed JSON rejected");
    }

    private static void rejectInvalidStateWithContext() {
        boolean rejected = false;
        try {
            DevicePresets.parse(
                    "[{\"brand\":\"samsung\",\"manufacturer\":\"samsung\",\"model\":\"SM-S918B\","
                    + "\"name\":\"dm3qxxx\",\"device\":\"dm3q\",\"board\":\"kalama\","
                    + "\"hardware\":\"qcom\",\"platform\":\"kalama\","
                    + "\"buildId\":\"AP3A.240905.015.A2\","
                    + "\"incremental\":\"S918BXXU8DYD9\",\"securityPatch\":\"2025-04-01\","
                    + "\"release\":\"15\",\"sdk\":35,"
                    + "\"fingerprint\":\"samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys\","
                    + "\"states\":{\"memory.total_kb\":\"derived:\"}}]"
            );
        } catch (JSONException expected) {
            rejected = expected.getMessage().contains("memory.total_kb");
        }
        require(rejected, "invalid state names its property");
        System.out.println("PASS: invalid state context");
    }

    private static void rejectMetadataErrorsWithProfileIndex() {
        String valid = validProfileJson();
        String invalidState = valid.substring(0, valid.length() - 1)
                + ",\"states\":{\"memory.total_kb\":\"derived:\"}}";
        String[] documents = {
                "[" + valid + "," + invalidState + "]",
                "[" + valid + ",{\"states\":[]}]",
                "[" + valid + ",{\"partitions\":\"bad\"}]",
                "[" + valid + ",{\"states\":{\"memory.total_kb\":1}}]",
                "[" + valid + ",{\"partitions\":{\"system_dlkm\":\"exact\"}}]",
        };
        String[][] expected = {
                {"Preset 1", "memory.total_kb"},
                {"Preset 1", "states", "object"},
                {"Preset 1", "partitions", "object"},
                {"Preset 1", "memory.total_kb"},
                {"Preset 1", "system_dlkm"},
        };
        for (int i = 0; i < documents.length; i++) {
            try {
                DevicePresets.parse(documents[i]);
                throw new AssertionError("invalid metadata accepted at case " + i);
            } catch (JSONException error) {
                for (String fragment : expected[i]) {
                    require(error.getMessage().contains(fragment),
                            "error missing " + fragment + ": " + error.getMessage());
                }
            }
        }
        System.out.println("PASS: metadata errors include profile index and key");
    }

    private static void rejectEffectiveVersionOverrides() {
        String valid = validProfileJson();
        String invalidSdk = valid.substring(0, valid.length() - 1)
                + ",\"props\":{\"ro.build.version.sdk\":\"36\"}}";
        String invalidRelease = valid.substring(0, valid.length() - 1)
                + ",\"props\":{\"ro.build.version.release\":\"14\"}}";
        String[] documents = {"[" + invalidSdk + "]", "[" + invalidRelease + "]"};
        String[] expectedKeys = {"ro.build.version.sdk", "ro.build.version.release"};
        for (int i = 0; i < documents.length; i++) {
            try {
                DevicePresets.parse(documents[i]);
                throw new AssertionError("effective version override accepted: " + expectedKeys[i]);
            } catch (JSONException error) {
                require(error.getMessage().contains(expectedKeys[i]),
                        "effective version error names its key: " + error.getMessage());
            }
        }
        System.out.println("PASS: effective SDK and release overrides rejected");
    }

    private static void selectCurrentPresetWithDerivedFingerprint() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get(
                "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
        List<DeviceProfile> profiles = DevicePresets.parse(json);
        ProfileSnapshot current = profiles.get(0).toSnapshot();
        require(!current.toPersistedMap().containsKey("ro.build.fingerprint"),
                "S23 fixture unexpectedly stores its derived fingerprint as raw");
        String resolved = current.resolve("ro.build.fingerprint");
        require(profiles.get(0).fingerprint().equals(resolved),
                "derived S23 fingerprint does not match its preset");
        require(DevicePresets.findPresetIndex(profiles, resolved) == 0,
                "current S23 preset is not selected from its derived fingerprint");
        require(DevicePresets.findPresetIndex(profiles, "missing-fingerprint") == -1,
                "unknown fingerprint selected a preset");
        System.out.println("PASS: current preset selection uses the resolved fingerprint");
    }

    private static String validProfileJson() {
        return "{\"brand\":\"samsung\",\"manufacturer\":\"samsung\",\"model\":\"SM-S918B\","
                + "\"name\":\"dm3qxxx\",\"device\":\"dm3q\",\"board\":\"kalama\","
                + "\"hardware\":\"qcom\",\"platform\":\"kalama\","
                + "\"buildId\":\"AP3A.240905.015.A2\","
                + "\"incremental\":\"S918BXXU8DYD9\",\"securityPatch\":\"2025-04-01\","
                + "\"release\":\"15\",\"sdk\":35,"
                + "\"fingerprint\":\"samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys\"}";
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
