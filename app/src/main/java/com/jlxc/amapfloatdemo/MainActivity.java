package com.jlxc.amapfloatdemo;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private AmapFloatController amapFloatController;
    private FrameLayout mapCard;
    private TextView statusText;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        amapFloatController = new AmapFloatController(this);
        buildUi();
        hideSystemBars();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        updateStatus();

        // 回到桌面后自动重新对齐一次悬浮窗。
        // 第一次测试如果不想自动显示，可以把下面这一段注释掉。
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (amapFloatController.isAmapFloatInstalled()) {
                    amapFloatController.showMapInView(mapCard, 8);
                }
            }
        }, 500L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 如果你希望离开桌面就关闭悬浮地图，取消下面注释。
        // amapFloatController.closeMap();
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(5, 8, 12));
        setContentView(root);

        // 顶部状态栏
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(28), 0, dp(28), 0);
        topBar.setBackgroundColor(Color.rgb(8, 12, 18));
        root.addView(topBar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(58), Gravity.TOP));

        TextView title = new TextView(this);
        title.setText("Amap Float Desktop Demo");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        topBar.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        statusText = new TextView(this);
        statusText.setTextColor(Color.rgb(170, 210, 255));
        statusText.setTextSize(15);
        statusText.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        topBar.addView(statusText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        // 左侧信息卡片
        LinearLayout leftPanel = new LinearLayout(this);
        leftPanel.setOrientation(LinearLayout.VERTICAL);
        leftPanel.setPadding(dp(22), dp(22), dp(22), dp(22));
        leftPanel.setBackground(makeRoundRect(Color.rgb(14, 20, 30), dp(24), Color.rgb(32, 45, 65), 1));
        FrameLayout.LayoutParams leftLp = new FrameLayout.LayoutParams(dp(520), dp(560));
        leftLp.leftMargin = dp(36);
        leftLp.topMargin = dp(94);
        root.addView(leftPanel, leftLp);

        TextView speed = bigText("88", 92, true);
        leftPanel.addView(speed, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView speedUnit = normalText("km/h  ·  桌面占位卡片", 18, Color.rgb(140, 155, 175));
        leftPanel.addView(speedUnit);

        View gap = new View(this);
        leftPanel.addView(gap, new LinearLayout.LayoutParams(1, dp(28)));

        leftPanel.addView(normalText("RPM     2200", 22, Color.WHITE));
        leftPanel.addView(normalText("Range   520 km", 22, Color.WHITE));
        leftPanel.addView(normalText("Fuel    68%", 22, Color.WHITE));

        // 地图卡片：悬浮版高德会覆盖在这个区域。
        mapCard = new FrameLayout(this);
        mapCard.setPadding(dp(22), dp(22), dp(22), dp(22));
        mapCard.setBackground(makeRoundRect(Color.rgb(10, 17, 26), dp(28), Color.rgb(55, 90, 130), 2));
        FrameLayout.LayoutParams mapLp = new FrameLayout.LayoutParams(dp(1040), dp(560));
        mapLp.leftMargin = dp(590);
        mapLp.topMargin = dp(94);
        root.addView(mapCard, mapLp);

        TextView mapHint = new TextView(this);
        mapHint.setText("这里是地图卡片区域\n悬浮版高德会被广播定位到这个卡片内");
        mapHint.setTextColor(Color.rgb(155, 185, 215));
        mapHint.setTextSize(26);
        mapHint.setGravity(Gravity.CENTER);
        mapCard.addView(mapHint, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // 右侧控制区
        LinearLayout rightPanel = new LinearLayout(this);
        rightPanel.setOrientation(LinearLayout.VERTICAL);
        rightPanel.setPadding(dp(22), dp(22), dp(22), dp(22));
        rightPanel.setBackground(makeRoundRect(Color.rgb(14, 20, 30), dp(24), Color.rgb(32, 45, 65), 1));
        FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(dp(860), dp(560));
        rightLp.leftMargin = dp(1662);
        rightLp.topMargin = dp(94);
        root.addView(rightPanel, rightLp);

        rightPanel.addView(normalText("测试控制", 30, Color.WHITE));
        rightPanel.addView(normalText("目标包名：com.autonavi.amapautoys", 17, Color.rgb(145, 165, 190)));

        View gap2 = new View(this);
        rightPanel.addView(gap2, new LinearLayout.LayoutParams(1, dp(18)));

        Button btnShow = button("启动高德并显示到地图卡片");
        rightPanel.addView(btnShow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62)));
        btnShow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!amapFloatController.isAmapFloatInstalled()) {
                    Toast.makeText(MainActivity.this, "未安装悬浮版高德：com.autonavi.amapautoys", Toast.LENGTH_LONG).show();
                    updateStatus();
                    return;
                }
                amapFloatController.launchAmapThenShow(mapCard, 8);
            }
        });

        Button btnAlign = button("只重新对齐悬浮窗位置");
        rightPanel.addView(btnAlign, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62)));
        btnAlign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                amapFloatController.showMapInView(mapCard, 8);
            }
        });

        Button btnClose = button("关闭悬浮高德");
        rightPanel.addView(btnClose, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62)));
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                amapFloatController.closeMap();
            }
        });

        Button btnPermission = button("打开悬浮窗权限设置");
        rightPanel.addView(btnPermission, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62)));
        btnPermission.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                amapFloatController.openOverlayPermissionSettings();
            }
        });

        View gap3 = new View(this);
        rightPanel.addView(gap3, new LinearLayout.LayoutParams(1, dp(18)));

        TextView tip = normalText(
                "说明：这个 Demo 不修改高德，也不自己绘制地图。它只测量中间地图卡片的屏幕坐标，然后发送 com.autonavi.plus.showmap 广播。真正的浮窗由悬浮版高德自己创建。",
                18,
                Color.rgb(170, 190, 210)
        );
        tip.setLineSpacing(dp(4), 1.0f);
        rightPanel.addView(tip, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void updateStatus() {
        boolean installed = amapFloatController.isAmapFloatInstalled();
        String text = installed ? "悬浮版高德已安装" : "未检测到悬浮版高德";
        statusText.setText(text);
    }

    private TextView bigText(String text, int sp, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(sp);
        tv.setGravity(Gravity.LEFT);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView normalText(String text, int sp, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        tv.setPadding(0, dp(5), 0, dp(5));
        return tv;
    }

    private Button button(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(18);
        btn.setTextColor(Color.WHITE);
        btn.setAllCaps(false);
        btn.setBackground(makeRoundRect(Color.rgb(28, 95, 165), dp(16), Color.rgb(80, 150, 230), 1));
        return btn;
    }

    private GradientDrawable makeRoundRect(int color, int radiusPx, int strokeColor, int strokeWidthDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        gd.setStroke(dp(strokeWidthDp), strokeColor);
        return gd;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void hideSystemBars() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = getWindow().getInsetsController();
                if (controller != null) {
                    controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                getWindow().getDecorView().setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                );
            }
        } catch (Throwable ignored) {
        }
    }
}
