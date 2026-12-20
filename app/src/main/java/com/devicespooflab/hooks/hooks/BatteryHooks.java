package com.devicespooflab.hooks.hooks;

import android.os.BatteryManager;

import com.devicespooflab.hooks.utils.ConfigManager;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

// Live charge level is passthrough; only configured design counters are overridden.
public class BatteryHooks {

    private static final String TAG = "DeviceSpoofLab-Battery";

    public static void hook(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XposedHelpers.findAndHookMethod(BatteryManager.class, "getIntProperty",
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            int id = (int) param.args[0];
                            Long value = overrideFor(id);
                            if (id == BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER
                                    && value != null) {
                                param.setResult((int) Math.min(Integer.MAX_VALUE, value));
                            }
                        }
                    });
        } catch (Throwable t) { logFail("getIntProperty", t); }

        try {
            XposedHelpers.findAndHookMethod(BatteryManager.class, "getLongProperty",
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            int id = (int) param.args[0];
                            Long value = overrideFor(id);
                            if (value != null) param.setResult(value);
                        }
                    });
        } catch (Throwable t) { logFail("getLongProperty", t); }
    }

    private static Long overrideFor(int id) {
        if (id == BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) {
            return ConfigManager.getBatteryChargeCounterUah();
        }
        if (id == BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER) {
            return ConfigManager.getBatteryEnergyCounterNwh();
        }
        return null;
    }

    private static void logFail(String what, Throwable t) {
        XposedBridge.log(TAG + ": failed to hook BatteryManager." + what + ": " + t);
    }
}
