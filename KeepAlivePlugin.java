package com.ziprunner.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.webkit.WebView;
import androidx.core.content.ContextCompat;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "KeepAlive")
public class KeepAlivePlugin extends Plugin {
  private final Handler handler = new Handler(Looper.getMainLooper());
  private boolean running = false;

  // يُبقي الـ WebView يعمل (مؤقّتات ورسم) حين يخرج المستخدم من التطبيق
  private final Runnable tick = new Runnable() {
    @Override
    public void run() {
      if (!running) return;
      try {
        WebView wv = getBridge().getWebView();
        wv.onResume();
        wv.resumeTimers();
        wv.dispatchWindowVisibilityChanged(View.VISIBLE);
      } catch (Exception ignored) {
      }
      handler.postDelayed(this, 1000);
    }
  };

  @PluginMethod
  public void start(PluginCall call) {
    try {
      Intent i = new Intent(getContext(), KeepAliveService.class);
      i.putExtra("title", call.getString("title", "ZIP Runner"));
      i.putExtra("body", call.getString("body", ""));
      ContextCompat.startForegroundService(getContext(), i);
      running = true;
      handler.removeCallbacks(tick);
      handler.post(tick);
      call.resolve();
    } catch (Exception e) {
      call.reject("start failed: " + e.getMessage());
    }
  }

  @PluginMethod
  public void stop(PluginCall call) {
    running = false;
    handler.removeCallbacks(tick);
    try {
      getContext().stopService(new Intent(getContext(), KeepAliveService.class));
    } catch (Exception ignored) {
    }
    call.resolve();
  }

  @PluginMethod
  public void ignoreBattery(PluginCall call) {
    try {
      Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getContext().getPackageName()));
      i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      getContext().startActivity(i);
    } catch (Exception ignored) {
    }
    call.resolve();
  }

  @Override
  protected void handleOnDestroy() {
    running = false;
    handler.removeCallbacks(tick);
  }
}
