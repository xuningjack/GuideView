# GuideView

第一次安装，或 `versionName` 变化之后，用可滑动的引导页介绍应用，最后一页点「立即体验」进入登录。同一版本再次冷启动会跳过引导。

界面用 Kotlin 和 Jetpack Compose 重写。下面的截图来自 Android 17（API 37）模拟器上的 debug 包。

## 运行界面

| 第 1 页 · 记录。首次安装，或已完成版本与当前 `versionName` 不同 | 第 2 页 · 时间轴。左右滑动切换，页码画在原图里 | 第 3 页 · 分享。记录默认私密，直到分享出去 | 第 4 页 · 「立即体验」。只有这一页出现按钮，点击后才写入已完成版本 | 再次冷启动 · 登录。同一版本直接进入，用户名和密码可以输入 |
| --- | --- | --- | --- | --- |
| ![引导第 1 页](docs/screenshots/guide-1.png) | ![引导第 2 页](docs/screenshots/guide-2.png) | ![引导第 3 页](docs/screenshots/guide-3.png) | ![引导第 4 页](docs/screenshots/guide-4.png) | ![登录页](docs/screenshots/login.png) |

## 架构

单模块。引导只有两屏，不再拆成多 Gradle module。依赖方向是界面到数据，策略判断不依赖 Android。

```text
MainActivity
  enableEdgeToEdge + GuideApp
    GuideViewModel
      GuidePolicy          纯函数：已完成版本 != 当前 versionName 就显示引导
      GuideRepository      DataStore，键 guide_completed_version
    NavHost
      GuideScreen          HorizontalPager，四张引导图
      LoginScreen          用户名 / 密码
```

```mermaid
flowchart TD
  start[冷启动] --> read[读取 DataStore 中的已完成版本]
  read --> policy{与 versionName 相同?}
  policy -->|否| guide[GuideScreen]
  policy -->|是| login[LoginScreen]
  guide -->|点击立即体验| save[写入当前 versionName]
  save --> login
```

旧实现有两个问题，这次改成一次写入：

- 版本号在引导还没看完时就写进 `SharedPreferences`，进程被杀掉后下次会跳过引导。
- 「已经进入」的布尔值调用了 `put` 但没有 `commit`，进程结束后可能丢失。

现在只在点击「立即体验」之后，用 DataStore 的 `edit` 原子写入当前 `BuildConfig.VERSION_NAME`。引导滑到一半被杀掉，下次仍会显示。把 `versionName` 从 `2.0` 改成别的值，会再看一遍引导。

`GuidePolicy` 的三条规则在 `app/src/test` 里有单元测试。

## 兼容范围

目标是 2026 年仍在 Google Play 上活跃的原生 Android 手机和平板。份额来自 2026 年 10 月 Android Studio 公布的 Play 近 7 日活跃设备，不是本仓库实测。

| API | 系统 | 大约份额 |
| --- | --- | --- |
| 37 | Android 17 | 0.9% |
| 36 | Android 16 | 25.4% |
| 35 | Android 15 | 14.7% |
| 34 | Android 14 | 15.3% |
| 33 | Android 13 | 11.8% |
| 31 | Android 12 | 9.6% |
| 30 | Android 11 | 10.5% |
| 24–29 | Android 7 到 10 | 约 11% |
| 23 及以下 | Android 6 及更早 | 约 0.5% |

据此选择：

- `minSdk` 24（Android 7.0）。API 23 及以下合计约 0.5%，不再作为主流设备保留。API 24 及以上大约覆盖 99.5% 的 Play 活跃设备，包括 Android 7 到 17。
- `targetSdk` 36。2026 年 8 月 31 日起，Google Play 要求新应用和更新至少面向 Android 16。
- `compileSdk` 37.2。Compose BOM `2026.12.00` 要求用 API 37.1 或更高版本编译。`targetSdk` 仍是 36，所以 Android 17 上跑的是 API 36 的行为。debug 包已在 API 37 模拟器上安装并走通引导和再次启动。

界面上的对应处理：

- `enableEdgeToEdge`，状态栏图标强制为深色，避免系统深色模式把白底上的图标刷成白色。Android 7 画不出深色导航栏图标，导航栏使用浅色遮罩。
- 引导图按宽度等比放入，不拉伸。原图是 640×1136，长屏上下留白，按钮落在留白处，不挡住页码。
- 按钮和登录表单使用导航栏、状态栏和输入法的 WindowInsets。登录页可滚动，大字号不会把输入框顶出屏幕。
- Activity 可调整大小，分屏和折叠屏沿用同一套布局。
- 不再申请存储权限。旧工程里的外部存储目录没有参与引导流程。

## 构建

需要 JDK 17 或 21，以及 Android SDK（已安装的平台要包含 `android-37.2`）。在 `local.properties` 里写 `sdk.dir`，或设置 `ANDROID_HOME`。

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:installDebug
```

已用 JDK 21 编过 debug、带 R8 的 release，以及单元测试。debug 包安装到模拟器后：四页可以滑动，最后一页进入登录，杀掉进程再打开直接是登录页。

清除应用数据，或提高 `versionName`，可以再次看到引导。
