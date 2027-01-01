# Android 兼容性回归

本次 v0.6.39 使用 JDK 21、JUnit 4.13.2 和 Robolectric 的 Native Graphics 运行。每个 API 单独启动一个 JVM，测试使用本次 APK 的资源及同一份 Java 源代码。

| 测试环境 | Android API |
| --- | --- |
| Robolectric 4.14.1 | 29、30、31、32、33、34、35 |
| Robolectric 4.18.1 | 36、37 |

每个 API 都绘制 800 × 480、1280 × 720、1280 × 960、1600 × 720、1024 × 1024 五种窗口。第三和第四种注入了边缘遮挡。用断言检查菜单的可用空间、画布绘制、异常设置回退、原有星章和云巢等级加载、主指离开、多指接触、触摸取消、三种模式、日落结算、暂停恢复、后台计时冻结与销毁后回调。另测低内存纹理尺寸、拖动误触、500 毫秒和 1.4 秒停顿后的自动暂停、错误存档类型、损坏的快照和三种模式的存档续飞。快照测试在清除内存中的飞行状态后读回数据，比较接下来 3 秒的位置、得分和夜航对手。未模拟厂商强杀进程。

新增检查覆盖 4.8 / 9.6 公里夜航切换、两位对手赛程、旧格式和新版暂停快照、云巢等级与星章回退保护、双倍奖励合并。排行榜测试用连续 25 次构造的结算触发淘汰，再验证同分、同距离、重复保存、分页、重新加载和返回结算。测试局不会随 APK 分发。

## 复现方法

1. 按项目首页说明编译 APK。为独立测试 JVM 准备 Android 编译类路径、Robolectric 和 JUnit 依赖。
2. 一起编译 `src/studio/cloudhopper/game/*.java` 和本目录的 `CompatibilityTest.java`。运行目录的类路径中放置 `com/android/tools/test_config.properties`，其中 `android_merged_manifest`、`android_merged_assets`、`android_merged_resources`、`android_resource_apk` 分别指向本项目清单、assets、res、已构建 APK 的绝对路径，`android_custom_package` 为 `studio.cloudhopper.flight`。
3. 将测试类的 `@Config` 加入目标 SDK，例如 `@Config(sdk=29,qualifiers="zh-rCN-w960dp-h540dp-land-xhdpi")`。运行 `org.junit.runner.JUnitCore studio.cloudhopper.game.CompatibilityTest`，依次替换 SDK，检查每次的 PASS 与 JUnit 结果。测试中关闭了测试框架的 Conscrypt 扩展，以避免本地 JVM 在加载 Android 17 环境时提前初始化 Build 类。游戏本身没有网络权限。
4. 在项目根目录另行运行 `bash test.sh` 与 `bash qa/v0628/test-mixer.sh`，验证飞行回放、计分、音频路由与进度。

这是框架级模拟测试，未在实体手机上测量 GPU 帧率、扬声器效果、厂商后台策略或真实覆盖安装。
