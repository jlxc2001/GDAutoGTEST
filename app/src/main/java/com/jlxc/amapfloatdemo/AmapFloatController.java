package com.jlxc.amapfloatdemo;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Toast;

/**
 * 控制“悬浮版高德地图”的广播工具类。
 *
 * 注意：Demo 桌面本身不创建高德地图浮窗。
 * 真正的浮窗由包名 com.autonavi.amapautoys 的悬浮版高德创建。
 * 这里做的事情只有：
 * 1. 测量桌面里地图卡片的屏幕坐标；
 * 2. 通过广播把 x/y/w/h 发给悬浮版高德；
 * 3. 发送关闭广播。
 */
public class AmapFloatController {
    public static final String AMAP_FLOAT_PACKAGE = "com.autonavi.amapautoys";

    public static final String ACTION_SHOW_MAP = "com.autonavi.plus.showmap";
    public static final String ACTION_CLOSE_MAP = "com.autonavi.plus.closemap";

    public static final String EXTRA_X = "x";
    public static final String EXTRA_Y = "y";
    public static final String EXTRA_W = "w";
    public static final String EXTRA_H = "h";

    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public AmapFloatController(Context context) {
        this.context = context.getApplicationContext();
    }

    public boolean isAmapFloatInstalled() {
        return isPackageInstalled(AMAP_FLOAT_PACKAGE);
    }

    public boolean isPackageInstalled(String packageName) {
        try {
            PackageManager pm = context.getPackageManager();
            if (Build.VERSION.SDK_INT >= 33) {
                PackageInfo ignored = pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0));
            } else {
                PackageInfo ignored = pm.getPackageInfo(packageName, 0);
            }
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /**
     * 先启动悬浮版高德，再延迟发送显示广播。
     * 有些改版高德的广播接收器可能需要进程先运行，保守起见做一次启动。
     */
    public void launchAmapThenShow(final View mapCard, final int insetDp) {
        launchAmapFloatApp();
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                showMapInView(mapCard, insetDp);
            }
        }, 900L);
    }

    /**
     * 根据 View 的真实屏幕位置显示悬浮地图。
     */
    public void showMapInView(final View mapCard, final int insetDp) {
        if (mapCard == null) return;

        mapCard.post(new Runnable() {
            @Override
            public void run() {
                if (mapCard.getWidth() <= 0 || mapCard.getHeight() <= 0) {
                    Toast.makeText(context, "地图卡片还没有完成布局", Toast.LENGTH_SHORT).show();
                    return;
                }

                int[] location = new int[2];
                mapCard.getLocationOnScreen(location);

                int inset = dp(insetDp);
                int x = location[0] + inset;
                int y = location[1] + inset;
                int w = Math.max(1, mapCard.getWidth() - inset * 2);
                int h = Math.max(1, mapCard.getHeight() - inset * 2);

                sendShowBroadcast(x, y, w, h);
                Toast.makeText(context, "已发送悬浮地图区域：" + x + "," + y + " / " + w + "x" + h, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void sendShowBroadcast(int x, int y, int w, int h) {
        Intent intent = new Intent(ACTION_SHOW_MAP);
        intent.putExtra(EXTRA_X, x);
        intent.putExtra(EXTRA_Y, y);
        intent.putExtra(EXTRA_W, w);
        intent.putExtra(EXTRA_H, h);
        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);

        // 优先发给悬浮版高德，避免误广播给别的 App。
        Intent explicitIntent = new Intent(intent);
        explicitIntent.setPackage(AMAP_FLOAT_PACKAGE);
        context.sendBroadcast(explicitIntent);

        // 兼容部分动态注册广播的版本：再发送一次不指定包名的广播。
        context.sendBroadcast(intent);
    }

    public void closeMap() {
        Intent intent = new Intent(ACTION_CLOSE_MAP);
        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);

        Intent explicitIntent = new Intent(intent);
        explicitIntent.setPackage(AMAP_FLOAT_PACKAGE);
        context.sendBroadcast(explicitIntent);

        context.sendBroadcast(intent);
        Toast.makeText(context, "已发送关闭悬浮地图广播", Toast.LENGTH_SHORT).show();
    }

    public void launchAmapFloatApp() {
        try {
            PackageManager pm = context.getPackageManager();
            Intent launch = pm.getLaunchIntentForPackage(AMAP_FLOAT_PACKAGE);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launch);
            } else {
                Toast.makeText(context, "未找到悬浮版高德启动入口", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            Toast.makeText(context, "启动悬浮版高德失败：" + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 打开悬浮窗权限页。
     * 注意：普通 App 不能可靠读取另一个 App 是否已获得悬浮窗权限，只能引导用户去系统设置里打开。
     */
    public void openOverlayPermissionSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            intent.setData(Uri.parse("package:" + AMAP_FLOAT_PACKAGE));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Throwable ignored) {
                Toast.makeText(context, "无法打开悬浮窗权限设置", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public int dp(float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
