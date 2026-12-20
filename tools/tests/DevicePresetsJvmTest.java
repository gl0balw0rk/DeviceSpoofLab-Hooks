package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import java.util.List;
import org.json.JSONException;

public final class DevicePresetsJvmTest {
    public static void main(String[] args) throws Exception {
        parseRealJsonMetadata();
        rejectMalformedJson();
        rejectInvalidStateWithContext();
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

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
