package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import com.devicespooflab.hooks.ui.DevicePresets;
import com.devicespooflab.hooks.ui.DeviceProfile;
import com.devicespooflab.hooks.hooks.BuildHooks;
import com.devicespooflab.hooks.hooks.SystemPropertiesHooks;
import com.devicespooflab.hooks.utils.ConfigManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class StateAwareHooksJvmTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        run("SystemProperties callbacks dispatch every profile state",
                StateAwareHooksJvmTest::testSystemPropertyCallbacks);
        run("Build.Partition callback respects absent passthrough derived and GRF",
                StateAwareHooksJvmTest::testPartitionFingerprintCallback);
        run("Build static fields preserve passthrough without historical defaults",
                StateAwareHooksJvmTest::testBuildStaticFields);
        System.out.println("State-aware hooks result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void testSystemPropertyCallbacks() throws Exception {
        Map<String, String> config = baseConfig();
        exact(config, "ro.build.version.base_os", "");
        derived(config, "ro.build.fingerprint", "main_fingerprint");
        derived(config, "ro.system.build.fingerprint", "partition_fingerprint");
        pass(config, "ro.build.host");
        absent(config, "ro.system_dlkm.build.fingerprint");
        setConfig(config);

        XposedHelpers.clearHooksForTest();
        XC_LoadPackage.LoadPackageParam lpparam = new XC_LoadPackage.LoadPackageParam();
        lpparam.classLoader = StateAwareHooksJvmTest.class.getClassLoader();
        SystemPropertiesHooks.hook(lpparam);
        Class<?> systemProperties = Class.forName("android.os.SystemProperties");
        XC_MethodHook get = XposedHelpers.getHookForTest(
                systemProperties, "get", String.class);
        XC_MethodHook getDefault = XposedHelpers.getHookForTest(
                systemProperties, "get", String.class, String.class);
        XC_MethodHook getInt = XposedHelpers.getHookForTest(
                systemProperties, "getInt", String.class, int.class);
        require(get != null && getDefault != null && getInt != null,
                "SystemProperties hooks were not captured with their real signatures");

        String expectedFingerprint = "samsung/dm3qxxx/dm3q:15/"
                + "AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys";
        assertAfter(get, new Object[]{"ro.build.version.base_os"},
                "host-base-os", "", "exact-empty get(String)");
        assertAfter(getDefault, new Object[]{"ro.build.version.base_os", "caller-default"},
                "host-base-os", "caller-default", "exact-empty get(String,default)");
        assertAfter(get, new Object[]{"ro.build.fingerprint"},
                "host-fingerprint", expectedFingerprint, "derived main fingerprint");
        assertAfter(get, new Object[]{"ro.system.build.fingerprint"},
                "host-system-fingerprint", expectedFingerprint, "derived partition fingerprint");
        assertAfter(get, new Object[]{"ro.build.host"},
                "host-build", "host-build", "passthrough build host");
        assertAfter(get, new Object[]{"ro.system_dlkm.build.fingerprint"},
                "host-absent-fingerprint", "", "absent property becomes unset");
        assertAfter(getDefault, new Object[]{"ro.system_dlkm.build.fingerprint", "caller-default"},
                "host-absent-fingerprint", "caller-default", "absent property uses caller default");
        assertAfter(getInt, new Object[]{"ro.system_dlkm.build.fingerprint", 7},
                99, 7, "absent typed property uses caller default");
        require(expectedFingerprint.equals(ConfigManager.getBuildFingerprint()),
                "direct Build fingerprint getter did not resolve the profile derivation");

        Method hookBuildLong = BuildHooks.class.getDeclaredMethod("hookBuildGetLong", Class.class);
        hookBuildLong.setAccessible(true);
        hookBuildLong.invoke(null, Class.forName("android.os.Build"));
        XC_MethodHook buildLong = XposedHelpers.getHookForTest(
                Class.forName("android.os.Build"), "getLong");
        require(buildLong != null, "Build.getLong hook was not captured");
        XC_MethodHook.MethodHookParam param = new XC_MethodHook.MethodHookParam();
        param.args = new Object[]{"ro.system_dlkm.build.fingerprint", 7L};
        param.setResult(99L);
        invokeHook(buildLong, param, false);
        require(Long.valueOf(7L).equals(param.getResult()),
                "absent Build.getLong retained host result " + param.getResult());
    }

    private static void testPartitionFingerprintCallback() throws Exception {
        XposedHelpers.clearHooksForTest();
        Method hookPartitions = BuildHooks.class.getDeclaredMethod(
                "hookPartitionMethods", ClassLoader.class);
        hookPartitions.setAccessible(true);
        hookPartitions.invoke(null, StateAwareHooksJvmTest.class.getClassLoader());
        Class<?> partitionClass = Class.forName("android.os.Build$Partition");
        XC_MethodHook hook = XposedHelpers.getHookForTest(partitionClass, "getFingerprint");
        require(hook != null, "Build.Partition.getFingerprint hook was not captured");

        DeviceProfile absent = readProfile("SM-A155F");
        setConfig(absent.toSnapshot().toPersistedMap());
        assertPartition(hook, "system_dlkm", "host-system-dlkm", "unknown",
                "verified absent partition");

        DeviceProfile passthrough = readProfile("moto g54 5G");
        setConfig(passthrough.toSnapshot().toPersistedMap());
        assertPartition(hook, "system_dlkm", "host-system-dlkm", "host-system-dlkm",
                "no-evidence partition preserves original");

        DeviceProfile derived = readProfile("SM-A346E");
        setConfig(derived.toSnapshot().toPersistedMap());
        assertPartition(hook, "vendor", "host-vendor", derived.fingerprint(),
                "present derived partition");

        DeviceProfile exact = readProfile("SM-S918B");
        setConfig(exact.toSnapshot().toPersistedMap());
        assertPartition(hook, "vendor", "host-vendor",
                "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/"
                        + "S918BXXU8DYD9:user/release-keys",
                "exact GRF partition");

        Map<String, String> disabledAbsent = new HashMap<>(
                absent.toSnapshot().toPersistedMap());
        disabledAbsent.put("enabled.build_fingerprint", "0");
        setConfig(disabledAbsent);
        String disabledAbsentResult = partitionResult(
                hook, "system_dlkm", "host-disabled-absent");
        Map<String, String> disabledExact = new HashMap<>(
                exact.toSnapshot().toPersistedMap());
        disabledExact.put("enabled.build_fingerprint", "0");
        setConfig(disabledExact);
        String disabledExactResult = partitionResult(hook, "vendor", "host-disabled-exact");
        require("host-disabled-absent".equals(disabledAbsentResult)
                        && "host-disabled-exact".equals(disabledExactResult),
                "disabled fingerprint toggle mutated host results: absent=" + disabledAbsentResult
                        + ", exact=" + disabledExactResult);
    }

    private static void testBuildStaticFields() throws Exception {
        DeviceProfile sony = readProfile("XQ-FS54");
        Map<String, String> config = new HashMap<>(sony.toSnapshot().toPersistedMap());
        setConfig(config);
        TestBuildFields.SOC_MODEL = "host-soc";
        TestBuildFields.HOST = "host-build";
        TestBuildFields.USER = "host-user";
        spoofBuildFields();
        require("host-soc".equals(TestBuildFields.SOC_MODEL),
                "Sony passthrough SOC_MODEL became " + TestBuildFields.SOC_MODEL);
        require("BuildHost".equals(TestBuildFields.HOST),
                "exact Sony build host was not applied");
        require("BuildUser".equals(TestBuildFields.USER),
                "exact Sony build user was not applied");

        config.remove("ro.build.host");
        config.put(ProfileSnapshot.STATE_PREFIX + "ro.build.host", "passthrough");
        config.remove("ro.build.user");
        config.put(ProfileSnapshot.STATE_PREFIX + "ro.build.user", "passthrough");
        setConfig(config);
        TestBuildFields.SOC_MODEL = "host-soc";
        TestBuildFields.HOST = "host-build";
        TestBuildFields.USER = "host-user";
        spoofBuildFields();
        require("host-soc".equals(TestBuildFields.SOC_MODEL),
                "passthrough SOC_MODEL was replaced by a historical default");
        require("host-build".equals(TestBuildFields.HOST),
                "passthrough HOST became " + TestBuildFields.HOST);
        require("host-user".equals(TestBuildFields.USER),
                "passthrough USER became " + TestBuildFields.USER);

        config.put(ProfileSnapshot.STATE_PREFIX + "ro.soc.model", "absent");
        setConfig(config);
        TestBuildFields.SOC_MODEL = "host-soc";
        spoofBuildFields();
        require("unknown".equals(TestBuildFields.SOC_MODEL),
                "absent SOC_MODEL must use Build's unknown contract, not a Pixel default; got "
                        + TestBuildFields.SOC_MODEL);
    }

    private static Map<String, String> baseConfig() {
        Map<String, String> config = new HashMap<>();
        exact(config, "ro.product.brand", "samsung");
        exact(config, "ro.product.manufacturer", "samsung");
        exact(config, "ro.product.model", "SM-S918B");
        exact(config, "ro.product.name", "dm3qxxx");
        exact(config, "ro.product.device", "dm3q");
        exact(config, "ro.product.board", "kalama");
        exact(config, "ro.hardware", "qcom");
        exact(config, "ro.build.version.release", "15");
        exact(config, "ro.build.version.sdk", "35");
        exact(config, "ro.build.id", "AP3A.240905.015.A2");
        exact(config, "ro.build.version.incremental", "S918BXXU8DYD9");
        exact(config, "ro.build.type", "user");
        exact(config, "ro.build.tags", "release-keys");
        return config;
    }

    private static void assertAfter(XC_MethodHook hook, Object[] args,
                                    Object original, Object expected, String label) throws Exception {
        XC_MethodHook.MethodHookParam param = new XC_MethodHook.MethodHookParam();
        param.args = args;
        param.setResult(original);
        invokeHook(hook, param, true);
        require(expected == null ? param.getResult() == null : expected.equals(param.getResult()),
                label + ": expected <" + expected + "> but was <" + param.getResult() + ">");
    }

    private static void assertPartition(XC_MethodHook hook, String partition,
                                        String original, String expected, String label) throws Exception {
        String actual = partitionResult(hook, partition, original);
        require(expected.equals(actual),
                label + ": expected <" + expected + "> but was <" + actual + ">");
    }

    private static String partitionResult(XC_MethodHook hook, String partition,
                                          String original) throws Exception {
        XC_MethodHook.MethodHookParam param = new XC_MethodHook.MethodHookParam();
        param.args = new Object[0];
        param.thisObject = new FakePartition(partition);
        param.setResult(original);
        invokeHook(hook, param, true);
        return (String) param.getResult();
    }

    private static void spoofBuildFields() throws Exception {
        Method method = BuildHooks.class.getDeclaredMethod("spoofBuildFields", Class.class);
        method.setAccessible(true);
        method.invoke(null, TestBuildFields.class);
    }

    private static void invokeHook(XC_MethodHook hook,
                                   XC_MethodHook.MethodHookParam param,
                                   boolean after) throws Exception {
        Method method = hook.getClass().getDeclaredMethod(
                after ? "afterHookedMethod" : "beforeHookedMethod",
                XC_MethodHook.MethodHookParam.class);
        method.setAccessible(true);
        try {
            method.invoke(hook, param);
        } catch (java.lang.reflect.InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw error;
        }
    }

    private static DeviceProfile readProfile(String model) throws Exception {
        String json = new String(Files.readAllBytes(Paths.get(
                "app", "src", "main", "assets", "device_presets.json")), "UTF-8");
        List<DeviceProfile> profiles = DevicePresets.parse(json);
        for (DeviceProfile profile : profiles) {
            if (model.equals(profile.model)) return profile;
        }
        throw new AssertionError("missing preset " + model);
    }

    private static void setConfig(Map<String, String> config) throws Exception {
        Field all = ConfigManager.class.getDeclaredField("allProperties");
        all.setAccessible(true);
        all.set(null, config);
        Field snapshot = ConfigManager.class.getDeclaredField("profileSnapshot");
        snapshot.setAccessible(true);
        snapshot.set(null, null);
        Method reset = ConfigManager.class.getDeclaredMethod("resetCaches");
        reset.setAccessible(true);
        reset.invoke(null);
    }

    private static void exact(Map<String, String> config, String key, String value) {
        config.put(key, value);
        config.put(ProfileSnapshot.STATE_PREFIX + key, "exact");
    }

    private static void derived(Map<String, String> config, String key, String algorithm) {
        config.put(ProfileSnapshot.STATE_PREFIX + key, "derived:" + algorithm);
    }

    private static void pass(Map<String, String> config, String key) {
        config.put(ProfileSnapshot.STATE_PREFIX + key, "passthrough");
    }

    private static void absent(Map<String, String> config, String key) {
        config.put(ProfileSnapshot.STATE_PREFIX + key, "absent");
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

    public static final class FakePartition {
        private final String name;
        FakePartition(String name) { this.name = name; }
        public String getName() { return name; }
    }

    public static final class TestBuildFields {
        public static String SOC_MODEL;
        public static String HOST;
        public static String USER;
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
