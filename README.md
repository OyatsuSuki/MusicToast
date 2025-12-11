# 🎵 MusicToast

![Fabric](https://img.shields.io/badge/Loader-Fabric-beige)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.6%2B-green)
![License](https://img.shields.io/badge/License-MIT-blue)
![Platform](https://img.shields.io/badge/Platform-Windows%20Only-blueviolet)

**MusicToast** 是一个 Minecraft Fabric 模组，它能在游戏内显示外部音乐播放器（如网易云音乐、Spotify、Foobar2000 等）的“正在播放”提示。

**MusicToast** is a Minecraft Fabric mod that displays "Now Playing" notifications from external music players (like Netease Cloud Music, Spotify, Foobar2000, etc.) inside the game.

---

## ✨ 特性 / Features

* **🎧 多播放器支持 (Multi-Player Support)**
    * 支持同时监听多个音乐播放器进程。
    * Supports monitoring multiple music player processes simultaneously.
    * 默认支持/Default support: `cloudmusic.exe` (网易云), `QQMusic.exe`, `Spotify.exe`, `YesPlayMusic.exe`, `foobar2000.exe`.

* **🎨 多种通知样式 (Visual Styles)**
    * **弹窗 (Toast)**: 原版 Minecraft 音乐弹窗样式。
    * **进度 (Advancement)**: 类似成就解锁的样式，带有随机唱片图标。
    * **系统通知 (System)**: 简单的系统提示框。
    * **快捷栏 (Action Bar)**: 在物品栏上方显示文字（支持自定义颜色）。

* **🧹 智能标题清洗 (Smart Title Cleaning)**
    * 支持**简单屏蔽词**和**正则表达式**。
    * 自动去除如 ` - Google Chrome` 或 `(Official MV)` 等无关后缀。
    * Remove unwanted suffixes like ` - Google Chrome` using simple ignore lists or Regex.

* **🕵️ 后台检测 (Background Detection)**
    * 即使播放器最小化到系统托盘，Mod 依然可以检测到切歌（需在配置中开启“所有窗口”模式）。
    * Detects song changes even if the player is minimized to the system tray (requires "All Windows" mode).

* **⚙️ 高度可配置 (Highly Configurable)**
    * 完全集成 **Mod Menu** 和 **Cloth Config**。
    * 随时在游戏中修改进程列表、颜色、样式和检测逻辑。

---

## 📥 安装 / Installation

1.  确保你已经安装了 **Fabric Loader**。
2.  下载最新版本的 `MusicToast`。
3.  将 `.jar` 文件放入游戏的 `mods` 文件夹中。
4.  **(强烈推荐/Highly Recommended)** 安装以下前置模组以获得完整的配置界面：
    * [Fabric API](https://modrinth.com/mod/fabric-api)
    * [Cloth Config API](https://modrinth.com/mod/cloth-config)
    * [Mod Menu](https://modrinth.com/mod/modmenu)

> **注意**: 本模组利用 Windows API 获取窗口标题，因此**仅支持 Windows 操作系统**。在 macOS 或 Linux 上加载时模组会自动禁用以防止崩溃。
> **Note**: This mod uses Windows API to fetch window titles, so it is **Windows Only**. It will automatically disable itself on macOS or Linux to prevent crashes.

---

## 🛠️ 配置指南 / Configuration

进入游戏后，点击 `模组 (Mods)` -> 选择 `MusicToast` -> 点击配置按钮即可修改设置。

### 主要选项 (General)
* **监听模式 (Detection Mode)**:
    * `仅可见窗口 (Visible Only)`: 性能最好，但无法检测最小化到托盘的播放器。
    * `所有窗口 (All Windows)`: 可以检测后台/托盘播放器。
* **通知样式 (Notification Style)**: 选择你喜欢的弹窗外观。
* **允许重叠 (Allow Overlap)**:
    * 开启后，即使原版背景音乐正在播放，本模组也会弹窗。
    * 关闭后，只有当原版“音乐”音量为 0% 时，本模组才会工作。

### 高级设置 (Advanced)
* **进程列表 (Process Names)**: 添加你的播放器进程名（例如 `chrome.exe`）。
* **屏蔽词列表 (Ignore List)**: 添加你想从标题中删除的字符串。
* **正则屏蔽 (Regex Ignore)**: 使用正则表达式清洗标题（例如 `\s*\(.*\)` 去除末尾括号）。

---

## ❓ 常见问题 / FAQ

**Q: 为什么切歌没有弹窗？**
A: 请检查以下几点：
1. 你的播放器是否正在播放，且窗口标题包含 ` - `（分隔符）。
2. 你的播放器进程名（如 `cloudmusic.exe`）是否在 Mod 配置的列表中。
3. 如果播放器最小化到了托盘，请将监听模式改为“所有窗口”。
4. 检查游戏设置中“音乐”音量是否为 0（除非你开启了“允许重叠”）。

**Q: 如何获取浏览器中播放的歌曲？**
A:
1. 在配置中添加浏览器的进程名（如 `chrome.exe` 或 `msedge.exe`）。
2. 在“屏蔽词列表”中添加浏览器的标题后缀（如 ` - Google Chrome`），否则弹窗会很长。

---

## 📄 许可证 / License

本项目采用 [MIT License](LICENSE) 许可证。
This project is licensed under the [MIT License](LICENSE).

---

**Contact**:
* 🐛 Issues: [GitHub Issues](https://github.com/Oyatsu/MusicToast/issues)
* 💻 Source: [GitHub Repository](https://github.com/Oyatsu/MusicToast)