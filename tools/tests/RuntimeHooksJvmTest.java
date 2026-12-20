package com.devicespooflab.hooks;

import android.app.ActivityManager;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.BatteryManager;
import android.util.DisplayMetrics;
import android.view.Display;

import com.devicespooflab.hooks.hooks.BatteryHooks;
import com.devicespooflab.hooks.hooks.DisplayHooks;
import com.devicespooflab.hooks.hooks.HardwareHooks;
import com.devicespooflab.hooks.hooks.StorageHooks;
import com.devicespooflab.hooks.hooks.WebViewHooks;
import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.utils.ConfigManager;
import com.devicespooflab.hooks.utils.LegacyProfileSupport;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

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
        run("explicit CPU passthrough cannot use cpuinfo alias", RuntimeHooksJvmTest::testExplicitCpuPassthroughCannotUseAlias);
        run("hardware runtime callback preserves explicit passthrough", RuntimeHooksJvmTest::testHardwareRuntimeCallbackPreservesPassthrough);
        run("display Point and Rect callbacks respect partial missing values", RuntimeHooksJvmTest::testDisplayPointAndRectCallbacks);
        run("exact zero runtime values remain valid", RuntimeHooksJvmTest::testExactZeroRuntimeValues);
        run("partial WebView screen data disables screen patch", RuntimeHooksJvmTest::testPartialWebViewScreenDisablesPatch);
        run("GPU passthrough avoids historical WebView fallback", RuntimeHooksJvmTest::testGpuPassthroughAvoidsHistoricalFallback);
        run("absent GPU avoids historical WebView fallback", RuntimeHooksJvmTest::testAbsentGpuAvoidsHistoricalFallback);
        run("exact GPU values reach WebView", RuntimeHooksJvmTest::testExactGpuValuesReachWebView);
        run("unowned legacy GPU fallback remains compatible", RuntimeHooksJvmTest::testLegacyGpuFallbackCompatibility);
        run("legacy cpuinfo alias works only before explicit passthrough", RuntimeHooksJvmTest::testLegacyCpuAlias);
        System.out.println("Runtime hooks result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void testMemoryPassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "memory.total_kb");
        pass(config, "memory.available_kb");
        setConfig(config);
        Long total = ConfigManager.getMemoryTotalBytes();
        Long availableKb = ConfigManager.getMemoryAvailableKb();
        require(total == null && availableKb == null,
                "passthrough memory used a historical ConfigManager fallback");
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        info.totalMem = 8589934592L;
        info.availMem = 3221225472L;
        applyMemory(info, total, availableKb == null ? null : availableKb * 1024L);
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
        Long totalBytes = ConfigManager.getMemoryTotalBytes();
        Long availableKb = ConfigManager.getMemoryAvailableKb();
        require(totalBytes != null && availableKb != null,
                "exact memory did not reach ConfigManager");
        applyMemory(info, totalBytes, availableKb * 1024L);
        require(info.totalMem == 8589934592L, "exact total memory not applied");
        require(info.availMem == 4294967296L, "exact available memory not applied");

        String script = buildWebViewScript();
        require(script.contains("var MEMORY = 8;"), "exact 8 GiB memory not applied to WebView");
        DisplayMetrics metrics = new DisplayMetrics();
        applyDisplayMetrics(metrics);
        require(metrics.widthPixels == 1440 && metrics.heightPixels == 3088
                        && metrics.densityDpi == 450,
                "exact display values not applied");

        XposedHelpers.clearHooksForTest();
        DisplayHooks.hook(new XC_LoadPackage.LoadPackageParam());
        Point point = new Point();
        XC_MethodHook.MethodHookParam pointParam = new XC_MethodHook.MethodHookParam();
        pointParam.args = new Object[]{point};
        invokeHook(XposedHelpers.getHookForTest(Display.class, "getRealSize"), pointParam);
        require(point.x == 1440 && point.y == 3088, "exact Point values not applied");

        XC_MethodHook.MethodHookParam rectParam = new XC_MethodHook.MethodHookParam();
        invokeHook(XposedHelpers.getHookForTest(
                Class.forName("android.view.WindowMetrics"), "getBounds"), rectParam);
        Rect rect = (Rect) rectParam.getResult();
        require(rect.right == 1440 && rect.bottom == 3088, "exact Rect values not applied");
    }

    private static void testExactTotalWithPassthroughAvailable() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "memory.total_kb", "8388608");
        pass(config, "memory.available_kb");
        setConfig(config);
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        info.totalMem = 1073741824L;
        info.availMem = 268435456L;
        Long totalBytes = ConfigManager.getMemoryTotalBytes();
        Long availableKb = ConfigManager.getMemoryAvailableKb();
        require(totalBytes != null && availableKb == null,
                "exact total/passthrough available state was lost");
        applyMemory(info, totalBytes, availableKb == null ? null : availableKb * 1024L);
        require(info.totalMem == 8589934592L, "exact total was not applied independently");
        require(info.availMem == 268435456L,
                "passthrough available memory changed without an explicit derivation");
    }

    private static void testExplicitCpuPassthroughCannotUseAlias() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "hardware.cpu.cores");
        exact(config, "cpuinfo.cores", "8");
        setConfig(config);
        require(cpuCoreCount() == null,
                "cpuinfo alias overrode explicit hardware.cpu.cores passthrough");
        System.out.println("PASS: explicit CPU passthrough cannot use cpuinfo alias");
    }

    private static void testHardwareRuntimeCallbackPreservesPassthrough() throws Exception {
        Map<String, String> config = new HashMap<>();
        pass(config, "hardware.cpu.cores");
        exact(config, "cpuinfo.cores", "8");
        setConfig(config);
        XposedHelpers.clearHooksForTest();
        HardwareHooks.hook(new XC_LoadPackage.LoadPackageParam());
        XC_MethodHook hook = XposedHelpers.getHookForTest(Runtime.class, "availableProcessors");
        require(hook != null, "Runtime availableProcessors hook was not captured");
        XC_MethodHook.MethodHookParam param = new XC_MethodHook.MethodHookParam();
        param.setResult(16);
        invokeHook(hook, param);
        require(Integer.valueOf(16).equals(param.getResult()),
                "runtime callback overrode passthrough cores");
        System.out.println("PASS: hardware runtime callback preserves passthrough");
    }

    private static void testDisplayPointAndRectCallbacks() throws Exception {
        String[] missingSize = {"screen.width", "screen.height"};
        for (String missing : missingSize) {
            Map<String, String> config = new HashMap<>();
            exact(config, "screen.width", "1440");
            exact(config, "screen.height", "3088");
            pass(config, missing);
            config.put("hooks.spoof_display", "1");
            setConfig(config);
            XposedHelpers.clearHooksForTest();
            DisplayHooks.hook(new XC_LoadPackage.LoadPackageParam());

            Point point = new Point();
            point.x = 12;
            point.y = 34;
            XC_MethodHook.MethodHookParam pointParam = new XC_MethodHook.MethodHookParam();
            pointParam.args = new Object[]{point};
            invokeHook(XposedHelpers.getHookForTest(Display.class, "getRealSize"), pointParam);
            require(point.x == 12 && point.y == 34,
                    "Point changed with missing " + missing);

            Rect original = new Rect(1, 2, 3, 4);
            XC_MethodHook.MethodHookParam rectParam = new XC_MethodHook.MethodHookParam();
            rectParam.setResult(original);
            invokeHook(XposedHelpers.getHookForTest(
                    Class.forName("android.view.WindowMetrics"), "getBounds"), rectParam);
            require(rectParam.getResult() == original && original.left == 1
                            && original.top == 2 && original.right == 3 && original.bottom == 4,
                    "Rect changed with missing " + missing);
        }

        String[] missingMetrics = {"screen.width", "screen.height", "screen.density"};
        for (String missing : missingMetrics) {
            Map<String, String> config = new HashMap<>();
            exact(config, "screen.width", "1440");
            exact(config, "screen.height", "3088");
            exact(config, "screen.density", "450");
            pass(config, missing);
            setConfig(config);
            DisplayMetrics metrics = new DisplayMetrics();
            metrics.widthPixels = 1080;
            metrics.heightPixels = 2400;
            metrics.densityDpi = 420;
            applyDisplayMetrics(metrics);
            require(metrics.widthPixels == 1080 && metrics.heightPixels == 2400
                            && metrics.densityDpi == 420,
                    "DisplayMetrics changed with missing " + missing);
        }
        System.out.println("PASS: display Point, Rect and individual missing metrics");
    }

    private static void testExactZeroRuntimeValues() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "memory.total_kb", "0");
        exact(config, "memory.available_kb", "0");
        exact(config, "battery.charge_counter_uah", "0");
        exact(config, "storage.total_bytes", "0");
        exact(config, "storage.available_bytes", "0");
        setConfig(config);
        require(Long.valueOf(0).equals(ConfigManager.getMemoryTotalBytes()),
                "exact zero memory total was discarded");
        require(Long.valueOf(0).equals(ConfigManager.getMemoryAvailableKb()),
                "exact zero available memory was discarded");
        require(Long.valueOf(0).equals(
                        batteryOverride(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)),
                "exact zero battery counter was discarded");
        require(Long.valueOf(0).equals(storageValue(1)), "exact zero storage was discarded");
        require(buildWebViewScript().contains("var MEMORY = 0;"),
                "exact zero WebView memory was converted to null");
        System.out.println("PASS: exact zero runtime values remain valid");
    }

    private static void testPartialWebViewScreenDisablesPatch() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "screen.width", "1080");
        pass(config, "screen.height");
        pass(config, "screen.density");
        config.put("hooks.spoof_display", "1");
        setConfig(config);
        String script = buildWebViewScript();
        require(script.contains("var SPOOF_SCREEN = false;"),
                "partial screen data did not disable screen patch");
        require(script.contains("var SCREEN_H = 0;"),
                "missing screen height was fabricated");
        System.out.println("PASS: partial WebView screen data disables patch");
    }

    private static void testLegacyCpuAlias() throws Exception {
        Map<String, String> raw = new HashMap<>();
        raw.put("cpuinfo.cores", "8");
        ProfileSnapshot unusedDefault = new ProfileSnapshot(
                Collections.<String, String>emptyMap(), Collections.emptyMap());
        Map<String, String> normalized = LegacyProfileSupport.normalizeLegacy(
                raw, unusedDefault, Collections.<String, String>emptyMap());
        setConfig(normalized);
        require(Integer.valueOf(8).equals(cpuCoreCount()),
                "legacy cpuinfo.cores did not populate hardware.cpu.cores");

        Map<String, String> explicit = new HashMap<>();
        pass(explicit, "hardware.cpu.cores");
        exact(explicit, "cpuinfo.cores", "8");
        setConfig(explicit);
        require(cpuCoreCount() == null,
                "explicit passthrough was replaced by the legacy alias");
        System.out.println("PASS: legacy CPU alias preserves explicit passthrough");
    }

    private static void invokeHook(XC_MethodHook hook, XC_MethodHook.MethodHookParam param)
            throws Exception {
        require(hook != null, "missing captured hook");
        Method method = hook.getClass().getDeclaredMethod("afterHookedMethod",
                XC_MethodHook.MethodHookParam.class);
        method.setAccessible(true);
        method.invoke(hook, param);
    }

    private static void testGpuPassthroughAvoidsHistoricalFallback() throws Exception {
        Map<String, String> config = new HashMap<>();
        for (String key : new String[]{"gpu.vendor", "gpu.renderer",
                "gpu.unmasked_vendor", "gpu.unmasked_renderer"}) {
            pass(config, key);
        }
        setConfig(config);
        require(ConfigManager.getGpuVendor() == null && ConfigManager.getGpuRenderer() == null,
                "explicit GPU passthrough resolved through a historical default");
        String script = buildWebViewScript();
        require(script.contains("var GPU_VENDOR = \"\";")
                        && script.contains("var GPU_RENDERER = \"\";"),
                "WebView GPU passthrough did not produce empty no-op values");
        require(!script.contains("Mali-G710"),
                "WebView script contains another device's GPU renderer during passthrough");
    }

    private static void testAbsentGpuAvoidsHistoricalFallback() throws Exception {
        Map<String, String> config = new HashMap<>();
        for (String key : new String[]{"gpu.vendor", "gpu.renderer",
                "gpu.unmasked_vendor", "gpu.unmasked_renderer"}) {
            config.put("_profile.state." + key, "absent");
        }
        setConfig(config);
        require(ConfigManager.getGpuVendor() == null && ConfigManager.getGpuRenderer() == null,
                "absent GPU resolved through a historical default");
        String script = buildWebViewScript();
        require(script.contains("var GPU_VENDOR = \"\";")
                        && script.contains("var GPU_RENDERER = \"\";")
                        && !script.contains("Mali-G710"),
                "absent GPU still reaches WebView as another device's renderer");
    }

    private static void testExactGpuValuesReachWebView() throws Exception {
        Map<String, String> config = new HashMap<>();
        exact(config, "gpu.vendor", "Qualcomm");
        exact(config, "gpu.renderer", "Adreno (TM) 740");
        setConfig(config);
        require("Qualcomm".equals(ConfigManager.getGpuVendor())
                        && "Adreno (TM) 740".equals(ConfigManager.getGpuRenderer()),
                "exact GPU values did not resolve");
        String script = buildWebViewScript();
        require(script.contains("var GPU_VENDOR = \"Qualcomm\";")
                        && script.contains("var GPU_RENDERER = \"Adreno (TM) 740\";"),
                "exact GPU values did not reach the real WebView script");
    }

    private static void testLegacyGpuFallbackCompatibility() throws Exception {
        setConfig(new HashMap<>());
        require("ARM".equals(ConfigManager.getGpuVendor())
                        && "Mali-G710".equals(ConfigManager.getGpuRenderer()),
                "unowned legacy GPU fallback changed");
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
