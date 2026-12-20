#!/usr/bin/env python3
"""Compile and run ConfigManager JVM regression tests without Android dependencies."""

from pathlib import Path
import json
import os
import subprocess
import sys
import tempfile
import urllib.request
import zipfile


ROOT = Path(__file__).resolve().parents[1]
TEST_SOURCE = ROOT / "tools" / "tests" / "ConfigManagerJvmTest.java"
SNAPSHOT_TEST_SOURCE = ROOT / "tools" / "tests" / "ProfileSnapshotJvmTest.java"
DEVICE_PRESETS_TEST_SOURCE = ROOT / "tools" / "tests" / "DevicePresetsJvmTest.java"
CATALOG_METADATA_TEST_SOURCE = ROOT / "tools" / "tests" / "CatalogMetadataJvmTest.java"
TRANSITION_TEST_SOURCE = ROOT / "tools" / "tests" / "ProfileTransitionJvmTest.java"
RUNTIME_TEST_SOURCE = ROOT / "tools" / "tests" / "RuntimeHooksJvmTest.java"
NATIVE_STATE_TEST_SOURCE = ROOT / "tools" / "tests" / "NativeStateJvmTest.java"
STATE_AWARE_HOOKS_TEST_SOURCE = ROOT / "tools" / "tests" / "StateAwareHooksJvmTest.java"
ORG_JSON_VERSION = "20250517"
ORG_JSON_URL = (
    "https://repo1.maven.org/maven2/org/json/json/"
    + ORG_JSON_VERSION + "/json-" + ORG_JSON_VERSION + ".jar"
)
PRODUCTION_SOURCES = [
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "ConfigManager.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "RandomGenerator.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "LegacyProfileSupport.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "LegacyPixelBaseline.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "DefaultS23Profile.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "IdentifierRegistry.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "AndroidVersionTable.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "DeviceProfile.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "DevicePresets.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "PropertyState.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "ProfileSnapshot.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "ProfileDerivations.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "ProfileSnapshotValidator.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "SystemPropertiesHooks.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "BuildHooks.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "HardwareHooks.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "DisplayHooks.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "BatteryHooks.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "StorageHooks.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "hooks" / "WebViewHooks.java",
]

STUBS = {
    "android/util/Log.java": """
        package android.util;
        public final class Log {
            public static int i(String tag, String message) { return 0; }
            public static int w(String tag, String message) { return 0; }
        }
    """,
    "android/app/ActivityManager.java": """
        package android.app;
        public class ActivityManager {
            public static class MemoryInfo {
                public long totalMem;
                public long availMem;
                public MemoryInfo() {}
            }
        }
    """,
    "android/graphics/Point.java": """
        package android.graphics;
        public class Point {
            public int x;
            public int y;
            public Point() {}
        }
    """,
    "android/graphics/Rect.java": """
        package android.graphics;
        public class Rect {
            public int left;
            public int top;
            public int right;
            public int bottom;
            public Rect(int left, int top, int right, int bottom) {
                this.left = left;
                this.top = top;
                this.right = right;
                this.bottom = bottom;
            }
        }
    """,
    "android/util/DisplayMetrics.java": """
        package android.util;
        public class DisplayMetrics {
            public int widthPixels;
            public int heightPixels;
            public int densityDpi;
            public float density;
            public float scaledDensity;
            public float xdpi;
            public float ydpi;
        }
    """,
    "android/os/BatteryManager.java": """
        package android.os;
        public class BatteryManager {
            public static final int BATTERY_PROPERTY_CHARGE_COUNTER = 2;
            public static final int BATTERY_PROPERTY_ENERGY_COUNTER = 6;
        }
    """,
    "android/os/SystemProperties.java": """
        package android.os;
        public final class SystemProperties {
            public static String get(String key) { return ""; }
            public static String get(String key, String def) { return def; }
            public static int getInt(String key, int def) { return def; }
            public static long getLong(String key, long def) { return def; }
            public static boolean getBoolean(String key, boolean def) { return def; }
        }
    """,
    "com/devicespooflab/hooks/hooks/LocaleHooks.java": """
        package com.devicespooflab.hooks.hooks;
        public final class LocaleHooks {
            public static String getSpoofedTimeZoneId() { return null; }
        }
    """,
    "de/robv/android/xposed/XC_MethodHook.java": """
        package de.robv.android.xposed;
        public class XC_MethodHook {
            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {}
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {}
            public static class MethodHookParam {
                public Object[] args;
                public Object thisObject;
                private Object result;
                private Throwable throwable;
                public void setResult(Object value) { result = value; }
                public Object getResult() { return result; }
                public boolean hasThrowable() { return throwable != null; }
            }
        }
    """,
    "de/robv/android/xposed/callbacks/XC_LoadPackage.java": """
        package de.robv.android.xposed.callbacks;
        public final class XC_LoadPackage {
            public static class LoadPackageParam {
                public ClassLoader classLoader;
            }
        }
    """,
    "de/robv/android/xposed/XposedHelpers.java": """
        package de.robv.android.xposed;
        import java.lang.reflect.Field;
        import java.lang.reflect.Method;
        import java.util.HashMap;
        import java.util.Map;
        public final class XposedHelpers {
            private static final Map<String, XC_MethodHook> HOOKS = new HashMap<>();
            private static String hookKey(Class<?> clazz, String name, Class<?>[] types) {
                StringBuilder key = new StringBuilder(clazz.getName()).append('.').append(name);
                for (Class<?> type : types) key.append('|').append(type.getName());
                return key.toString();
            }
            public static void findAndHookMethod(Class<?> clazz, String name, Object... args) {
                Class<?>[] types = new Class<?>[Math.max(0, args.length - 1)];
                for (int i = 0; i < types.length; i++) types[i] = (Class<?>) args[i];
                XC_MethodHook hook = args[args.length - 1] instanceof XC_MethodHook
                        ? (XC_MethodHook) args[args.length - 1] : null;
                HOOKS.put(clazz.getName() + "." + name, hook);
                HOOKS.put(hookKey(clazz, name, types), hook);
            }
            public static void findAndHookConstructor(Class<?> clazz, Object... args) {}
            public static Class<?> findClassIfExists(String name, ClassLoader loader) {
                if ("android.view.WindowMetrics".equals(name)
                        || "android.os.SystemProperties".equals(name)
                        || name.startsWith("android.os.Build")) {
                    try { return Class.forName(name); } catch (ClassNotFoundException error) { return null; }
                }
                return null;
            }
            public static Class<?> findClass(String name, ClassLoader loader) { return null; }
            public static Object callStaticMethod(Class<?> clazz, String name, Object... args) {
                return null;
            }
            public static Object callMethod(Object object, String name, Object... args) {
                try {
                    Method method = object.getClass().getMethod(name);
                    method.setAccessible(true);
                    return method.invoke(object);
                } catch (ReflectiveOperationException error) {
                    throw new RuntimeException(error);
                }
            }
            public static Field findField(Class<?> clazz, String name) {
                try { return clazz.getField(name); }
                catch (NoSuchFieldException error) { throw new NoSuchFieldError(name); }
            }
            public static Object getStaticObjectField(Class<?> clazz, String name) { return null; }
            public static void setAdditionalInstanceField(Object object, String key, Object value) {}
            public static Object getAdditionalInstanceField(Object object, String key) { return null; }
            public static XC_MethodHook getHookForTest(Class<?> clazz, String name) {
                return HOOKS.get(clazz.getName() + "." + name);
            }
            public static XC_MethodHook getHookForTest(Class<?> clazz, String name,
                                                        Class<?>... parameterTypes) {
                return HOOKS.get(hookKey(clazz, name, parameterTypes));
            }
            public static void clearHooksForTest() { HOOKS.clear(); }
        }
    """,
    "android/content/SharedPreferences.java": """
        package android.content;
        import java.util.Map;
        public interface SharedPreferences {
            Map<String, ?> getAll();
            String getString(String key, String defaultValue);
            Editor edit();
            interface Editor {
                Editor clear();
                Editor putString(String key, String value);
                boolean commit();
            }
        }
    """,
    "android/os/Process.java": """
        package android.os;
        public final class Process {
            public static boolean is64Bit() { return true; }
        }
    """,
    "de/robv/android/xposed/XposedBridge.java": """
        package de.robv.android.xposed;
        public final class XposedBridge {
            public static void log(String message) {}
            public static void hookMethod(java.lang.reflect.Method method, XC_MethodHook hook) {}
            public static void hookAllConstructors(Class<?> clazz, XC_MethodHook hook) {}
            public static void hookAllMethods(Class<?> clazz, String name, XC_MethodHook hook) {}
        }
    """,
    "com/devicespooflab/hooks/utils/XposedServiceBridge.java": """
        package com.devicespooflab.hooks.utils;
        import android.content.SharedPreferences;
        public final class XposedServiceBridge {
            private static SharedPreferences testRemotePreferences;
            public static SharedPreferences getRemotePreferences(String group) {
                return testRemotePreferences;
            }
            public static SharedPreferences getRemotePreferencesFresh(String group) {
                return testRemotePreferences;
            }
            public static void setRemotePreferencesForTest(SharedPreferences preferences) {
                testRemotePreferences = preferences;
            }
        }
    """,
}


def write_preset_expansion_test(temporary):
    with (ROOT / "app" / "src" / "main" / "assets" / "device_presets.json").open(
        encoding="utf-8"
    ) as source:
        catalog = json.load(source)
    preset = next(profile for profile in catalog if profile["model"] == "SM-S918B")

    string_fields = (
        "brand", "manufacturer", "model", "marketName", "name", "device",
        "board", "hardware", "platform", "socManufacturer", "socModel",
        "buildId", "incremental", "securityPatch", "release", "fingerprint",
        "characteristics", "bootloaderPrefix", "gpuVendor", "gpuRenderer",
        "egl", "vulkan",
    )
    int_fields = ("sdk", "screenW", "screenH", "density", "cpuCores")
    lines = [
        "package com.devicespooflab.hooks;",
        "import com.devicespooflab.hooks.ui.DeviceProfile;",
        "import com.devicespooflab.hooks.utils.ConfigManager;",
        "import java.lang.reflect.Method;",
        "import java.util.Map;",
        "public final class PresetExpansionJvmTest {",
        "  @SuppressWarnings(\"unchecked\")",
        "  public static void main(String[] args) throws Exception {",
        "    DeviceProfile profile = new DeviceProfile();",
    ]
    for field in string_fields:
        lines.append(
            f"    profile.{field} = {json.dumps(preset.get(field, ''))};"
        )
    for field in int_fields:
        lines.append(f"    profile.{field} = {preset.get(field, 0)};")
    lines.append(f"    profile.memoryKb = {preset.get('memoryKb', 0)}L;")
    for key, value in preset.get("props", {}).items():
        lines.append(
            f"    profile.props.put({json.dumps(key)}, {json.dumps(value)});"
        )
    lines.extend([
        "    Map<String, String> expanded = profile.toSnapshot().resolvedValues();",
        "    Method method = ConfigManager.class.getDeclaredMethod(\"getEmbeddedDefaults\");",
        "    method.setAccessible(true);",
        "    Map<String, String> defaults = (Map<String, String>) method.invoke(null);",
        "    StringBuilder mismatches = new StringBuilder();",
        "    for (Map.Entry<String, String> entry : expanded.entrySet()) {",
        "      String key = entry.getKey();",
        "      if (!defaults.containsKey(key) || !entry.getValue().equals(defaults.get(key))) {",
        "        mismatches.append(key).append(\": preset <\").append(entry.getValue())",
        "            .append(\"> default <\").append(defaults.get(key)).append(\">; \");",
        "      }",
        "    }",
        "    String[] requiredKeys = {",
        "      \"ro.build.fingerprint\", \"ro.build.id\", \"ro.build.version.sdk\",",
        "      \"ro.build.version.release\", \"ro.product.brand\", \"ro.product.model\",",
        "      \"ro.product.name\", \"ro.product.device\", \"ro.product.product.device\",",
        "      \"ro.product.system.device\", \"ro.product.system_ext.device\",",
        "      \"ro.vendor.build.fingerprint\", \"ro.system.build.fingerprint\"};",
        "    for (String key : requiredKeys) {",
        "      if (!expanded.containsKey(key)) mismatches.append(\"missing required key \").append(key).append(\"; \");",
        "    }",
        "    if (mismatches.length() > 0) {",
        "      System.out.println(\"FAIL: built-in default matches expanded S23 preset -> \" + mismatches);",
        "      System.exit(1);",
        "    }",
        "    System.out.println(\"PASS: built-in default matches expanded S23 preset (\"",
        "        + expanded.size() + \" properties)\");",
        "  }",
        "}",
        "",
    ])
    source = temporary / "PresetExpansionJvmTest.java"
    source.write_text("\n".join(lines), encoding="utf-8")
    return source


def download_org_json(temporary):
    request = urllib.request.Request(
        ORG_JSON_URL, headers={"User-Agent": "DeviceSpoofLab-JVM-Tests"}
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        payload = response.read()
    if not payload.startswith(b"PK\x03\x04"):
        raise ValueError("org.json artifact is not a jar")
    jar_path = temporary / ("json-" + ORG_JSON_VERSION + ".jar")
    jar_path.write_bytes(payload)
    with zipfile.ZipFile(jar_path) as jar:
        if "org/json/JSONObject.class" not in jar.namelist():
            raise ValueError("org.json JSONObject is missing")
    return jar_path


def find_android_jar():
    sdk = Path(os.environ.get("ANDROID_HOME", str(Path.home() / "Android" / "Sdk")))
    for version in ("36", "35", "34"):
        candidate = sdk / "platforms" / ("android-" + version) / "android.jar"
        if candidate.is_file():
            return candidate
    raise FileNotFoundError("Android android.jar not found; set ANDROID_HOME")


def main():
    with tempfile.TemporaryDirectory(prefix="device-spoof-jvm-tests-") as directory:
        temporary = Path(directory)
        stub_sources = []
        for relative_path, content in STUBS.items():
            source = temporary / relative_path
            source.parent.mkdir(parents=True, exist_ok=True)
            source.write_text(content, encoding="utf-8")
            stub_sources.append(source)

        preset_test = write_preset_expansion_test(temporary)
        org_json = download_org_json(temporary)
        android_jar = find_android_jar()
        classes = temporary / "classes"
        classes.mkdir()
        compile_command = [
            "javac",
            "--release",
            "8",
            "-Xlint:-options",
            "-cp",
            str(org_json) + ":" + str(android_jar),
            "-d",
            str(classes),
            *(str(source) for source in PRODUCTION_SOURCES + stub_sources
              + [TEST_SOURCE, SNAPSHOT_TEST_SOURCE, DEVICE_PRESETS_TEST_SOURCE,
                 CATALOG_METADATA_TEST_SOURCE, TRANSITION_TEST_SOURCE,
                 RUNTIME_TEST_SOURCE, STATE_AWARE_HOOKS_TEST_SOURCE,
                 NATIVE_STATE_TEST_SOURCE, preset_test]),
        ]
        subprocess.run(compile_command, cwd=ROOT, check=True)
        runtime_classpath = str(classes) + ":" + str(org_json) + ":" + str(android_jar)
        if sys.argv[1:] == ["--write-default-config"]:
            result = subprocess.run(
                ["java", "-cp", runtime_classpath,
                 "com.devicespooflab.hooks.ConfigManagerJvmTest", "--write-default-config"],
                cwd=ROOT,
            )
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.RuntimeHooksJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.ProfileSnapshotJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.DevicePresetsJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.StateAwareHooksJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.ProfileTransitionJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.CatalogMetadataJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.ConfigManagerJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.NativeStateJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", runtime_classpath, "com.devicespooflab.hooks.PresetExpansionJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)


if __name__ == "__main__":
    main()
