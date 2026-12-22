#!/usr/bin/env python3
"""Validate the built-in Android 15 device preset catalog."""

import argparse
from datetime import date
import json
from pathlib import Path
import re
import sys


EXPECTED_MODELS = (
    "SM-S918B",
    "SM-S921B",
    "SM-A155F",
    "SM-A266B",
    "SM-A346E",
    "25010PN30G",
    "2312DRA50G",
    "23106RN0DA",
    "2311DRK48G",
    "23049PCD8G",
    "23113RKC6G",
    "PJX110",
    "PKC110",
    "PHM110",
    "moto g35 5G",
    "moto g54 5G",
    "motorola edge 60 fusion",
    "A063",
    "XQ-FS54",
    "BGX5",
    "SH-53D",
    "A401KC",
    "motorola razr 50",
    "RMX3820",
    "XQ-DQ72",
    "A401SH",
    "2203121C",
    "Pixel 8",
    "Pixel 8 Pro",
    "Pixel 8a",
    "Pixel 9",
    "Pixel 9 Pro",
    "Pixel 9 Pro XL",
    "Pixel 9 Pro Fold",
    "Pixel 9a",
)

REQUIRED_FIELDS = (
    "brand",
    "manufacturer",
    "model",
    "name",
    "device",
    "board",
    "hardware",
    "platform",
    "buildId",
    "incremental",
    "securityPatch",
    "fingerprint",
)

ALLOWED_FIELDS = frozenset(
    REQUIRED_FIELDS
    + (
        "marketName",
        "socManufacturer",
        "socModel",
        "release",
        "sdk",
        "characteristics",
        "bootloaderPrefix",
        "gpuVendor",
        "gpuRenderer",
        "egl",
        "vulkan",
        "screenW",
        "screenH",
        "density",
        "memoryKb",
        "cpuCores",
        "props",
        "states",
        "partitions",
    )
)

PARTITIONS = frozenset(
    (
        "product",
        "system",
        "system_ext",
        "vendor",
        "vendor_dlkm",
        "odm",
        "bootimage",
        "system_dlkm",
        "odm_dlkm",
    )
)
PARTITION_POLICIES = frozenset(("derived", "passthrough", "absent"))
EXACT_OR_RUNTIME_STATES = frozenset(("exact", "passthrough", "absent"))

NON_NEGATIVE_INTEGER_FIELDS = (
    "screenW",
    "screenH",
    "density",
    "memoryKb",
    "cpuCores",
)

ISO_DATE = re.compile(r"\d{4}-\d{2}-\d{2}")
DEFAULT_CATALOG = (
    Path(__file__).resolve().parents[1]
    / "app"
    / "src"
    / "main"
    / "assets"
    / "device_presets.json"
)


def validate_catalog(catalog):
    """Return actionable validation errors; an empty list means valid."""
    if not isinstance(catalog, list):
        return ["catalog must be a JSON array"]

    errors = []
    if len(catalog) != len(EXPECTED_MODELS):
        errors.append(
            f"catalog must contain exactly {len(EXPECTED_MODELS)} profiles; "
            f"got {len(catalog)}"
        )

    models = []
    devices = []
    fingerprints = []

    for index, profile in enumerate(catalog):
        prefix = f"profile[{index}]"
        if not isinstance(profile, dict):
            errors.append(f"{prefix}: profile must be a JSON object")
            continue

        model = profile.get("model")
        if isinstance(model, str) and model:
            models.append(model)
            prefix = f"{prefix} ({model})"

        unknown_keys = sorted(set(profile) - ALLOWED_FIELDS)
        if unknown_keys:
            errors.append(f"{prefix}: unknown keys: {', '.join(unknown_keys)}")

        for field in REQUIRED_FIELDS:
            value = profile.get(field)
            if not isinstance(value, str) or not value.strip():
                errors.append(f"{prefix}: {field} must be a non-empty string")

        if profile.get("release") != "15":
            errors.append(f"{prefix}: release must be '15'")

        sdk = profile.get("sdk")
        if isinstance(sdk, bool) or not isinstance(sdk, int) or sdk != 35:
            errors.append(f"{prefix}: sdk must be integer 35")

        for field in NON_NEGATIVE_INTEGER_FIELDS:
            if field not in profile:
                continue
            value = profile[field]
            if isinstance(value, bool) or not isinstance(value, int) or value < 0:
                errors.append(f"{prefix}: {field} must be an integer >= 0")

        screen_w = profile.get("screenW", 0)
        screen_h = profile.get("screenH", 0)
        if (
            isinstance(screen_w, int)
            and not isinstance(screen_w, bool)
            and isinstance(screen_h, int)
            and not isinstance(screen_h, bool)
            and ((screen_w > 0) != (screen_h > 0))
        ):
            errors.append(
                f"{prefix}: screenW and screenH must both be positive or both be zero"
            )

        patch = profile.get("securityPatch")
        if isinstance(patch, str):
            try:
                if ISO_DATE.fullmatch(patch) is None:
                    raise ValueError("not an ISO date")
                date.fromisoformat(patch)
            except ValueError:
                errors.append(f"{prefix}: securityPatch must be an ISO date")

        required_values = {
            field: profile.get(field)
            for field in (
                "brand",
                "name",
                "device",
                "buildId",
                "incremental",
                "fingerprint",
            )
        }
        if all(isinstance(value, str) for value in required_values.values()):
            expected_fingerprint = (
                f"{required_values['brand']}/{required_values['name']}/"
                f"{required_values['device']}:15/{required_values['buildId']}/"
                f"{required_values['incremental']}:user/release-keys"
            )
            if required_values["fingerprint"] != expected_fingerprint:
                errors.append(
                    f"{prefix}: fingerprint does not match identity and build; "
                    f"expected {expected_fingerprint}"
                )
            devices.append(required_values["device"])
            fingerprints.append(required_values["fingerprint"])

        props = profile.get("props", {})
        if not isinstance(props, dict):
            errors.append(f"{prefix}: props must be a JSON object")
        else:
            for key, value in props.items():
                if not isinstance(key, str) or not key:
                    errors.append(f"{prefix}: props keys must be non-empty strings")
                if not isinstance(value, str):
                    errors.append(f"{prefix}: props value must be a string for {key}")
            if props.get("ro.build.version.sdk_full", ""):
                errors.append(f"{prefix}: ro.build.version.sdk_full must be empty")
            if "ro.build.version.sdk" in props and props["ro.build.version.sdk"] != "35":
                errors.append(f"{prefix}: props ro.build.version.sdk contradicts sdk 35")
            if (
                "ro.build.version.release" in props
                and props["ro.build.version.release"] != "15"
            ):
                errors.append(
                    f"{prefix}: props ro.build.version.release contradicts release '15'"
                )

        _validate_metadata(profile, prefix, errors)

    expected_models = set(EXPECTED_MODELS)
    actual_models = set(models)
    missing = sorted(expected_models - actual_models)
    unexpected = sorted(actual_models - expected_models)
    if missing:
        errors.append(f"missing models: {', '.join(missing)}")
    if unexpected:
        errors.append(f"unexpected models: {', '.join(unexpected)}")

    _append_duplicates(errors, models, "model")
    _append_duplicates(errors, devices, "device")
    _append_duplicates(errors, fingerprints, "fingerprint")
    return errors


def _validate_metadata(profile, prefix, errors):
    states = profile.get("states", {})
    if not isinstance(states, dict):
        errors.append(f"{prefix}: states must be an object")
    else:
        for key, value in states.items():
            if not isinstance(key, str) or not key:
                errors.append(f"{prefix}: state keys must be non-empty strings")
                continue
            valid = isinstance(value, str) and (
                value in EXACT_OR_RUNTIME_STATES
                or (value.startswith("derived:") and bool(value[8:].strip()))
            )
            if not valid:
                errors.append(f"{prefix}: invalid state for {key}: {value!r}")

    partitions = profile.get("partitions", {})
    if not isinstance(partitions, dict):
        errors.append(f"{prefix}: partitions must be an object")
    else:
        for partition, policy in partitions.items():
            if partition not in PARTITIONS:
                errors.append(f"{prefix}: unknown partition {partition!r}")
            if not isinstance(policy, str) or policy not in PARTITION_POLICIES:
                errors.append(
                    f"{prefix}: invalid partition policy for {partition}: {policy!r}"
                )


def _append_duplicates(errors, values, label):
    seen = set()
    duplicates = set()
    for value in values:
        if value in seen:
            duplicates.add(value)
        seen.add(value)
    for value in sorted(duplicates):
        errors.append(f"duplicate {label} '{value}'")


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("catalog", nargs="?", type=Path, default=DEFAULT_CATALOG)
    args = parser.parse_args(argv)

    try:
        with args.catalog.open(encoding="utf-8") as source:
            catalog = json.load(source)
    except (OSError, json.JSONDecodeError) as error:
        print(f"{args.catalog}: {error}", file=sys.stderr)
        return 1

    errors = validate_catalog(catalog)
    if errors:
        for error in errors:
            print(f"{args.catalog}: {error}", file=sys.stderr)
        print(f"Invalid catalog: {len(errors)} error(s)", file=sys.stderr)
        return 1

    print(f"Valid catalog: {len(catalog)} Android 15 profiles")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
