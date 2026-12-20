package com.devicespooflab.hooks;

import com.devicespooflab.hooks.utils.ConfigManager;

import java.lang.reflect.Field;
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
        System.out.println("PASS: Java native transport preserves exact-empty and separates absent");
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
