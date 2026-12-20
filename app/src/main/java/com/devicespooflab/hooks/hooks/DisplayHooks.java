package com.devicespooflab.hooks.hooks;

import android.graphics.Point;
import android.graphics.Rect;
import android.util.DisplayMetrics;
import android.view.Display;

import com.devicespooflab.hooks.utils.ConfigManager;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class DisplayHooks {

    private static final String TAG = "DeviceSpoofLab-Display";

    // Opt-in (hooks.spoof_display). Resources.getDisplayMetrics is deliberately
    // not hooked: it returns the app's shared metrics, and mutating their density
    // rescales every layout in the process. The refresh rate isn't touched
    // either: apps pace their frames by it.
    public static void hook(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            hookDisplayMethods();
            hookWindowMetrics(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": init failed: " + t);
        }
    }

    // Installed once the switch is on; turning it off again takes effect here.
    private static boolean enabled() {
        return ConfigManager.isDisplaySpoofEnabled();
    }

    private static void hookDisplayMethods() {
        try {
            XposedHelpers.findAndHookMethod(Display.class, "getRealMetrics",
                    DisplayMetrics.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            DisplayMetrics dm = (DisplayMetrics) param.args[0];
                            if (enabled()) applySpoofedMetrics(dm);
                        }
                    });
        } catch (Throwable t) { logFail("Display.getRealMetrics", t); }

        try {
            XposedHelpers.findAndHookMethod(Display.class, "getMetrics",
                    DisplayMetrics.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            DisplayMetrics dm = (DisplayMetrics) param.args[0];
                            if (enabled()) applySpoofedMetrics(dm);
                        }
                    });
        } catch (Throwable t) { logFail("Display.getMetrics", t); }

        try {
            XposedHelpers.findAndHookMethod(Display.class, "getRealSize",
                    Point.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Point p = (Point) param.args[0];
                            Integer width = ConfigManager.getScreenWidth();
                            Integer height = ConfigManager.getScreenHeight();
                            if (p != null && enabled() && hasSize(width, height)) {
                                p.x = width;
                                p.y = height;
                            }
                        }
                    });
        } catch (Throwable t) { logFail("Display.getRealSize", t); }

        try {
            XposedHelpers.findAndHookMethod(Display.class, "getSize",
                    Point.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Point p = (Point) param.args[0];
                            Integer width = ConfigManager.getScreenWidth();
                            Integer height = ConfigManager.getScreenHeight();
                            if (p != null && enabled() && hasSize(width, height)) {
                                p.x = width;
                                p.y = height;
                            }
                        }
                    });
        } catch (Throwable t) { logFail("Display.getSize", t); }

        try {
            XposedHelpers.findAndHookMethod(Display.class, "getWidth",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Integer width = ConfigManager.getScreenWidth();
                            if (enabled() && isPositive(width)) param.setResult(width);
                        }
                    });
        } catch (Throwable t) { /* deprecated method may be missing */ }

        try {
            XposedHelpers.findAndHookMethod(Display.class, "getHeight",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Integer height = ConfigManager.getScreenHeight();
                            if (enabled() && isPositive(height)) param.setResult(height);
                        }
                    });
        } catch (Throwable t) { /* deprecated method may be missing */ }
    }

    private static void hookWindowMetrics(XC_LoadPackage.LoadPackageParam lpparam) {
        // Android 11+: WindowMetrics.getBounds() returns a Rect with the display
        // bounds. Apps using this code path bypass the legacy Display getters.
        Class<?> wmClass = XposedHelpers.findClassIfExists(
                "android.view.WindowMetrics", lpparam.classLoader);
        if (wmClass == null) return;

        try {
            XposedHelpers.findAndHookMethod(wmClass, "getBounds",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Integer width = ConfigManager.getScreenWidth();
                            Integer height = ConfigManager.getScreenHeight();
                            if (!enabled() || !hasSize(width, height)) return;
                            param.setResult(new Rect(0, 0, width, height));
                        }
                    });
        } catch (Throwable t) { logFail("WindowMetrics.getBounds", t); }
    }

    private static void applySpoofedMetrics(DisplayMetrics dm) {
        if (dm == null) return;
        Integer width = ConfigManager.getScreenWidth();
        Integer height = ConfigManager.getScreenHeight();
        Integer densityDpi = ConfigManager.getScreenDensity();
        if (!isPositive(width) || !isPositive(height) || !isPositive(densityDpi)) return;

        float density = densityDpi / 160.0f;
        float fontScale = dm.density > 0.0f ? dm.scaledDensity / dm.density : 1.0f;
        if (fontScale <= 0.0f || Float.isNaN(fontScale) || Float.isInfinite(fontScale)) {
            fontScale = 1.0f;
        }

        dm.widthPixels = width;
        dm.heightPixels = height;
        dm.densityDpi = densityDpi;
        dm.density = density;
        dm.scaledDensity = density * fontScale;
        dm.xdpi = densityDpi;
        dm.ydpi = densityDpi;
    }

    private static boolean hasSize(Integer width, Integer height) {
        return isPositive(width) && isPositive(height);
    }

    private static boolean isPositive(Integer value) {
        return value != null && value > 0;
    }

    private static void logFail(String what, Throwable t) {
        XposedBridge.log(TAG + ": failed to hook " + what + ": " + t);
    }
}
