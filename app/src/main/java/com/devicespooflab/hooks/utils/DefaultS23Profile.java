package com.devicespooflab.hooks.utils;

import com.devicespooflab.hooks.ui.DeviceProfile;

// Canonical SM-S918B preset, kept in sync with device_presets.json by tests.
final class DefaultS23Profile {
    static DeviceProfile create() {
        DeviceProfile profile = new DeviceProfile();
        profile.brand = "samsung";
        profile.manufacturer = "samsung";
        profile.model = "SM-S918B";
        profile.marketName = "Galaxy S23 Ultra";
        profile.name = "dm3qxxx";
        profile.device = "dm3q";
        profile.board = "kalama";
        profile.hardware = "qcom";
        profile.platform = "kalama";
        profile.socManufacturer = "QTI";
        profile.socModel = "SM8550";
        profile.buildId = "AP3A.240905.015.A2";
        profile.incremental = "S918BXXU8DYD9";
        profile.securityPatch = "2025-04-01";
        profile.release = "15";
        profile.fingerprint = "samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys";
        profile.characteristics = "phone";
        profile.bootloaderPrefix = "";
        profile.gpuVendor = "Qualcomm";
        profile.gpuRenderer = "Adreno (TM) 740";
        profile.egl = "adreno";
        profile.vulkan = "";
        profile.sdk = 35;
        profile.screenW = 1440;
        profile.screenH = 3088;
        profile.density = 450;
        profile.cpuCores = 8;
        profile.memoryKb = 0L;
        profile.props.put("ro.build.display.id", "AP3A.240905.015.A2.S918BXXU8DYD9");
        profile.props.put("ro.bootloader", "S918BXXU8DYD9");
        profile.props.put("ro.build.product", "qssi");
        profile.props.put("ro.product.product.device", "qssi");
        profile.props.put("ro.product.system.device", "qssi");
        profile.props.put("ro.product.system_ext.device", "qssi");
        profile.props.put("ro.system.build.fingerprint", "samsung/dm3qxxx/qssi:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.system_ext.build.fingerprint", "samsung/dm3qxxx/qssi:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.product.build.fingerprint", "samsung/dm3qxxx/qssi:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.vendor.build.fingerprint", "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.odm.build.fingerprint", "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.bootimage.build.fingerprint", "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.vendor_dlkm.build.fingerprint", "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.system_dlkm.build.fingerprint", "samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys");
        profile.props.put("ro.vendor.build.version.release", "13");
        profile.props.put("ro.vendor.build.version.release_or_codename", "13");
        profile.props.put("ro.odm.build.version.release", "13");
        profile.props.put("ro.odm.build.version.release_or_codename", "13");
        profile.props.put("ro.bootimage.build.version.release", "13");
        profile.props.put("ro.bootimage.build.version.release_or_codename", "13");
        profile.props.put("ro.vendor_dlkm.build.version.release", "13");
        profile.props.put("ro.vendor_dlkm.build.version.release_or_codename", "13");
        profile.props.put("ro.system_dlkm.build.version.release", "13");
        profile.props.put("ro.system_dlkm.build.version.release_or_codename", "13");
        profile.props.put("ro.build.date", "Tue Apr 15 11:19:29 KST 2025");
        profile.props.put("ro.build.date.utc", "1744683569");
        profile.props.put("ro.vendor.build.date.utc", "1744683815");
        profile.props.put("ro.build.host", "21DJFC15");
        profile.props.put("ro.build.user", "dpi");
        profile.props.put("ro.product.first_api_level", "33");
        profile.props.put("kernel.osrelease", "5.15.153-android13-8-30958972-abS918BXXU8DYD9");
        profile.props.put("ro.product.cpu.abilist", "arm64-v8a,armeabi-v7a,armeabi");
        profile.props.put("ro.product.cpu.abilist64", "arm64-v8a");
        profile.props.put("ro.product.cpu.abilist32", "armeabi-v7a,armeabi");
        return profile;
    }

    private DefaultS23Profile() {}
}
