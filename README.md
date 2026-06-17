# AmapFloatDesktopDemo

这是一个用于测试“车机桌面卡片内显示悬浮版高德地图”的最小 Demo。

## 原理

这个 Demo **不会把高德地图 Activity 真正嵌入到桌面 View 里**。

它做的是：

1. 桌面中间有一个地图卡片 `mapCard`。
2. Demo 使用 `getLocationOnScreen()` 获取卡片在屏幕上的绝对坐标。
3. Demo 发送广播：
   - `com.autonavi.plus.showmap`
   - extras: `x`, `y`, `w`, `h`
4. 悬浮版高德地图 `com.autonavi.amapautoys` 收到广播后，自己用系统悬浮窗显示在这个区域。
5. 视觉上看起来就像高德地图嵌入了车机桌面的某张卡片。

## 目标高德包名

```text
com.autonavi.amapautoys
```

## 广播 Action

显示地图：

```text
com.autonavi.plus.showmap
```

关闭地图：

```text
com.autonavi.plus.closemap
```

## ADB 手动测试

显示悬浮地图：

```bash
adb shell am broadcast -a com.autonavi.plus.showmap --ei x 590 --ei y 94 --ei w 1040 --ei h 560
```

指定包名显示悬浮地图：

```bash
adb shell am broadcast -a com.autonavi.plus.showmap -p com.autonavi.amapautoys --ei x 590 --ei y 94 --ei w 1040 --ei h 560
```

关闭悬浮地图：

```bash
adb shell am broadcast -a com.autonavi.plus.closemap
```

指定包名关闭悬浮地图：

```bash
adb shell am broadcast -a com.autonavi.plus.closemap -p com.autonavi.amapautoys
```

## 使用方法

1. 安装悬浮版高德地图：`com.autonavi.amapautoys`。
2. 给悬浮版高德打开悬浮窗权限。
3. 安装本 Demo。
4. 打开本 Demo。
5. 点击“启动高德并显示到地图卡片”。
6. 如果位置不准，点击“只重新对齐悬浮窗位置”。
7. 点击“关闭悬浮高德”可以关闭地图浮窗。

## GitHub Actions 编译

把整个项目上传到 GitHub 后，进入 Actions，运行 `Build Debug APK`。

编译产物在：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 关键代码

关键控制类：

```text
app/src/main/java/com/jlxc/amapfloatdemo/AmapFloatController.java
```

关键界面：

```text
app/src/main/java/com/jlxc/amapfloatdemo/MainActivity.java
```

## 注意

- 普通官方高德车机版不一定支持这些广播。
- 这个 Demo 是为已经支持悬浮窗广播的共存悬浮版高德准备的。
- 普通 Android App 不能直接把另一个 App 的 Activity 嵌入到自己的 View 里。
- 如果悬浮窗不显示，先确认高德悬浮窗权限是否开启。
