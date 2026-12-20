#!/usr/bin/env python3
"""Compile and run ConfigManager JVM regression tests without Android dependencies."""

from pathlib import Path
import json
import subprocess
import tempfile


ROOT = Path(__file__).resolve().parents[1]
TEST_SOURCE = ROOT / "tools" / "tests" / "ConfigManagerJvmTest.java"
SNAPSHOT_TEST_SOURCE = ROOT / "tools" / "tests" / "ProfileSnapshotJvmTest.java"
PRODUCTION_SOURCES = [
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "ConfigManager.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "utils" / "RandomGenerator.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "IdentifierRegistry.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "AndroidVersionTable.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "ui" / "DeviceProfile.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "PropertyState.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "ProfileSnapshot.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "ProfileDerivations.java",
    ROOT / "app" / "src" / "main" / "java" / "com" / "devicespooflab" / "hooks"
    / "profile" / "ProfileSnapshotValidator.java",
]

STUBS = {
    "android/util/Log.java": """
        package android.util;
        public final class Log {
            public static int i(String tag, String message) { return 0; }
            public static int w(String tag, String message) { return 0; }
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
        public final class XposedBridge {}
    """,
    "com/devicespooflab/hooks/utils/XposedServiceBridge.java": """
        package com.devicespooflab.hooks.utils;
        import android.content.SharedPreferences;
        public final class XposedServiceBridge {
            public static SharedPreferences getRemotePreferences(String group) { return null; }
            public static SharedPreferences getRemotePreferencesFresh(String group) { return null; }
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
        classes = temporary / "classes"
        classes.mkdir()
        compile_command = [
            "javac",
            "--release",
            "8",
            "-Xlint:-options",
            "-d",
            str(classes),
            *(str(source) for source in PRODUCTION_SOURCES + stub_sources
              + [TEST_SOURCE, SNAPSHOT_TEST_SOURCE, preset_test]),
        ]
        subprocess.run(compile_command, cwd=ROOT, check=True)
        result = subprocess.run(
            ["java", "-cp", str(classes), "com.devicespooflab.hooks.ConfigManagerJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", str(classes), "com.devicespooflab.hooks.ProfileSnapshotJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)
        result = subprocess.run(
            ["java", "-cp", str(classes), "com.devicespooflab.hooks.PresetExpansionJvmTest"],
            cwd=ROOT,
        )
        if result.returncode != 0:
            raise SystemExit(result.returncode)


if __name__ == "__main__":
    main()
