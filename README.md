# EinkHViewer

[![CI](https://github.com/blissky/EinkHViewer/actions/workflows/ci.yml/badge.svg)](https://github.com/blissky/EinkHViewer/actions/workflows/ci.yml) · [问题反馈](https://github.com/blissky/EinkHViewer/issues) · [GPL 许可](LICENSE)

EinkHViewer 是基于 [EhViewer](https://github.com/ZhanZiyuan/EhViewer) 的 Android 墨水屏专用版，面向黑白和彩色设备。应用从启动起使用高对比界面，阅读时直接翻页，拖动进度条松手后跳转。最低支持 Android 8.0（API 26）。

项目正在开发中。当前由系统管理面板刷新，厂商局刷、全刷及功耗表现仍需真机验证。阅读和刷新策略参考 [KOReader](https://github.com/koreader/koreader)。

## 下载安装

在 [Releases](https://github.com/blissky/EinkHViewer/releases) 的 **Assets** 中下载正式版 APK。多数新设备使用 `arm64-v8a`，不确定架构时选择 `universal`。

如需测试包，登录 GitHub，打开 [CI 构建记录](https://github.com/blissky/EinkHViewer/actions/workflows/ci.yml)，选择 `main` 分支成功的构建，在 **Artifacts** 下载 `EinkHViewer-debug-<运行序号>-<提交号>` 并解压。主分支测试包和正式版使用相同包名与签名，覆盖安装时请选择版本代码更高的构建。

## 文档

- [墨水屏改造进度](todo.md)
- [公开仓库与构建流程](docs/github-upload.md)
- [上游使用与开发文档](docs/README.md)
- [上游中文更新日志](docs/CHANGELOG_zh-CN.md)
- [上游版权声明](NOTICE)

## 致谢

感谢 EhViewer 历代维护者和以下开源项目。

- [Arrow](https://arrow-kt.io/)
- [AOSP & AndroidX](https://source.android.com/)
- [Kotlin & KotlinX](https://kotlinlang.org/)
- [Material Icons](https://github.com/google/material-design-icons)
- [Ktor](https://ktor.io/)
- [Coil](https://coil-kt.github.io/coil/)
- [Compose Destinations](https://composedestinations.rafaelcosta.xyz/)
- [libarchive](https://www.libarchive.org/)
- [KOReader](https://github.com/koreader/koreader)

# License

```text
Copyright 2014-2019 Hippo Seven
Copyright 2020-2022 NekoInverter
Copyright 2022-2023 Tarsin Norbin
Copyright 2023-2026 Foolbar
Copyright 2026-2027 ZhanZiyuan
Copyright 2027 blissky

EhViewer is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

EhViewer is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with EhViewer. If not, see <https://www.gnu.org/licenses/>.
```
