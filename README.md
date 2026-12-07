# AircraftWar2026

实验二 Android 迁移工程，Java，最低 Android 11 / API 30。

## 模块

- `app`：MainActivity、SurfaceView 游戏线程、触屏输入、BitmapFactory 图片缓存和 Canvas 绘制。
- `game-core`：与平台无关的游戏实体、移动、射击、碰撞、计分、道具与难度规则。

默认直接启动简单模式。死亡后在游戏画布内显示分数，结束应用进程后重新打开可开始新局；旋转屏幕会按 Activity 默认行为开始新局。
音乐、难度选择页面、排行榜及网络对战留待后续实验。

## 构建

用 Android Studio 打开当前根目录，同步 Gradle，选择 app 并运行。
使用 Studio 自带 JDK（17 以上，建议 21），SDK Platform 36，最低运行 API 30。
Gradle 9.1.0 与 Android Gradle Plugin 9.0.1；首次构建需要联网。
本机 SDK 路径位于 local.properties，该文件不提交。

```powershell
$env:JAVA_HOME = 'E:/AndroidStudio/jbr'
.\gradlew.bat :app:assembleDebug :app:lintDebug :game-core:check
```

APK：`app/build/outputs/apk/debug/app-debug.apk`。

## 设备验收

1. 选择 API 30 或以上模拟器或 USB 调试真机，启动后观察背景滚动以及英雄机、敌机和子弹。
2. 拖动手指，确认英雄机跟随，屏幕四边受限；黑边使用相同的缩放坐标映射。
3. 命中敌机，确认敌机消失、分数增加；敌机下落离开屏幕后清理。
4. 与敌机相撞或生命归零后显示 GAME OVER，结束后的逻辑不再推进。
5. 返回桌面再进入，确认游戏暂停并恢复，退出界面后 AircraftWar-render 线程停止。
6. 旋转屏幕和改变模拟器尺寸，确认画面保持比例，触屏位置对应，Logcat 无 FATAL EXCEPTION。
7. 记录运行设备、API、截图及 Logcat 结果后再作最终验收。

## 原始资源映射

图片来自用户提供的 AirCraftWar-master.zip 的 src/images，保持原始文件内容。
将 elitePlus、elitePro、prop_bulletPlus 分别改名为 elite_plus、elite_pro、prop_bullet_plus，满足 Android 命名规则。
图片只在 Surface 首次创建时加载缓存，不在每帧解码。
输入线程只提交待处理坐标，由游戏线程消费，避免并发修改游戏对象。

## 提交与实验记录

用户初始化 Git 后，按四步路线重新构建、验证并记录了四个阶段提交。
这是基于已完成工程的阶段重建，使用实际提交时间，不代表最初开发时的过程记录。
请在实际验证后提交到自己的 Gitee 仓库，并保留真实的提交与验收截图。
AI 使用记录见 AI_USAGE.md，其中个人理解、修改和设备验证必须由本人如实补充。
