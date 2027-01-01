# EinkHViewer 墨水屏专用版改造计划

目标是让用户从打开应用、搜索和浏览画廊，到连续阅读、下载、休眠后续读，全程都能看清状态、准确翻页，静止时界面停止更新。

## 本轮开发进度

- **已写入源码，待 Android 编译和实机验证。** 专用高对比主题、静态加载和页码、直接翻页、松手跳页、按键长按去重、单次滑动翻页、画廊按键翻屏、缩略图固定占位和下载进度节流已实现。沿用现有分页、条漫、滤镜、图片缓存和设置组件。
- **已通过独立 JVM 测试。** 翻页、缩放、纵向拖动及原有刷新策略测试合计 23 项。`PageRefresh` 仅供既有测试使用，运行时没有接入面板控制。
- **仍需验证。** 本地已配置 Git 仓库，首次 [云端构建](docs/github-upload.md) 尚待验证。ADB 未发现设备。实机基线、旋转与手势冲突、动图生命周期、系统档位切换、灰阶和彩色画质、预取及功耗仍待验证。复选框只标记已经落实的独立任务，包含未验证环节的复合任务保持待办。

## 交付范围

- **只交付面向黑白和彩色墨水屏的 Android 专用版。** 从首次启动起，全应用始终采用高对比、低重绘、无过渡动画的界面。无需用户启用，不提供切换到普通屏体验的入口。保留 [现有最低版本](settings.gradle.kts#L36) API 26 和 [现有 ABI](app/build.gradle.kts#L17)。
- **通用适配**覆盖所有能运行本项目的 Android 墨水屏，统一提供高对比界面、直接翻页、松手滚动和实体键操作。
- **设备管理显示效果。** 由系统管理漫画、视频等档位及全刷、局刷、波形、抖动和清残影。应用不识别机型、不调用厂商接口、不写入或恢复系统档位。
- **完成条件**为通用项通过黑白和彩色墨水屏实机验收。记录系统档位和固件作为测试条件。

## KOReader 源码对照

以 [KOReader](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/.gitmodules) 提交 `0930c1dd3f03` 为准。已按主仓库锁定版本递归检出 5 个直接子模块和嵌套的 `crengine`，包括 `koreader-base`（`b34b9a790354`）和 `android-luajit-launcher`（`e14441f72d6e`）。以下链接对应这组提交。

| 本地源码与行为 | 在本项目中的取舍 |
| --- | --- |
| [Android 设备层](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/android/device.lua#L83) 分别询问 `android.isEink()` 和 `android.isColorScreen()`。[通用设备层](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/generic/device.lua#L280) 允许覆盖低频平移默认值 | 应用统一使用 Android 窗口，不探测面板和厂商控制器 |
| [UIManager.setDirty](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/uimanager.lua#L701) 排队，[刷新合并](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/uimanager.lua#L1252) 合并相交或共边区域，保留更高质量和抖动提示，同轮至多计数一次 | 借鉴合并中间状态的思路，手势结束后只提交最终位置 |
| [刷新设置](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/elements/refresh_menu_table.lua#L54) 提供从不、每页、每 6 页和日夜自定义。[墨水屏菜单](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/elements/screen_eink_opt_menu_table.lua) 还提供降低平移频率和减少界面闪黑 | 仅复用降低交互更新频率的思路，全刷策略交给系统 |
| [阅读手势](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/readerui.lua#L118) 将部分平移事件频率从 30 降到 2。[滚动处理](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/modules/readerrolling.lua#L524) 在滚动结束时恢复较高质量 | 优先提供直接跳页和定距滚动。自由拖动保留准确输入，限制中间显示更新，结束时补一次清晰画面。避免给整个应用设 2 FPS 上限 |
| [阅读视图](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/modules/readerview.lua#L286) 在重排文档中比较前后页图片覆盖率，按需抖动和闪刷 | 漫画几乎每页都是大图，照搬覆盖率阈值容易每页闪黑。以用户设定的间隔和手动清残影为主，独立调校网点、渐变与彩色插画 |

### 输入、前光与彩屏

| 本地源码 | 对计划的影响 |
| --- | --- |
| [Android 输入处理](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/android/device.lua#L247) 对方向已随重力调整的按键跳过二次映射，并兼容触屏能力误报 | 第 2 步增加旋转前后按键和触摸实测，避免按机型名称推断全部输入行为 |
| [前光控制](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/device/android/powerd.lua#L33) 保留硬件原始色温档位，[配套测试](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/spec/unit/android_frontlight_warmth_spec.lua#L46) 覆盖零值、越界和不支持色温的设备 | 第 4 步验证进出阅读器不扰动系统前光。无需新增色温控制 |
| [彩色分页绘制](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/apps/reader/modules/readerview.lua#L268) 仅在启用硬件抖动、具备 Kaleido 波形、开启彩色显示和图片页刷新、非连续阅读且新页首次绘制时请求全刷 | 保留原图颜色，设备自行决定波形、抖动和刷新范围 |
| [暂停重绘与超时恢复](https://github.com/koreader/koreader/blob/0930c1dd3f03ab72c0a754904a9a56ec87cd5700/frontend/ui/uimanager.lua#L169) 从首次暂停起计时，重复请求不延长期限，超时恢复绘制 | 手势取消时丢弃未提交的位移，避免阻塞后续触摸 |

## 1. 建立基线与专用版默认行为

后续源码路径以 [应用包](app/src/main/kotlin/com/hippo/ehviewer) 为根，阅读器工具栏位于 [另一阅读器包](app/src/main/kotlin/eu/kanade/tachiyomi/ui/reader)。先留存同设备、同内容的对照结果，再实施改造。

- [ ] 按末尾矩阵跑原版。记录固件、系统对本应用的刷新配置、前光、温度、字号、方向和缓存状态。保存翻页视频、残影照片、静止时绘帧数和内存峰值。系统已有自动全刷时单独记录。
- [x] 统一主题、阅读器、图片和列表的显示行为，不引入全局启用标志或普通屏界面分支。默认保留图片原色，所有设备的面板刷新均由系统管理。
- [x] 移除列表动画和翻页过渡的设置入口及对应动画分支，忽略旧版 `animateItems`、`pageTransitions` 偏好。保留灰度、反色、阅读方向、预加载等独立设置。
- [x] 清理普通屏界面效果。禁用主题波纹和越界拉伸，浮动菜单、评论输入、设置项、下载视图及数字直接更新，取消收藏转盘惯性与悬浮按钮回弹。
- [ ] 测试首次安装、从旧版升级、旋转和进程重建。即使旧版已启用动画，也应始终直接翻页、静态显示列表。验证彩屏保留原色，阅读进度和下载任务保持不变。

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
- [x] 列表和网格松手时按净位移滚动，隐藏滚动条。搜索栏直接显隐、展开和收起，快速搜索侧栏直接开关，抽屉背景移除模糊滤镜。
- [ ] 实测慢拖、折返、横滑删除、排序、下拉刷新、手势取消和网页点击。确认弹出输入法后能输入、选建议和返回，画廊切换无模糊残留。
- [ ] 在 `ui/screen` 的画廊列表、搜索、收藏、历史、评论和下载页面移除 `animateItems` 控制的列表动画。列表提供按可见高度跳屏的操作，保留少量重叠，返回后恢复位置。固定封面占位尺寸，减少图片陆续载入导致的整列跳动。
- [ ] [EhApplication.kt](app/src/main/kotlin/com/hippo/ehviewer/EhApplication.kt#L214) 移除默认的 300 ms 淡入，并核对单个图片请求没有重新启用淡入。详情页缩略图按可见范围加载，抑制激进预取。
- [ ] 下载列表合并可见行的进度变化，优先试验每秒至多一次，完成和失败即时显示。搜索、标签筛选、登录及网页授权、设置和文件选择逐页检查可读性。系统键盘、外部浏览器等由系统绘制的区域单独标注限制。

**验收**　从冷启动完成搜索、筛选、打开详情、收藏、下载、阅读及返回列表。检查浅色与深色、黑白与彩色、大字号及横竖屏，状态无需靠颜色猜测。加载完毕后列表停止重绘，下载后台速度和任务状态不受界面节流影响。

## 4. 调校黑白屏、彩屏和资源消耗

| 场景 | 黑白墨水屏 | 彩色墨水屏 |
| --- | --- | --- |
| 界面 | 白底、深色文字、实线分隔，检查灰阶相近的禁用态 | 同样保证明度对比，颜色仅作辅助提示 |
| 漫画 | 复用灰度滤镜，对比原图和灰度输出，优先保住细线、小字和浅网点 | 默认保留原色与用户主动选择的滤镜，检查浅色字、肤色、渐变和色偏 |
| 快速交互后 | 检查文字锐度、暗部层次和上一页轮廓 | 检查颜色是否恢复、边缘是否残留彩影 |

- [ ] 先用 [PagerItem 的颜色矩阵](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/PagerItem.kt#L201) 做显示层处理。与 `ReaderContentOverlay` 的颜色叠加、负亮度和反色逐项组合测试，区分界面深色与图片反色，防止重复反色。下载、保存、分享和归档原文件保持原样。
- [ ] 对比系统档位下的网点、渐变和细线，保留原始图像管线，避免额外叠加软件抖动。
- [ ] 核对 [Image.kt](app/src/main/kotlin/com/hippo/ehviewer/image/Image.kt#L95) 的解码尺寸、硬件位图条件及裁边、二维码检测顺序。显示处理不得修改共享位图或破坏 `pin/unpin`。如需缓存处理结果，按目标尺寸与显示参数区分，切换滤镜后不复用错误版本。
- [ ] [PageLoader.kt](app/src/main/kotlin/com/hippo/ehviewer/gallery/PageLoader.kt#L74) 创建时读取预取页数并按方向请求。分别用 `EhPageLoader.kt` 和 `ArchivePageLoader.kt` 测试原默认 5 页与 1、2 页。优先当前页，反向翻页取消过期预取。对比命中率、P95 等待时间与峰值内存后再决定是否限制低内存设备。独立保留用户主动下载。
- [ ] [ReaderScreen.kt](app/src/main/kotlin/com/hippo/ehviewer/ui/reader/ReaderScreen.kt#L303) 的窗口亮度和暗色遮罩可能压低对比度。默认跟随系统前光，不自动修改设备亮度或色温。尊重常亮选项，阅读器退出恢复窗口属性。进入后台停止显示更新、动图和无用预取，恢复时复用已解码页。

- [ ] 在系统前光为最低档、色温为零或中间档时进出阅读器、取消设置、锁屏再恢复，确认应用未改写系统档位。无色温能力时不调用色温接口。

**验收**　黑白和彩色真机都跑线稿、网点、灰阶卡、彩色插画、横跨页和超长图。原图导出校验值一致，连续 100 次前后翻页无崩溃、错页或持续内存增长。比对同机同亮度待机与阅读耗电，记录节能和翻页等待的取舍。

## 5. 验证系统管理显示效果

- [x] 复查应用运行路径，不接入厂商 SDK，不设定刷新波形、刷新周期或窗口帧率。阅读器保留离屏合成，完成画面交给 Android 窗口。
- [x] 移除焦点刷新回调，撤销未改善切档的强制软件窗口绘制。主窗口沿用上游 1.15.17 默认硬件加速，图片解码和裁边保留软件位图。CI 安装包关闭调试标志，沿用固定签名。
- [x] 将应用 ID 改为 `com.blissky.einkhviewer`，移除调试包后缀。大我 B1051C Pro 的 E Ink 中心曾查询缺少后缀的旧包名并报错。新包名的独立测试页可正确识别，用户确认视频档即时生效。完整应用仍需验证。
- [ ] 在同一台设备上，用同一组已缓存图片对照上游正式包。分别记录系统面板切档后直接翻页、通过多任务切走再切回后的刷新耗时和残影。区分彩色变化与刷新速度变化，双向测试。不在应用中检测或切换系统档位。
- [ ] 检查返回前台、旋转、休眠唤醒及进入阅读器后系统设置是否保持。应用不通过强制重启、闪黑或改写系统设置干预档位。

## 6. 测试矩阵与发布顺序

| 必测环境 | 核心用例 | 留存证据 |
| --- | --- | --- |
| 通用黑白 Android 墨水屏 | 首次启动、翻页键、黑白交替、长图、休眠唤醒、低内存续读 | 翻页录像、残影照片、内存曲线 |
| 通用彩色 Android 墨水屏 | 彩色封面、图文混排、缩放、菜单遮挡、深浅切换 | 同曝光实拍、颜色恢复和可读性记录 |
| 支持系统应用级档位的 Android 墨水屏 | 固定设备设置，对比同组图片的翻页和列表滚动 | 系统设置、实拍残影、显示耗时 |
| Android 模拟器，覆盖 API 26 和较新系统 | 专用界面、旧版动画偏好失效、旋转和进程恢复 | 截图、自动化结果、偏好前后对照 |

- [ ] **自动化。** 在 `app/src/test` 和 `core/ui/src/commonTest` 覆盖翻页、按键去重、缩放及松手滚动。在 `app/src/androidTest` 覆盖滑杆、阅读方向、异步页面乱序、界面切换和归档续读。按 [开发测试说明](docs/technical/development.md) 准备工具链与测试数据，运行 `./gradlew.bat :app:testDebugUnitTest :app:lintRelease :app:assembleDebug :app:assembleDebugAndroidTest`，再用现有设备验证工具执行仪器测试。
- [ ] **时延与残影。** 同一组本地图片按相同节奏翻页至少 30 次，冷热缓存分开。记录输入至应用绘制、输入至面板稳定的中位数与 P95，周期全刷单列。固定机位、曝光、前光和系统刷新档位，拍摄深色文字页切换到白页后的残留。按无痕、淡影不可读、字迹可读三级记录。截图只验布局，面板结果以实拍为准。
- [ ] **功耗与回归。** 原版和改造版各重复三轮同长度阅读与静置，固定网络、前光和翻页节奏。记录应用绘制帧、耗电、内存峰值、误翻次数和异常闪黑。若非全刷翻页 P95、残影等级或耗电持续劣于基线，定位并撤回对应优化，再复测。
- [ ] **交付顺序。** 先完成第 1～3 步并发布专用版试用包，再完成画质、性能和系统显示兼容性验收，统一交付黑白和彩色墨水屏版本。
