package com.queen.ai;

import android.content.Context;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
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
            } else if ("mute".equals(action)) {
                audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
            } else if ("vibrate".equals(action)) {
                audio.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
            } else if ("normal".equals(action)) {
                audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Volume error: " + e.getMessage());
        }
    }
}
