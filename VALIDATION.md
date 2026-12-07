# 实验二迁移验证记录

日期：2026-12-07。

## 已执行

- Gradle 9.1.0 / AGP 9.0.1 / Studio JBR 21：`:app:assembleDebug :app:lintDebug :game-core:check` 成功，最终配置重跑也成功。
- 核心回归检查通过：初始生成和射击、独立对局与固定随机种子、移动边界、游戏结束、冻结与炸弹效果、击杀计分与 Boss 阈值、难度时钟。
- APK 元数据确认 applicationId=edu.hitsz.aircraftwar、minSdk=30、targetSdk=36、启动 Activity=MainActivity。
- 所有 drawable 名称合法，图片字节与原始压缩包一致。
- 在本机 API 30 / x86_64 临时模拟器安装 APK 成功，冷启动成功。
- 已查看启动、运行、触屏拖动和横屏截图；英雄机、敌机与双方子弹可见，背景发生滚动，拖动后英雄机位置变化，横屏保持比例并留黑边。
- 模拟器实测分数到达 10，生命归零后显示 GAME OVER 和最终分数；已查看截图。
- 线程实测：游戏前台有 AircraftWar-render，HOME 后消失，返回后恢复。
- 测试结束时 crash 日志为空。

## 限制与待本人完成

- Lint 无错误，有 26 条警告：图片目录密度建议 19 条、备用图片未使用 5 条、备份规则 1 条、缺省应用图标 1 条。图片按课程放 drawable，加载时明确禁用 density 缩放；备用图为原始项目资源。
- 未进行真机、API 36、多厂商设备或长时间压力测试。
- 旋转屏幕默认重建 Activity 并开始新局，未实现跨重建保存局内状态。
- Gitee 仓库地址未提供，未执行上传；Git 初始化后按四步重新构建、验证并提交，使用当前时间，提交说明标明阶段重建。
- AI_USAGE.md 的本人理解与修改内容需要本人如实填写。

截图与线程取样保存在本地 `.verification/`，该目录不提交。

## Git 四步阶段重建复验

用户初始化 Git 后，四阶段均独立构建、安装、启动并检查 crash 日志，均成功。
阶段一为普通 XML 布局；阶段二预览 BitmapFactory 加载的背景和英雄机；
阶段三为 SurfaceView 子线程静态画面；阶段四为完整游戏，并通过 Lint 和核心回归。
本轮第四步触屏后截图得分 10，截图纳入 docs/migration。
