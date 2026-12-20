package com.devicespooflab.hooks.profile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ProfileSnapshotValidator {
    public enum ValidationMode { BUILT_IN_PRESET, USER_PROFILE }

    private static final String[] MAIN_PROFILE_KEYS = {
            "ro.product.brand", "ro.product.manufacturer", "ro.product.model",
            "ro.product.name", "ro.product.device", "ro.product.board",
            "ro.hardware", "ro.board.platform", "ro.build.id",
            "ro.build.version.incremental", "ro.build.version.security_patch",
            "ro.build.fingerprint", "ro.build.version.release", "ro.build.version.sdk",
    };

    private static final String[] NON_NEGATIVE_NUMERIC_KEYS = {
            "screen.width", "screen.height", "screen.density", "ro.sf.lcd_density",
            "memory.total_kb", "memory.available_kb", "hardware.cpu.cores",
            "battery.capacity_uah", "battery.charge_counter_uah",
            "battery.energy_counter_nwh", "storage.total_bytes",
            "storage.available_bytes", "ro.build.date.utc", "ro.vendor.build.date.utc",
            "ro.odm.build.date.utc", "ro.system.build.date.utc",
            "ro.product.build.date.utc", "ro.system_ext.build.date.utc",
            "ro.bootimage.build.date.utc", "ro.vendor_dlkm.build.date.utc",
            "ro.odm_dlkm.build.date.utc", "ro.system_dlkm.build.date.utc",
            "ro.product.build.version.sdk", "ro.product.first_api_level",
            "ro.board.first_api_level", "ro.vendor.api_level", "ro.board.api_level",
            "ro.build.version.preview_sdk", "ro.product.cpu.pagesize.max",
    };

    public static List<String> validate(ProfileSnapshot snapshot) {
        return validate(snapshot, ValidationMode.BUILT_IN_PRESET);
    }

    public static List<String> validate(ProfileSnapshot snapshot, ValidationMode mode) {
        List<String> errors = new ArrayList<>();
        if (snapshot == null) {
            errors.add("snapshot is null");
            return errors;
        }

        Map<String, String> resolved;
        try {
            resolved = snapshot.resolvedValues();
        } catch (RuntimeException error) {
            errors.add("profile resolution failed: " + error.getMessage());
            resolved = Collections.emptyMap();
        }

        if (mode == ValidationMode.BUILT_IN_PRESET) {
            for (String key : MAIN_PROFILE_KEYS) {
                String value = resolved.get(key);
                if (value == null || value.trim().isEmpty()) {
                    errors.add("required key is empty or unresolved: " + key);
                }
            }
            if (!"15".equals(resolved.get("ro.build.version.release"))) {
                errors.add("ro.build.version.release must be 15 for a built-in preset");
            }
            String builtInSdk = resolved.get("ro.build.version.sdk");
            boolean sdk35 = false;
            if (builtInSdk != null) {
                try {
                    sdk35 = Integer.parseInt(builtInSdk.trim()) == 35;
                } catch (NumberFormatException ignored) {
                }
            }
            if (!sdk35) {
                errors.add("ro.build.version.sdk must be 35 for a built-in preset");
            }
            if (!snapshot.isMainFingerprintCanonical()) {
                errors.add("ro.build.fingerprint is not canonical for the identity/build");
            }
        }

        if (mode == ValidationMode.USER_PROFILE) {
            for (String key : MAIN_PROFILE_KEYS) {
                String value = resolved.get(key);
                if (value != null && value.trim().isEmpty()) {
                    errors.add(key + " must be non-empty when present in a user profile");
                }
            }
        }

        String sdk = resolved.get("ro.build.version.sdk");
        if (sdk != null) {
            try {
                Integer.parseInt(sdk.trim());
            } catch (NumberFormatException error) {
                errors.add("ro.build.version.sdk is not an integer");
            }
        }

        for (String key : NON_NEGATIVE_NUMERIC_KEYS) {
            String value = resolved.get(key);
            if (value == null) continue;
            try {
                if (Long.parseLong(value.trim()) < 0) {
                    errors.add(key + " must be >= 0");
                }
            } catch (NumberFormatException error) {
                errors.add(key + " must be an integer");
            }
        }

        boolean hasWidth = resolved.containsKey("screen.width");
        boolean hasHeight = resolved.containsKey("screen.height");
        if (hasWidth != hasHeight) {
            errors.add("screen.width and screen.height must both be present or both be unset");
        } else if (hasWidth && (!isPositive(resolved.get("screen.width"))
                || !isPositive(resolved.get("screen.height")))) {
            errors.add("screen.width and screen.height must be positive when present");
        }

        for (Map.Entry<String, PropertyState.Kind> partition
                : snapshot.partitionPolicies().entrySet()) {
            if (partition.getValue() != PropertyState.Kind.ABSENT) continue;
            for (Map.Entry<String, PropertyState> property : snapshot.states().entrySet()) {
                if (belongsToPartition(property.getKey(), partition.getKey())
                        && property.getValue().kind() != PropertyState.Kind.ABSENT) {
                    errors.add("absent partition " + partition.getKey()
                            + " has non-absent property " + property.getKey());
                }
            }
        }
        return errors;
    }

    private static boolean belongsToPartition(String key, String partition) {
        return key.startsWith("ro.product." + partition + ".")
                || key.startsWith("ro." + partition + ".build.");
    }

    private static boolean isPositive(String value) {
        if (value == null) return false;
        try {
            return Long.parseLong(value.trim()) > 0;
        } catch (NumberFormatException error) {
            return false;
        }
    }

    private ProfileSnapshotValidator() {}
}
