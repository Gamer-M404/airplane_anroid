# 四步迁移阶段重建

这是用户初始化 Git 后，基于已完成工程重新拆分和验证的记录，使用实际提交时间。

当前阶段：4/4。

1. 普通 XML 布局的 Android 空壳，验证构建、安装、启动。
2. drawable 原图与 BitmapFactory 缓存，普通布局预览背景和英雄机。
3. SurfaceView + Callback + Runnable，通过 Canvas 提交静态背景和英雄机。
4. 接回游戏更新、背景滚动、触屏输入、碰撞与计分。

各阶段独立构建安装并启动后再提交；Gitee 上传另行进行。

## 本轮验证结果

四个阶段均从隔离目录独立构建 APK，并在 API 30 模拟器安装、冷启动和检查 crash 日志。
所有阶段均无应用崩溃记录，截图在 docs/migration/step1.png 至 step4.png。
第四步另通过 Android Lint 和核心回归检查，拖动后的截图得分为 10。

按时间顺序查看提交：`git log --reverse --oneline`。
检出任一提交后，用 Android Studio 打开工程，选择 app 运行即可验证相应阶段。
第二步已引入可复用的核心 Java 模块，但游戏更新和交互在第四步才接入绘制线程。
