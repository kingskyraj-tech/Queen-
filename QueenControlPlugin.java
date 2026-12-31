package com.queen.ai;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.provider.Settings;
import android.app.NotificationManager;
import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "QueenControl")
public class QueenControlPlugin extends Plugin {

    @PluginMethod
    public void setTorch(PluginCall call) {
        Boolean state = call.getBoolean("on", false);
        try {
            CameraManager cam = (CameraManager) getContext().getSystemService(Context.CAMERA_SERVICE);
            String cameraId = cam.getCameraIdList()[0];
            cam.setTorchMode(cameraId, state);
            JSObject ret = new JSObject();
            ret.put("status", state ? "on" : "off");
            call.resolve(ret);
        } catch (Exception e) {
            call.reject("Torch error: " + e.getMessage());
        }
    }

    @PluginMethod
    public void setVolume(PluginCall call) {
        String action = call.getString("action", "up");
        try {
            AudioManager audio = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            if ("up".equals(action)) {
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
            } else if ("down".equals(action)) {
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
          } else if ("mute".equals(action) || "vibrate".equals(action) || "normal".equals(action)) {
              NotificationManager nm = (NotificationManager) getContext().getSystemService(Context.NOTIFICATION_SERVICE);
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm != null && !nm.isNotificationPolicyAccessGranted()) {
                  Intent dndIntent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                  dndIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                  getContext().startActivity(dndIntent);
                  call.reject("DND_PERMISSION_REQUIRED");
                  return;
              }
              if ("mute".equals(action)) {
                  audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
              } else if ("vibrate".equals(action)) {
                  audio.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
              } else if ("normal".equals(action)) {
                  audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
              }
          }

            call.resolve();
        } catch (Exception e) {
            call.reject("Volume error: " + e.getMessage());
        }
    }

    @PluginMethod
    public void openSettings(PluginCall call) {
        String type = call.getString("type", "main");
        if (type == null) type = "main";
        type = type.trim().toLowerCase();

        Intent intent;
        try {
            if ("accessibility".equals(type)) {
                intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            } else if ("dnd".equals(type)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                } else {
                    intent = new Intent(Settings.ACTION_SETTINGS);
                }
            } else if ("battery".equals(type)) {
                intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
            } else {
                intent = new Intent(Settings.ACTION_SETTINGS);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(intent);
            call.resolve();
        } catch (Exception e) {
            try {
                Intent fallback = new Intent(Settings.ACTION_SETTINGS);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(fallback);
                call.resolve();
            } catch (Exception ex) {
                call.reject("Settings open error: " + ex.getMessage());
            }
        }
    }


    @PluginMethod
    public void clickText(PluginCall call) {
        String text = call.getString("text", "");
        if (QueenAccessibilityService.instance == null) {
            call.reject("Accessibility service is OFF");
            return;
        }
        boolean ok = QueenAccessibilityService.instance.clickText(text);
        JSObject ret = new JSObject();
        ret.put("clicked", ok);
        call.resolve(ret);
    }

    @PluginMethod
    public void globalAction(PluginCall call) {
        String action = call.getString("action", "home");
        if (QueenAccessibilityService.instance == null) {
            call.reject("Accessibility service is OFF");
            return;
        }
        if ("home".equals(action)) {
            QueenAccessibilityService.instance.doGlobal(AccessibilityService.GLOBAL_ACTION_HOME);
        } else if ("back".equals(action)) {
            QueenAccessibilityService.instance.doGlobal(AccessibilityService.GLOBAL_ACTION_BACK);
        } else if ("recents".equals(action)) {
            QueenAccessibilityService.instance.doGlobal(AccessibilityService.GLOBAL_ACTION_RECENTS);
        } else if ("notifications".equals(action)) {
            QueenAccessibilityService.instance.doGlobal(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS);
        }
        call.resolve();
    }
}
