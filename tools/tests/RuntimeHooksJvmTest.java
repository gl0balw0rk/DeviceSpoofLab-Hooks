package com.devicespooflab.hooks;

import android.app.ActivityManager;
import android.os.BatteryManager;
import android.util.DisplayMetrics;

import com.devicespooflab.hooks.hooks.BatteryHooks;
import com.devicespooflab.hooks.hooks.DisplayHooks;
import com.devicespooflab.hooks.hooks.HardwareHooks;
import com.devicespooflab.hooks.hooks.StorageHooks;
import com.devicespooflab.hooks.hooks.WebViewHooks;
import com.devicespooflab.hooks.utils.ConfigManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public final class RuntimeHooksJvmTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        run("memory passthrough preserves original values", RuntimeHooksJvmTest::testMemoryPassthrough);
        run("battery passthrough returns no override", RuntimeHooksJvmTest::testBatteryPassthrough);
        run("storage passthrough returns no override", RuntimeHooksJvmTest::testStoragePassthrough);
        run("WebView memory passthrough uses JavaScript null", RuntimeHooksJvmTest::testWebViewPassthrough);
        run("display and CPU passthrough preserve original values", RuntimeHooksJvmTest::testDisplayAndCpuPassthrough);
        run("exact runtime values are applied", RuntimeHooksJvmTest::testExactRuntimeValues);
        run("exact total with passthrough available preserves original availability", RuntimeHooksJvmTest::testExactTotalWithPassthroughAvailable);
        System.out.println("Runtime hooks result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void testMemoryPassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "memory.total_kb");
        pass(config, "memory.available_kb");
        setConfig(config);
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        info.totalMem = 8589934592L;
        info.availMem = 3221225472L;
        applyMemory(info, null, null);
        require(info.totalMem == 8589934592L, "total memory changed during passthrough");
        require(info.availMem == 3221225472L, "available memory changed during passthrough");
    }

    private static void testBatteryPassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "battery.charge_counter_uah");
        pass(config, "battery.energy_counter_nwh");
        setConfig(config);
        require(batteryOverride(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) == null,
                "charge counter override exists during passthrough");
        require(batteryOverride(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER) == null,
                "energy counter override exists during passthrough");
    }

    private static void testStoragePassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "storage.total_bytes");
        pass(config, "storage.available_bytes");
        setConfig(config);
        require(storageValue(1) == null, "storage total override exists during passthrough");
        require(storageValue(2) == null, "storage available override exists during passthrough");
    }

    private static void testWebViewPassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "memory.total_kb");
        pass(config, "memory.available_kb");
        setConfig(config);
        String script = buildWebViewScript();
        require(script.contains("var MEMORY = null;"), "WebView memory is not null during passthrough");
        require(script.contains("MEMORY !== null"), "WebView memory guard is missing");
    }

    private static void testDisplayAndCpuPassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "hardware.cpu.cores");
        pass(config, "screen.width");
        pass(config, "screen.height");
        pass(config, "screen.density");
        config.put("hooks.spoof_display", "1");
        setConfig(config);
        require(cpuCoreCount() == null,
                "CPU count uses historical fallback during passthrough");
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.widthPixels = 1080;
        metrics.heightPixels = 2400;
        metrics.densityDpi = 420;
        applyDisplayMetrics(metrics);
        require(metrics.widthPixels == 1080 && metrics.heightPixels == 2400
                        && metrics.densityDpi == 420,
                "display metrics changed without evidence");
    }

    private static void testExactRuntimeValues() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "memory.total_kb", "8388608");
        exact(config, "memory.available_kb", "4194304");
        exact(config, "battery.charge_counter_uah", "123");
        exact(config, "battery.energy_counter_nwh", "456");
        exact(config, "storage.total_bytes", "1000000");
        exact(config, "storage.available_bytes", "400000");
        exact(config, "hardware.cpu.cores", "8");
        exact(config, "screen.width", "1440");
        exact(config, "screen.height", "3088");
        exact(config, "screen.density", "450");
        config.put("hooks.spoof_display", "1");
        setConfig(config);

        require(Long.valueOf(123).equals(
                        batteryOverride(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)),
                "exact charge counter not applied");
        require(Long.valueOf(456).equals(
                        batteryOverride(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER)),
                "exact energy counter not applied");
        require(Long.valueOf(1000000).equals(storageValue(1)), "exact storage total not applied");
        require(Long.valueOf(400000).equals(storageValue(2)), "exact storage available not applied");
        require(Integer.valueOf(8).equals(cpuCoreCount()), "exact CPU count not applied");

        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        info.totalMem = 1073741824L;
        info.availMem = 268435456L;
        Long totalKb = ConfigManager.getProfileLong("memory.total_kb");
        Long availableKb = ConfigManager.getProfileLong("memory.available_kb");
        require(totalKb != null && availableKb != null, "exact memory did not reach ConfigManager");
        applyMemory(info, totalKb * 1024L, availableKb * 1024L);
        require(info.totalMem == 8589934592L, "exact total memory not applied");
        require(info.availMem == 4294967296L, "exact available memory not applied");

        String script = buildWebViewScript();
        require(script.contains("var MEMORY = 8;"), "exact 8 GiB memory not applied to WebView");
        DisplayMetrics metrics = new DisplayMetrics();
        applyDisplayMetrics(metrics);
        require(metrics.widthPixels == 1440 && metrics.heightPixels == 3088
                        && metrics.densityDpi == 450,
                "exact display values not applied");
    }

    private static void testExactTotalWithPassthroughAvailable() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "memory.total_kb", "8388608");
        pass(config, "memory.available_kb");
        setConfig(config);
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        info.totalMem = 1073741824L;
        info.availMem = 268435456L;
        Long totalKb = ConfigManager.getProfileLong("memory.total_kb");
        Long availableKb = ConfigManager.getProfileLong("memory.available_kb");
        require(totalKb != null && availableKb == null,
                "exact total/passthrough available state was lost");
        applyMemory(info, totalKb * 1024L, availableKb);
        require(info.totalMem == 8589934592L, "exact total was not applied independently");
        require(info.availMem == 268435456L,
                "passthrough available memory changed without an explicit derivation");
    }

    private static Integer cpuCoreCount() throws Exception {
        Method method = ConfigManager.class.getDeclaredMethod("getCpuCoreCount");
        method.setAccessible(true);
        return (Integer) method.invoke(null);
    }

    private static void applyMemory(ActivityManager.MemoryInfo info, Long total, Long available)
            throws Exception {
        Method method = HardwareHooks.class.getDeclaredMethod("applyMemoryInfo",
                ActivityManager.MemoryInfo.class, Long.class, Long.class);
        method.setAccessible(true);
        method.invoke(null, info, total, available);
    }

    private static Long batteryOverride(int id) throws Exception {
        Method method = BatteryHooks.class.getDeclaredMethod("overrideFor", int.class);
        method.setAccessible(true);
        return (Long) method.invoke(null, id);
    }

    private static Long storageValue(int what) throws Exception {
        Method method = StorageHooks.class.getDeclaredMethod("value", int.class);
        method.setAccessible(true);
        return (Long) method.invoke(null, what);
    }

    private static String buildWebViewScript() throws Exception {
        Method method = WebViewHooks.class.getDeclaredMethod(
                "buildScript", boolean.class, boolean.class);
        method.setAccessible(true);
        return (String) method.invoke(null, false, false);
    }

    private static void applyDisplayMetrics(DisplayMetrics metrics) throws Exception {
        Method method = DisplayHooks.class.getDeclaredMethod(
                "applySpoofedMetrics", DisplayMetrics.class);
        method.setAccessible(true);
        method.invoke(null, metrics);
    }

    private static void exact(Map<String, String> config, String key, String value) {
        config.put(key, value);
        config.put("_profile.state." + key, "exact");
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
