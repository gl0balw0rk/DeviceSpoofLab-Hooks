import contextlib
import copy
import importlib
import importlib.util
import io
import json
from pathlib import Path
import sys
import tempfile
import unittest


TOOLS_DIR = Path(__file__).resolve().parents[1]
if str(TOOLS_DIR) not in sys.path:
    sys.path.insert(0, str(TOOLS_DIR))

ADDITIONAL_MODELS = [
    "BGX5",
    "SH-53D",
    "A401KC",
    "motorola razr 50",
    "RMX3820",
    "XQ-DQ72",
    "A401SH",
    "2203121C",
]

PIXEL_MODELS = [
    "Pixel 8",
    "Pixel 8 Pro",
    "Pixel 8a",
    "Pixel 9",
    "Pixel 9 Pro",
    "Pixel 9 Pro XL",
    "Pixel 9 Pro Fold",
    "Pixel 9a",
]

EXPECTED_MODELS = [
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
] + PIXEL_MODELS


def load_validator():
    spec = importlib.util.find_spec("validate_device_presets")
    if spec is None:
        raise AssertionError("validate_device_presets module is missing")
    return importlib.import_module("validate_device_presets")


def make_profile(index, model):
    device = f"device_{index:02d}"
    product = f"product_{index:02d}"
    build_id = f"AP3A.TEST.{index:02d}"
    incremental = f"incremental-{index:02d}"
    return {
        "brand": "test",
        "manufacturer": "Test",
        "model": model,
        "marketName": f"Test {model}",
        "name": product,
        "device": device,
        "board": f"board_{index:02d}",
        "hardware": "test-hardware",
        "platform": "test-platform",
        "socManufacturer": "Test Semiconductor",
        "socModel": "Test SoC",
        "buildId": build_id,
        "incremental": incremental,
        "securityPatch": "2025-04-01",
        "release": "15",
        "sdk": 35,
        "fingerprint": (
            f"test/{product}/{device}:15/{build_id}/{incremental}:user/release-keys"
        ),
        "characteristics": "nosdcard",
        "bootloaderPrefix": "test-bootloader",
        "gpuVendor": "Test GPU",
        "gpuRenderer": "Test Renderer",
        "egl": "test-egl",
        "vulkan": "test-vulkan",
        "screenW": 1080,
        "screenH": 2400,
        "density": 420,
        "memoryKb": 8388608,
        "cpuCores": 8,
        "props": {
            "ro.bootloader": "unknown",
            "ro.product.cpu.abilist": "arm64-v8a,armeabi-v7a,armeabi",
        },
    }


def make_valid_catalog():
    return [make_profile(index, model) for index, model in enumerate(EXPECTED_MODELS)]


class ValidateDevicePresetsTest(unittest.TestCase):
    def assertHasError(self, catalog, fragment):
        errors = load_validator().validate_catalog(catalog)
        self.assertTrue(
            any(fragment in error for error in errors),
            f"Expected an error containing {fragment!r}, got {errors!r}",
        )

    def test_valid_catalog_returns_no_errors(self):
        self.assertEqual([], load_validator().validate_catalog(make_valid_catalog()))

    def test_repository_catalog_contains_additional_and_pixel_models(self):
        validator = load_validator()
        with validator.DEFAULT_CATALOG.open(encoding="utf-8") as source:
            catalog = json.load(source)
        self.assertEqual(35, len(catalog))
        models = {profile["model"] for profile in catalog}
        self.assertTrue(set(ADDITIONAL_MODELS).issubset(models))
        self.assertTrue(set(PIXEL_MODELS).issubset(models))
        self.assertEqual([], validator.validate_catalog(catalog))

    def test_missing_model_is_rejected(self):
        catalog = make_valid_catalog()
        catalog.pop(0)
        self.assertHasError(catalog, "missing models: SM-S918B")

    def test_additional_model_is_rejected(self):
        catalog = make_valid_catalog()
        catalog.append(make_profile(19, "Additional model"))
        self.assertHasError(catalog, "unexpected models: Additional model")

    def test_non_android_15_release_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["release"] = "16"
        self.assertHasError(catalog, "release must be '15'")

    def test_non_sdk_35_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["sdk"] = 36
        self.assertHasError(catalog, "sdk must be integer 35")

    def test_fingerprint_must_match_identity_and_build(self):
        catalog = make_valid_catalog()
        catalog[0]["fingerprint"] = catalog[0]["fingerprint"].replace(
            "AP3A.TEST.00", "AP3A.OTHER.00"
        )
        self.assertHasError(catalog, "fingerprint does not match")

    def test_duplicate_model_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[1]["model"] = catalog[0]["model"]
        self.assertHasError(catalog, "duplicate model 'SM-S918B'")

    def test_duplicate_device_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[1]["device"] = catalog[0]["device"]
        self.assertHasError(catalog, "duplicate device 'device_00'")

    def test_duplicate_fingerprint_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[1] = copy.deepcopy(catalog[0])
        self.assertHasError(catalog, "duplicate fingerprint")

    def test_invalid_security_patch_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["securityPatch"] = "2025-02-30"
        self.assertHasError(catalog, "securityPatch must be an ISO date")

    def test_props_values_must_be_strings(self):
        catalog = make_valid_catalog()
        catalog[0]["props"]["ro.product.first_api_level"] = 34
        self.assertHasError(catalog, "props value must be a string")

    def test_unknown_top_level_key_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["screnW"] = 1080
        self.assertHasError(catalog, "unknown keys: screnW")

    def test_incomplete_resolution_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["screenH"] = 0
        self.assertHasError(catalog, "screenW and screenH must both be positive or both be zero")

    def test_historical_partition_fingerprints_are_allowed(self):
        catalog = make_valid_catalog()
        catalog[0]["props"]["ro.vendor.build.fingerprint"] = (
            "test/product_00/device_00:14/UP1A.230905.011/old-incremental:user/release-keys"
        )
        self.assertEqual([], load_validator().validate_catalog(catalog))

    def test_state_and_partition_metadata_is_accepted(self):
        catalog = make_valid_catalog()
        catalog[0]["states"] = {
            "memory.total_kb": "passthrough",
            "memory.available_kb": "passthrough",
            "ro.build.description": "derived:build_description",
        }
        catalog[0]["partitions"] = {"system_dlkm": "absent"}
        self.assertEqual([], load_validator().validate_catalog(catalog))

    def test_invalid_state_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["states"] = {"memory.total_kb": "sometimes"}
        self.assertHasError(catalog, "invalid state for memory.total_kb")

    def test_non_object_metadata_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["states"] = []
        catalog[0]["partitions"] = "derived"
        self.assertHasError(catalog, "states must be an object")
        self.assertHasError(catalog, "partitions must be an object")

    def test_unknown_partition_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["partitions"] = {"vendor_dlkn": "derived"}
        self.assertHasError(catalog, "unknown partition 'vendor_dlkn'")

    def test_exact_partition_policy_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["partitions"] = {"system_dlkm": "exact"}
        self.assertHasError(catalog, "invalid partition policy for system_dlkm")

    def test_non_string_partition_policy_is_rejected_without_throwing(self):
        catalog = make_valid_catalog()
        catalog[0]["partitions"] = {"system_dlkm": []}
        try:
            errors = load_validator().validate_catalog(catalog)
        except TypeError as error:
            self.fail(f"invalid partition policy escaped validation: {error}")
        self.assertTrue(any(
            "invalid partition policy for system_dlkm" in error for error in errors
        ))

    def test_effective_sdk_override_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["props"]["ro.build.version.sdk"] = "36"
        self.assertHasError(catalog, "props ro.build.version.sdk contradicts sdk 35")

    def test_effective_release_override_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["props"]["ro.build.version.release"] = "14"
        self.assertHasError(catalog, "props ro.build.version.release contradicts release '15'")

    def test_non_empty_sdk_full_is_rejected(self):
        catalog = make_valid_catalog()
        catalog[0]["props"]["ro.build.version.sdk_full"] = "35.0"
        self.assertHasError(catalog, "ro.build.version.sdk_full must be empty")

    def test_cli_returns_zero_for_valid_catalog(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "presets.json"
            path.write_text(json.dumps(make_valid_catalog()), encoding="utf-8")
            stdout = io.StringIO()
            with contextlib.redirect_stdout(stdout):
                result = load_validator().main([str(path)])
            self.assertEqual(0, result)
            self.assertIn("35 Android 15 profiles", stdout.getvalue())

    def test_cli_returns_nonzero_for_invalid_catalog(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "presets.json"
            path.write_text("[]", encoding="utf-8")
            stderr = io.StringIO()
            with contextlib.redirect_stderr(stderr):
                result = load_validator().main([str(path)])
            self.assertEqual(1, result)
            self.assertIn("missing models:", stderr.getvalue())


if __name__ == "__main__":
    unittest.main()
