# Android 兼容性回归

v0.6.52 使用 JUnit 4.13.2 和 Robolectric Native Graphics 运行，覆盖宽屏、近方形窗口、折叠尺寸和模拟挖孔边距。检查菜单、结算、排行、跨岛、续飞、钱包、装扮和极光阶段。详细结果见[专项回放](../v0652/README.md)。

API 29 至 35 使用 Robolectric 4.14.1，API 36 和 37 使用 4.18.1。两组使用相同的测试场景。

## 复现方法

1. 按项目首页说明编译 APK。为独立测试 JVM 准备 Android 编译类路径、Robolectric 和 JUnit 依赖。
2. 一起编译 `src/studio/cloudhopper/game/*.java` 和本目录的 `CompatibilityTest.java`。运行目录的类路径中放置 `com/android/tools/test_config.properties`，其中 `android_merged_manifest`、`android_merged_assets`、`android_merged_resources`、`android_resource_apk` 分别指向本项目清单、assets、res、已构建 APK 的绝对路径，`android_custom_package` 为 `studio.cloudhopper.flight`。
3. 将测试类的 `@Config` 加入目标 SDK，例如 `@Config(sdk=29,qualifiers="zh-rCN-w960dp-h540dp-land-xhdpi")`。运行 `org.junit.runner.JUnitCore studio.cloudhopper.game.CompatibilityTest`，依次替换 SDK，检查每次的 PASS 与 JUnit 结果。测试中关闭了测试框架的 Conscrypt 扩展，以避免本地 JVM 在加载 Android 17 环境时提前初始化 Build 类。游戏本身没有网络权限。
4. 在项目根目录另行运行 `bash test.sh` 与 `bash qa/v0628/test-mixer.sh`，验证飞行回放、计分、音频路由与进度。

这是框架级模拟测试，未在实体手机上测量 GPU 帧率、扬声器效果、厂商后台策略或真实覆盖安装。
