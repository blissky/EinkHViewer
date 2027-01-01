# EinkHViewer 公开仓库与构建流程

目标仓库为 [blissky/EinkHViewer](https://github.com/blissky/EinkHViewer)，默认分支为 `main`。以下清单用于上传前复核。准备阶段只读检查 Git 状态。

## 上传前

1. 在仓库根目录运行 `git branch --show-current` 和 `git remote get-url origin`，确认分支与远端。不要把带有凭据的地址贴到公开日志。
2. 运行 `git status --short --untracked-files=all` 查看改动。首次导入应包含 `app`、`core`、`benchmark`、`build-logic`、`native`、`tools`、Gradle Wrapper、Rust 工具链配置、工作流、文档、`LICENSE` 和 `NOTICE`。
3. 用 `git ls-files -co --exclude-standard` 核对候选文件。排除本地 `refer/`、Gradle 缓存、编译产物、私有测试数据、签名材料和设备日志。确认文档、截图、测试样本和配置均适合公开。忽略规则对已经跟踪的文件无效。
4. 在 GitHub 确认目标仓库可见性及 Actions 权限。CI 构建任务只读仓库，仅正式发布任务 `publish-eink` 申请 `contents: write`，用于创建标签和 Release。需允许配置中固定版本的 Actions。首次导入涉及工作流文件，上传身份须有相应权限。

## 云端编译测试包

代码进入仓库后，[CI](../.github/workflows/ci.yml) 在分支推送、拉取请求或手动触发时运行。手动构建从 **Actions → CI → Run workflow** 选择目标分支，工作流文件需已存在于默认分支。

- `eink-debug` 使用仓库指定的 Java、Gradle、Rust 和 Android 构建配置，依次执行 `:app:testDebugUnitTest` 和 `:app:assembleDebug`。传入 `einkBuildNumber` 的 CI 安装包关闭 Android 调试标志。本地省略该参数仍可调试。
- 在成功运行的 **Artifacts** 中下载 `EinkHViewer-debug-<运行序号>-<提交号>`，保留 14 天。默认构建包含 `arm64-v8a`、`armeabi-v7a`、`x86_64` 和通用包。仅从可信分支下载。
- 调试版使用 CI 工作流的运行序号。以第 42 次运行为例，版本名为 `1.15.17-SNAPSHOT.42`，版本代码为 `180123`。重新运行同一次构建沿用原序号。失败、取消或其他分支的构建也会占用序号。
- 本仓库的 `main` 推送和手动构建使用固定调试证书，应用 ID 为 `com.blissky.einkhviewer`。迁移到新包名时请保留旧版并先导出数据。新版独立安装，导入并核对数据后再决定是否移除旧版。后续同一证书签署、版本代码递增的新版可直接覆盖安装。其他分支及拉取请求构建标记为 `test-only`，使用临时签名。
- 签名步骤读取 Actions Secrets 中的 `EINK_DEBUG_KEYSTORE_BASE64` 和 `EINK_DEBUG_STORE_PASSWORD`，逐个核对 APK 签名证书的 SHA-256 指纹，缺失或不匹配时停止发布。请离线保管 `.private-signing/eink-debug.p12` 和 `.private-signing/eink-debug.pass`，不要上传至代码仓库或构建产物。
- 此流程未覆盖仪器测试及硬件验收。仪器测试使用上游历史提交 `8fdfb6c5550fab506759a5587b1c8ee4050f507e` 中的归档样本，新仓库没有该提交，启用前需单独恢复样本来源。

首次构建失败时，先查看 `eink-debug` 中最早失败的步骤。区分工具链下载、单元测试、Kotlin 编译与原生编译错误，保留失败任务名和首条错误，公开日志前去除本地路径及账号信息。

## 发布正式版

在 [Actions → CI](https://github.com/blissky/EinkHViewer/actions/workflows/ci.yml) 中选择 **Run workflow**，分支选 `main`，在 `release_tag` 填入新版本号（如 `v1.15.18`）并运行。留空只编译测试包。原仓库的 `Release` 工作流仍保留上游限制。

也可在已进入远端 `main` 的提交上创建并推送标签，例如执行 `git tag v1.15.18 <提交号>` 和 `git push origin v1.15.18`。两种方式任选一种。使用 `v主版本.次版本.修订号` 格式，三段数字均不带多余前导零。发布前确认新版本高于已发布版本。

CI 执行单元测试和 `:app:assembleRelease`，版本名取标签去掉 `v` 后的值，版本代码沿用 `180081 + CI 运行序号`。固定签名及四种架构校验通过后，发布任务在 [Releases](https://github.com/blissky/EinkHViewer/releases) 自动生成更新说明并上传四个 APK。手动发布时缺少的标签会自动创建。已有标签必须指向本次构建的提交，已有正式版不会被覆盖。
