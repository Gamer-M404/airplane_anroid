# 四步迁移阶段重建

这是用户初始化 Git 后，基于已完成工程重新拆分和验证的记录，使用实际提交时间。

当前阶段：2/4。

1. 普通 XML 布局的 Android 空壳，验证构建、安装、启动。
2. drawable 原图与 BitmapFactory 缓存，普通布局预览背景和英雄机。
3. SurfaceView + Callback + Runnable，通过 Canvas 提交静态背景和英雄机。
4. 接回游戏更新、背景滚动、触屏输入、碰撞与计分。

各阶段独立构建安装并启动后再提交；Gitee 上传另行进行。
