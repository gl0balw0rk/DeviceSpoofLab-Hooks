#!/usr/bin/env python3
"""Compile and run the real native property-state classifier on the host."""

from pathlib import Path
import subprocess
import tempfile


ROOT = Path(__file__).resolve().parents[1]


def main():
    with tempfile.TemporaryDirectory(prefix="device-spoof-native-tests-") as directory:
        temporary = Path(directory)
        android_log = temporary / "android" / "log.h"
        android_log.parent.mkdir(parents=True, exist_ok=True)
        android_log.write_text(
            "#pragma once\n"
            "#define ANDROID_LOG_INFO 4\n"
            "#define ANDROID_LOG_WARN 5\n"
            "#define ANDROID_LOG_ERROR 6\n"
            "static inline int __android_log_print(int, const char*, const char*, ...) { return 0; }\n",
            encoding="utf-8",
        )
        executable = temporary / "native-property-state-test"
        subprocess.run([
            "c++",
            "-std=c++17",
            "-Wall",
            "-Wextra",
            "-Werror",
            "-I" + str(ROOT / "app" / "src" / "main" / "cpp"),
            "-I" + str(temporary),
            str(ROOT / "app" / "src" / "main" / "cpp" / "property_state.cpp"),
            str(ROOT / "tools" / "tests" / "NativePropertyStateTest.cpp"),
            "-o",
            str(executable),
        ], cwd=ROOT, check=True)
        subprocess.run([str(executable)], cwd=ROOT, check=True)
        print("PASS: native exact-empty, exact value, absent and passthrough state")


if __name__ == "__main__":
    main()
