package com.jlxc.mikucarlauncher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.widget.Toast
import kotlin.math.roundToInt

/**
 * 1号地图卡片“伪嵌入”控制器。
 *
 * 注意：
 * - 本类不把高德地图 Activity 嵌入到 Launcher View 中。
 * - Launcher 只负责测量 mapCardContainer 的屏幕绝对坐标。
 * - 真正的 WindowManager 悬浮窗由 com.autonavi.amapautoys 自己创建。
 * - Launcher 通过广播通知悬浮版高德地图显示/关闭地图窗口。
 */
class AmapFloatingCardController(
    private val activity: Activity,
    private val mapCardContainer: View,
    private val insetDp: Float = 6f
) {
    companion object {
        const val AMAP_FLOATING_PACKAGE = "com.autonavi.amapautoys"
        const val ACTION_SHOW_MAP = "com.autonavi.plus.showmap"
        const val ACTION_CLOSE_MAP = "com.autonavi.plus.closemap"

        @JvmStatic
        fun isAmapFloatingInstalled(context: Context): Boolean {
            return try {
                context.packageManager.getPackageInfo(AMAP_FLOATING_PACKAGE, 0)
                true
            } catch (_: PackageManager.NameNotFoundException) {
                false
            } catch (_: Throwable) {
                false
            }
        }

        @JvmStatic
        fun openAmapOverlayPermissionPage(context: Context) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$AMAP_FLOATING_PACKAGE")
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } catch (_: Throwable) {
                try {
                    val fallback = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                } catch (_: Throwable) {
                    Toast.makeText(context, "无法打开悬浮窗权限设置", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JvmStatic
        fun overlayWindowTypeForAmapSide(): Int {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                android.view.WindowManager.LayoutParams.TYPE_PHONE
            }
        }
    }

    private var lastRect: Rect? = null
    private var isShown = false

    fun onResume() {
        postUpdateMapWindow()
    }

    fun onWindowFocusChanged(hasFocus: Boolean) {
        if (hasFocus) {
            postUpdateMapWindow()
        } else {
            closeMap()
        }
    }

    fun onLayoutReady() {
        postUpdateMapWindow()
    }

    fun onPause() {
        closeMap()
    }

    fun closeMap() {
        isShown = false
        lastRect = null
        val intent = Intent(ACTION_CLOSE_MAP)
        intent.setPackage(AMAP_FLOATING_PACKAGE)
        activity.sendBroadcast(intent)
    }

    fun postUpdateMapWindow() {
        mapCardContainer.post {
            updateMapWindow()
        }
    }

    fun updateMapWindow() {
        if (!isAmapFloatingInstalled(activity)) {
            closeMap()
            return
        }

        if (mapCardContainer.width <= 0 || mapCardContainer.height <= 0) {
            return
        }

        val rect = measureCardRectWithInset()
        if (rect.width() <= 0 || rect.height() <= 0) {
            return
        }

        // 避免每一帧重复广播；位置/大小改变或首次显示时才广播。
        if (isShown && rect == lastRect) {
            return
        }

        val intent = Intent(ACTION_SHOW_MAP)
        intent.setPackage(AMAP_FLOATING_PACKAGE)
        intent.putExtra("x", rect.left)
        intent.putExtra("y", rect.top)
        intent.putExtra("w", rect.width())
        intent.putExtra("h", rect.height())
        activity.sendBroadcast(intent)

        isShown = true
        lastRect = Rect(rect)
    }

    private fun measureCardRectWithInset(): Rect {
        val location = IntArray(2)
        mapCardContainer.getLocationOnScreen(location)

        val inset = dp(insetDp).roundToInt()
        val x = location[0] + inset
        val y = location[1] + inset
        val w = mapCardContainer.measuredWidth - inset * 2
        val h = mapCardContainer.measuredHeight - inset * 2

        return Rect(x, y, x + w, y + h)
    }

    private fun dp(value: Float): Float {
        return value * activity.resources.displayMetrics.density
    }
}
