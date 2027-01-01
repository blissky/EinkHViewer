# EinkHViewer 墨水屏专用版改造计划

目标是让用户从打开应用、搜索和浏览画廊，到连续阅读、下载、休眠后续读，全程都能看清状态、准确翻页，静止时界面停止更新。

## 本轮开发进度

- **已写入源码，待 Android 编译和实机验证。** 专用高对比主题、静态加载和页码、直接翻页、松手跳页、按键长按去重、单次滑动翻页、画廊按键翻屏、缩略图固定占位和下载进度节流已实现。沿用现有分页、条漫、滤镜、图片缓存和设置组件。
- **已通过独立 JVM 测试。** [滑动方向和阈值](app/src/test/kotlin/com/hippo/ehviewer/ui/reader/PageTurnTest.kt) 3 项，[刷新策略及区域运算](app/src/test/kotlin/com/hippo/ehviewer/ui/reader/PageRefreshTest.kt) 7 项。刷新策略按 KOReader 的能力分级编写，目前只由测试替身驱动。应用仍由系统管理面板，尚未接入厂商接口和物理刷新回执。
- **仍需验证。** 本地已配置 Git 仓库，首次 [云端构建](docs/github-upload.md) 尚待验证。ADB 未发现设备。实机基线、旋转与手势冲突、动图生命周期、硬件刷新、灰阶和彩色画质、预取及功耗仍待验证。复选框只标记已经落实的独立任务，包含未验证环节的复合任务保持待办。

## 交付范围

- **只交付面向黑白和彩色墨水屏的 Android 专用版。** 从首次启动起，全应用始终采用高对比、低重绘、无过渡动画的界面。无需用户启用，不提供切换到普通屏体验的入口。保留 [现有最低版本](settings.gradle.kts#L36) API 26 和 [现有 ABI](app/build.gradle.kts#L17)。
- **通用适配**覆盖所有能运行本项目的 Android 墨水屏。即使厂商没有开放刷新接口，也能使用高对比界面、无动画翻页、分屏滚动、实体键和静态图片。系统负责驱动面板。
- **机型增强**按实际验证的机型和固件开放局刷、全刷及交互模式。面板类型、是否彩色、能否控制刷新分别判断。每项能力单独记录，未知设备直接使用通用墨水屏适配。
- **完成条件**为通用项通过黑白和彩色墨水屏真机验收，声称支持的硬件能力逐项通过真机测试。未取得真机证据的机型只标为通用适配。所有数值起点均为实验候选，发布前据实测定档。

## KOReader 源码对照

以 [KOReader](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/.gitmodules) 提交 `0930c1dd3f03` 为准。已按主仓库锁定版本递归检出 5 个直接子模块和嵌套的 `crengine`，包括 `koreader-base`（`b34b9a790354`）和 `android-luajit-launcher`（`e14441f72d6e`）。以下链接对应这组提交。

| 本地源码与行为 | 在本项目中的取舍 |
| --- | --- |
| [Android 设备层](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/android/device.lua#L83) 分别询问 `android.isEink()` 和 `android.isColorScreen()`。[通用设备层](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/generic/device.lua#L280) 允许覆盖低频平移默认值 | 设备识别只用于画质调校和硬件能力分派。把厂商调用限制在 Android 层 |
| [UIManager.setDirty](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/uimanager.lua#L701) 排队，[刷新合并](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/uimanager.lua#L1252) 合并相交或共边区域，保留更高质量和抖动提示，同轮至多计数一次 | 由可见内容变化产生刷新请求，窗口统一处理。Compose 重组、预取和解码完成都不能单独触发硬件刷新 |
| [刷新设置](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/elements/refresh_menu_table.lua#L54) 提供从不、每页、每 6 页和日夜自定义。[墨水屏菜单](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/elements/screen_eink_opt_menu_table.lua) 还提供降低平移频率和减少界面闪黑 | 用稳定阅读画面计数，菜单和进度更新独立处理。只向具备对应能力的用户展示硬件选项 |
| [阅读手势](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/readerui.lua#L118) 将部分平移事件频率从 30 降到 2。[滚动处理](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/modules/readerrolling.lua#L524) 在滚动结束时恢复较高质量 | 优先提供直接跳页和定距滚动。自由拖动保留准确输入，限制中间显示更新，结束时补一次清晰画面。避免给整个应用设 2 FPS 上限 |
| [阅读视图](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/modules/readerview.lua#L286) 在重排文档中比较前后页图片覆盖率，按需抖动和闪刷 | 漫画几乎每页都是大图，照搬覆盖率阈值容易每页闪黑。以用户设定的间隔和手动清残影为主，独立调校网点、渐变与彩色插画 |

### 输入、前光与彩屏

| 本地源码 | 对计划的影响 |
| --- | --- |
| [Android 输入处理](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/android/device.lua#L247) 对方向已随重力调整的按键跳过二次映射，并兼容触屏能力误报 | 第 2 步增加旋转前后按键和触摸实测，避免按机型名称推断全部输入行为 |
| [前光控制](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/android/powerd.lua#L33) 保留硬件原始色温档位，[配套测试](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/spec/unit/android_frontlight_warmth_spec.lua#L46) 覆盖零值、越界和不支持色温的设备 | 第 4 步验证进出阅读器不扰动系统前光。无需新增色温控制 |
| [彩色分页绘制](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/modules/readerview.lua#L268) 仅在启用硬件抖动、具备 Kaleido 波形、开启彩色显示和图片页刷新、非连续阅读且新页首次绘制时请求全刷 | 第 5 步区分彩色显示与彩色波形支持。[通用设备默认关闭该能力](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/generic/device.lua#L120)，不能据此认定 Android 彩屏支持 GCC16 |
| [暂停重绘与超时恢复](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/uimanager.lua#L169) 从首次暂停起计时，重复请求不延长期限，超时恢复绘制 | 第 5 步只对应用合并的刷新请求设置截止时间，保持 Compose 正常绘制 |

### Android 设备识别与刷新链路

1. [DeviceInfo.kt](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/device/DeviceInfo.kt#L870) 单独列出彩色机型，未知机型也保留颜色。[EPDFactory.kt](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/device/EPDFactory.kt#L24) 按机型选择控制器，未匹配时使用[空控制器](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/device/EPDFactory.kt#L243)。刷新接口探测失败时，由系统接管面板刷新，应用继续使用墨水屏专用界面。
2. [Device.kt](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/device/Device.kt#L15) 用平台是否为 `none` 表示控制器支持，用模式是否为 `all` 判断是否接管各类刷新。`isEinkFull()` 指完整刷新支持，仅能全刷的设备也会返回假。
3. [Android 帧缓冲](https://github.com/koreader/koreader-base/blob/b34b9a7903544abb087669b094e86879ec0a4523/ffi/framebuffer_android.lua#L148) 先更新窗口，再决定是否额外请求面板刷新。全刷检查控制器支持，分页局刷、界面局刷和快速刷新要求完整支持。[通用 A2 实现](https://github.com/koreader/koreader-base/blob/b34b9a7903544abb087669b094e86879ec0a4523/ffi/framebuffer.lua#L198) 回退到快速刷新，不能据此认定设备拥有独立 A2 波形。
4. [区域换算](https://github.com/koreader/koreader-base/blob/b34b9a7903544abb087669b094e86879ec0a4523/ffi/framebuffer_android.lua#L19) 先做边界裁剪和物理坐标转换，再传入左右、上下边界。Rockchip 全刷只传模式。[Lua 桥接](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/assets/android.lua#L2372) 调用 [MainActivity.einkUpdate](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/MainActivity.kt#L316) 的两个重载，最终交给具体控制器。两个重载都没有面板完成回执。

| 控制器示例 | 本项目策略 | 必测行为 |
| --- | --- | --- |
| 无控制器或接口不可用 | 系统管理刷新，保留全部通用适配 | 首次启动即生效，厂商调用为零 |
| [OnyxEPDController](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/device/epd/OnyxEPDController.kt#L14) 声明 `full-only` | 仅开放已验证的手动和周期全刷，其他绘制交给系统 | 菜单、拖动和进度变化不触发全刷 |
| [SunxiEPDController](https://github.com/koreader/android-luajit-launcher/blob/e14441f72d6e870b6aaffc8793d1c17d5cbec922/app/src/main/java/org/koreader/launcher/device/epd/SunxiEPDController.kt#L70) 声明 `all` | 分别核验页面、界面、快速更新、区域和延迟复位。该控制器按模式切换，未使用传入的矩形 | 验证快速模式退出，不能以 `all` 推定支持硬件局部区域 |

以上示例仅说明 KOReader 的分派逻辑。具体机型、固件、波形与调用时序仍需厂商资料和真机验证。Android 普通绘制、窗口帧率提示和黑白遮罩都无法保证面板全刷。

## 1. 建立基线与专用版默认行为

后续源码路径以 [应用包](app/src/main/kotlin/com/hippo/ehviewer) 为根，阅读器工具栏位于 [另一阅读器包](app/src/main/kotlin/eu/kanade/tachiyomi/ui/reader)。先留存同设备、同内容的对照结果，再实施改造。

- [ ] 按末尾矩阵跑原版。记录固件、系统对本应用的刷新配置、前光、温度、字号、方向和缓存状态。保存翻页视频、残影照片、静止时绘帧数和内存峰值。系统已有自动全刷时单独记录。
- [ ] 复用 [Settings.kt](app/src/main/kotlin/com/hippo/ehviewer/Settings.kt#L154) 的偏好和观察机制。在阅读设置中按设备能力提供全刷间隔、手动清残影等具体功能。文案沿用 [多语言资源](core/i18n/src/commonMain/moko-resources)，补齐默认与简中文案。
- [x] 统一主题、阅读器、图片和列表的显示行为，不引入全局启用标志或普通屏界面分支。面板类型未知时保留图片原色，硬件刷新能力未知时由系统管理面板。
- [x] 移除列表动画和翻页过渡的设置入口及对应动画分支，忽略旧版 `animateItems`、`pageTransitions` 偏好。保留灰度、反色、阅读方向、预加载等独立设置。
- [ ] 测试首次安装、从旧版升级、机型识别失败、旋转和进程重建。即使旧版已启用动画，也应始终直接翻页、静态显示列表。验证彩屏保留原色，阅读进度和下载任务保持不变。

## 2. 先打通无动画阅读

### 翻页、滑杆与手势

- [x] 让 [Utils.kt](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/Utils.kt) 的分页和列表滚动统一使用已有的 `scrollToPage`、`scrollBy`。核对 `GalleryPager.kt` 的滚轮、`PagerViewer.kt` 的点按、`WebtoonViewer.kt` 的上下翻屏及按键入口。保留原阅读方向、点按分区和反转选项。
- [ ] 验证 [SliderPagerDoubleSync.kt](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/SliderPagerDoubleSync.kt) 的滑杆提交路径。拖动仅改预览页码，通过 `ReaderAppBars.kt`、`ChapterNavigator.kt` 接通 [Slider 已有的结束回调](core/ui/src/commonMain/kotlin/com/ehviewer/core/ui/component/Slider.kt#L28)。松手一次跳到目标，取消还原，键盘及无障碍调节也能提交。落定后再同步 `startPage`，防止预览页写入历史。
- [ ] 分页时将未放大的横滑或竖滑识别为一次换页，避免跟手拖出两张半页。保留菜单、长按和双指缩放。放大后沿用先平移、到边界再翻页的逻辑。检查 `DoubleTapZoom.kt` 和 [横图缩放](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/PagerViewer.kt#L181)，在尺寸就绪后直接定位，取消先显示再放大的跳动。
- [ ] 保留条漫和连续纵向阅读。点按或按键按现有 `SCROLL_FRACTION = 0.75` 跳一屏的 75%，保留上下文。自由拖动减少惯性，按实测限制中间更新，松手提交最后位置。超长单图按视口位移识别翻屏，尺寸回填时保持阅读锚点。
- [ ] 复用 [KeyEventHandler.kt](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/KeyEventHandler.kt) 的上下方向键、PageUp/Down、可选音量键与反转。真机记录专用键映射，同一次按下只翻一次，过滤长按重复事件。弹窗、输入框或阅读器失焦时交还按键，音量翻页关闭时系统音量可用。

- [ ] 记录竖屏、横屏和倒置时同一实体键的系统键值与实际翻页方向。如果系统已经交换键值，应用不再随旋转交换。设备误报无触屏时，验证实际点按、滑动仍可用。

**验收**　横向左右两种方向、竖翻和条漫各测试首尾边界、连续按键、反向翻回、跨页拖动、缩放与旋转。逐次短按 30 次，无重复、漏翻或越界。跨 50 页拖动只提交一个目标，退出重进恢复最后提交页。

### 静态阅读界面

- [x] 在 [PagerItem.kt](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/PagerItem.kt#L82) 与 `ReaderScreen.kt` 将波浪进度、旋转等待和进度补间改成固定占位。缓存命中直接展示，慢加载才显示文字和分档百分比，失败、重试和拦截状态即时可见。只降低显示频率，保持请求和取消机制。
- [ ] 工具栏、页码、导航提示、设置面板和遮罩直接显隐。检查 `ReaderAppBars.kt` 和 `ReaderScreen.kt` 的静态显隐。关闭覆盖层时重绘被遮挡内容，页码固定位置并用实色背景保证黑白页都可读。
- [ ] 处理 [动态图可见性](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/PagerItem.kt#L130) 和缩略图加载。GIF、动态 WebP 默认展示静态帧，用户主动播放才连续绘制，离屏或退后台即停。验证解码器和 Painter 生命周期不会自行重播。

**验收**　慢网、断网、缓存命中和本地归档分别试读。静态页、等待页与已暂停动图静置 30 秒，相关组件无循环动画或定时重绘。错误重试、解除拦截和分享入口仍可操作。

## 3. 覆盖阅读器以外的界面

- [ ] 在 [EhTheme](app/src/main/kotlin/com/hippo/ehviewer/ui/theme/Theme.kt#L17) 统一使用高对比固定配色。默认白底黑字，深色模式使用实色反差。同步系统栏图标、阅读背景和弹窗。选中、下载、收藏、评分和分类增加勾选、文字或轮廓，灰度下也能区分。检查大字号、焦点框和至少 48 dp 的关键触控目标。
- [ ] 从 [导航过渡](app/src/main/kotlin/com/hippo/ehviewer/ui/Theme.kt#L48) 和 `ui/MainActivity.kt` 取消进退场位移、共享元素动画。逐项检查抽屉、弹层、点击波纹、下拉刷新与列表边缘拉伸，保留立即出现的按压反馈。逐项移除显式过渡动画。
- [ ] 在 `ui/screen` 的画廊列表、搜索、收藏、历史、评论和下载页面移除 `animateItems` 控制的列表动画。列表提供按可见高度跳屏的操作，保留少量重叠，返回后恢复位置。固定封面占位尺寸，减少图片陆续载入导致的整列跳动。
- [ ] [EhApplication.kt](app/src/main/kotlin/com/hippo/ehviewer/EhApplication.kt#L214) 移除默认的 300 ms 淡入，并核对单个图片请求没有重新启用淡入。详情页缩略图按可见范围加载，抑制激进预取。
- [ ] 下载列表合并可见行的进度变化，优先试验每秒至多一次，完成和失败即时显示。搜索、标签筛选、登录及网页授权、设置和文件选择逐页检查可读性。系统键盘、外部浏览器等由系统绘制的区域单独标注限制。

**验收**　从冷启动完成搜索、筛选、打开详情、收藏、下载、阅读及返回列表。检查浅色与深色、黑白与彩色、大字号及横竖屏，状态无需靠颜色猜测。加载完毕后列表停止重绘，下载后台速度和任务状态不受界面节流影响。

## 4. 调校黑白屏、彩屏和资源消耗

| 场景 | 黑白墨水屏 | 彩色墨水屏 |
| --- | --- | --- |
| 界面 | 白底、深色文字、实线分隔，检查灰阶相近的禁用态 | 同样保证明度对比，颜色仅作辅助提示 |
| 漫画 | 复用灰度滤镜，对比原图和灰度输出，优先保住细线、小字和浅网点 | 默认保留原色与用户主动选择的滤镜，检查浅色字、肤色、渐变和色偏 |
| 快速交互后 | 检查文字锐度、暗部层次和上一页轮廓 | 检查颜色是否恢复、边缘是否残留彩影，未经验证禁用黑白快速波形 |

- [ ] 先用 [PagerItem 的颜色矩阵](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/PagerItem.kt#L201) 做显示层处理。与 `ReaderContentOverlay` 的颜色叠加、负亮度和反色逐项组合测试，区分界面深色与图片反色，防止重复反色。下载、保存、分享和归档原文件保持原样。
- [ ] 只有实测出现色阶断层时才对比软件抖动和系统默认输出。先缩放至显示尺寸，再对静止图试验有序抖动。检查网点摩尔纹、缩放时纹理跳动和额外内存。系统或硬件已抖动时关闭软件路径，无法确认时默认不叠加。没有稳定收益就保留原管线。
- [ ] 核对 [Image.kt](app/src/main/kotlin/com/hippo/ehviewer/image/Image.kt#L95) 的解码尺寸、硬件位图条件及裁边、二维码检测顺序。显示处理不得修改共享位图或破坏 `pin/unpin`。如需缓存处理结果，按目标尺寸与显示参数区分，切换滤镜后不复用错误版本。
- [ ] [PageLoader.kt](app/src/main/kotlin/com/hippo/ehviewer/gallery/PageLoader.kt#L74) 创建时读取预取页数并按方向请求。分别用 `EhPageLoader.kt` 和 `ArchivePageLoader.kt` 测试原默认 5 页与 1、2 页。优先当前页，反向翻页取消过期预取。对比命中率、P95 等待时间与峰值内存后再决定是否限制低内存设备。独立保留用户主动下载。
- [ ] [ReaderScreen.kt](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/ReaderScreen.kt#L303) 的窗口亮度和暗色遮罩可能压低对比度。默认跟随系统前光，不自动修改设备亮度或色温。尊重常亮选项，阅读器退出恢复窗口属性。进入后台停止显示更新、动图和无用预取，恢复时复用已解码页。

- [ ] 在系统前光为最低档、色温为零或中间档时进出阅读器、取消设置、锁屏再恢复，确认应用未改写系统档位。无色温能力时不调用色温接口。

**验收**　黑白和彩色真机都跑线稿、网点、灰阶卡、彩色插画、横跨页和超长图。原图导出校验值一致，连续 100 次前后翻页无崩溃、错页或持续内存增长。比对同机同亮度待机与阅读耗电，记录节能和翻页等待的取舍。

## 5. 按能力接入硬件刷新

本阶段依赖第 1、2 步的设备能力判断和稳定翻页事件。通用路径始终可独立运行。先用测试替身记录请求序列，再选择有公开接口且可获得真机的设备验证。只为已证实的差异编写厂商适配。

| 触发点 | 应用发出的意图 | 计入周期 |
| --- | --- | --- |
| 页码、按压、菜单开关、下载进度 | 仅更新变化区域，弹窗关闭时包含原覆盖区 | 否 |
| 拖动、缩放、滚动中 | 合并中间位置，支持时短暂切换快速模式 | 否 |
| 拖动结束、缩放结束 | 退出快速模式，清晰重绘最终视口 | 仅实际翻屏时记一次 |
| 新页就绪并已显示、条漫定距翻屏完成 | 常规清晰更新，支持且到间隔时升级为全刷 | 是 |
| 手动清残影 | 支持时请求一次全屏高质量刷新 | 请求受理后清零 |
| 恢复前台、旋转、日夜切换 | 丢弃过期区域，布局稳定后重绘一次，按机型实测决定是否需要额外清残影 | 否 |

- [ ] **确认内容已显示。** 分页检查 `settledPage` 和当前页的 `PageStatus.Ready`，再等对应 Painter 就绪并绘制。条漫以滚动停止后的可见范围和偏移判断。为每次导航标记目标，离屏迟到结果、重组、占位、失败和预取都不消耗次数。同一页重试成功只计一次，翻回上一页重新计数。首屏作为基准。
- [ ] **合并请求。** 每个窗口每轮绘制合并相交或共边区域，使用窗口坐标并裁剪到可见边界。全刷覆盖局刷，清晰优先于快速，按需保留图像抖动提示。无区域能力时让系统绘制，避免把小更新一律升级为全刷。厂商要求绘制前设置模式或绘制后提交区域时，在对应时点执行。
- [ ] **验证彩屏刷新。** 只有厂商明确支持并通过真机验证时，才比较彩色分页首次绘制时的高质量刷新与常规周期刷新。记录残影、色偏、等待时间和闪黑次数。默认保留周期策略，连续滚动和已预加载的离屏图片不触发逐页全刷。
- [ ] **限制合并等待时间。** 若跨帧合并请求，从首个请求起设定最长等待时间，连续事件不得无限续期。用模拟时钟验证持续输入时仍能提交最新可见内容，手势结束时立即恢复清晰显示，窗口销毁后不补刷。
- [ ] **控制闪黑。** 对支持全刷的设备提供关闭周期、每页、每 6 页和自定义间隔，日夜分别保存。先以 6 页做对照，系统已代管时默认关闭应用周期。计数达到 N 的当次直接升级，避免先局刷再全刷。无完成回执时只记录请求已提交，实际面板效果由录像核验。提交失败时停用对应能力，不逐帧重试。切换阅读会话或间隔时重新计数。关闭周期仍可手动清残影。
- [ ] **处理异常与生命周期。** 逐项核实公开 SDK 的系统版本、许可、权限和返回语义。接口缺失、拒绝或超时时本次会话停用失败能力，继续通用绘制，设置页显示原因。手势取消、失焦、锁屏或退出阅读器时都要撤销快速模式并取消待处理请求。避免控制系统锁屏图或在后台补刷。
- [ ] **验证请求序列。** 测试间隔 0、1、6。间隔 6 时首屏后翻 12 次，只有第 6、12 次提交周期全刷。穿插菜单、预加载和同帧多次通知结果不变。第 4 次后手动成功全刷，下一次周期全刷落在第 10 次。无接口时厂商调用次数为零，隐藏不可用动作。

**验收**　同时对照请求记录与真机录像。确认快速模式退出后灰阶或颜色恢复，手动全刷能清除可辨识的上一页文字，无双闪、持续闪烁或退出后影响其他应用。仅有接口调用成功记录的机型继续列为待验证。

## 6. 测试矩阵与发布顺序

| 必测环境 | 核心用例 | 留存证据 |
| --- | --- | --- |
| 通用黑白 Android 墨水屏，无厂商接口或接口不可用 | 首次启动、翻页键、黑白交替、长图、休眠唤醒、低内存续读 | 翻页录像、残影照片、内存曲线 |
| 通用彩色 Android 墨水屏 | 彩色封面、图文混排、缩放、菜单遮挡、深浅切换 | 同曝光实拍、颜色恢复和可读性记录 |
| 每个拟支持硬件增强的机型与固件 | 分别启用局刷、全刷和快速模式，模拟接口失败，检查系统刷新策略冲突 | 支持项、请求序列、物理闪刷次数、降级结果 |
| Android 模拟器，覆盖 API 26 和较新系统 | 无厂商接口时仍使用专用界面、旧版动画偏好失效、旋转和进程恢复 | 截图、自动化结果、偏好前后对照 |

- [ ] **自动化。** 在 `app/src/test` 覆盖设备能力分派、按键去重、区域合并和刷新计数。在 `app/src/androidTest` 覆盖滑杆、阅读方向、异步页面乱序、界面切换和归档续读。按 [开发测试说明](docs/technical/development.md) 准备工具链与测试数据，运行 `./gradlew.bat :app:testDebugUnitTest :app:lintRelease :app:assembleDebug :app:assembleDebugAndroidTest`，再用现有设备验证工具执行仪器测试。
- [ ] **时延与残影。** 同一组本地图片按相同节奏翻页至少 30 次，冷热缓存分开。记录输入至应用绘制、输入至面板稳定的中位数与 P95，周期全刷单列。固定机位、曝光、前光和系统刷新档位，拍摄深色文字页切换到白页后的残留。按无痕、淡影不可读、字迹可读三级记录。截图只验布局，面板结果以实拍为准。
- [ ] **功耗与回归。** 原版和改造版各重复三轮同长度阅读与静置，固定网络、前光和翻页节奏。记录应用绘制帧、耗电、内存峰值、误翻次数和异常闪黑。若非全刷翻页 P95、残影等级或耗电持续劣于基线，定位并撤回对应优化，再复测。
- [ ] **交付顺序。** 先完成第 1～3 步并发布专用版试用包，再完成第 4 步的黑白和彩色真机调校。第 5 步按机型独立发布，未经验证的增强保持关闭。第 6 步贯穿每次交付，发布说明列出设备、固件、已验证能力、系统设置建议和已知限制。硬件增强异常时由系统接管相关刷新，专用界面和阅读行为保持不变。
- [ ] **按能力分派。** 用测试替身分别模拟系统管理、仅全刷和多模式。逐项检查全刷、区域、快速和颜色能力。即便控制器定义了局刷常量，也要遵守其实际支持模式。用同品牌不同机型验证不会复用错误配置。
- [ ] **核对矩形语义。** 以左上角 (40, 60)、宽 100、高 150 的非原点区域测试，边界参数应为 (40, 60, 140, 210)，宽高参数应为 (40, 60, 100, 150)。按目标接口转换一次，覆盖旋转、窗口偏移和越界裁剪。无法确认区域支持时保留系统绘制。
