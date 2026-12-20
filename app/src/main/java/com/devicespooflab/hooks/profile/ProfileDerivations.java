package com.devicespooflab.hooks.profile;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

final class ProfileDerivations {
    static String evaluate(String algorithm, String key, ProfileSnapshot snapshot,
                           Set<String> visiting) {
        switch (algorithm) {
            case "main_fingerprint":
                return mainFingerprint(snapshot, visiting);
            case "partition_fingerprint":
                return snapshot.resolve("ro.build.fingerprint", visiting);
            case "build_id_prefix": {
                String buildId = snapshot.resolve("ro.build.id", visiting);
                if (buildId == null || buildId.isEmpty()) return null;
                return buildId.length() > 4 ? buildId.substring(0, 4) : buildId;
            }
            case "sdk_full": {
                String sdkValue = snapshot.resolve("ro.build.version.sdk", visiting);
                if (sdkValue == null || sdkValue.isEmpty()) return null;
                try {
                    int sdk = Integer.parseInt(sdkValue.trim());
                    return sdk >= 36 ? sdk + ".0" : null;
                } catch (NumberFormatException error) {
                    return null;
                }
            }
            case "abi32":
                return filterAbis(snapshot.resolve("ro.product.cpu.abilist", visiting), false);
            case "abi64":
                return filterAbis(snapshot.resolve("ro.product.cpu.abilist", visiting), true);
            case "build_date":
                return buildDate(key, snapshot, visiting);
            case "build_date_utc":
                if ("ro.build.date.utc".equals(key)) return null;
                return snapshot.resolve("ro.build.date.utc", visiting);
            case "vulkan_from_egl":
                return snapshot.resolve("ro.hardware.egl", visiting);
            case "build_description":
                return buildDescription(snapshot, visiting);
            case "build_flavor": {
                String name = snapshot.resolve("ro.product.name", visiting);
                return name == null || name.isEmpty() ? null : name + "-user";
            }
            case "partition_release":
                return snapshot.resolve("ro.build.version.release", visiting);
            default:
                throw new IllegalArgumentException(
                        "unknown derivation " + algorithm + " for " + key);
        }
    }

    private static String mainFingerprint(ProfileSnapshot snapshot, Set<String> visiting) {
        String brand = snapshot.resolve("ro.product.brand", visiting);
        String name = snapshot.resolve("ro.product.name", visiting);
        String device = snapshot.resolve("ro.product.device", visiting);
        String release = snapshot.resolve("ro.build.version.release", visiting);
        String build = snapshot.resolve("ro.build.id", visiting);
        String incremental = snapshot.resolve("ro.build.version.incremental", visiting);
        List<String> missing = new ArrayList<>();
        addIfMissing(missing, "ro.product.brand", brand);
        addIfMissing(missing, "ro.product.name", name);
        addIfMissing(missing, "ro.product.device", device);
        addIfMissing(missing, "ro.build.version.release", release);
        addIfMissing(missing, "ro.build.id", build);
        addIfMissing(missing, "ro.build.version.incremental", incremental);
        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "ro.build.fingerprint inputs are incomplete: " + missing);
        }
        return brand + "/" + name + "/" + device + ":" + release + "/" + build
                + "/" + incremental + ":user/release-keys";
    }

    private static void addIfMissing(List<String> missing, String key, String value) {
        if (isEmpty(value)) missing.add(key);
    }

    private static String buildDescription(ProfileSnapshot snapshot, Set<String> visiting) {
        String name = snapshot.resolve("ro.product.name", visiting);
        String release = snapshot.resolve("ro.build.version.release", visiting);
        String build = snapshot.resolve("ro.build.id", visiting);
        String incremental = snapshot.resolve("ro.build.version.incremental", visiting);
        if (isEmpty(name) || isEmpty(release) || isEmpty(build) || isEmpty(incremental)) {
            return null;
        }
        return name + "-user " + release + " " + build + " " + incremental
                + " release-keys";
    }

    private static String buildDate(String key, ProfileSnapshot snapshot,
                                    Set<String> visiting) {
        String utcKey = key.endsWith(".date") ? key + ".utc" : null;
        if (utcKey == null) return null;
        String value = snapshot.resolve(utcKey, visiting);
        if (isEmpty(value)) return null;
        final long seconds;
        try {
            seconds = Long.parseLong(value.trim());
        } catch (NumberFormatException error) {
            return null;
        }
        if (seconds <= 0) return null;
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
        calendar.setTimeInMillis(seconds * 1000L);
        return String.format(Locale.US, "%1$ta %1$tb %1$2te %1$tT UTC %1$tY", calendar);
    }

    private static String filterAbis(String abis, boolean want64) {
        if (abis == null) return null;
        StringBuilder out = new StringBuilder();
        for (String abi : abis.split(",")) {
            abi = abi.trim();
            if (abi.isEmpty() || abi.contains("64") != want64) continue;
            if (out.length() > 0) out.append(',');
            out.append(abi);
        }
        return out.toString();
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private ProfileDerivations() {}
}
