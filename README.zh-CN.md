# Per-App Language

[English](README.md) | 简体中文 | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Français](README.fr.md)

**[支持 25 种语言](#ui-languages)**

## 下载

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/zh-cn_badge_web_generic.png" alt="立即在 Google Play 下载" height="60">](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
[<img src="https://raw.githubusercontent.com/machiav3lli/oandbackupx/main/badge_github.png" alt="Get it on GitHub" height="60">](https://github.com/TakeruF/android-perapp-language-selector/releases/latest)

也可通过 [ShizuStore](https://shizustore.com/apps/android-perapp-language-selector) 下载，下载链接指向 GitHub 发布的 APK。我们将继续开发和支持 Google Play 版和直接下载的 APK 版。

<details>
<summary>1.0.4 及更早版本用户须知</summary>

1.0.5 将包名从 `dev.takeru.perapplocale` 改为 `com.takeruf.perapplocale`，因此会作为独立应用安装。本地偏好设置不会迁移，需要重新授予 Shizuku 权限。已设置的各应用语言保存在 Android 中，**迁移时请勿使用“重置所有应用语言”**。

确认当前版本正常运行后，再卸载旧版即可。两者的名称和图标相同，卸载前请确认版本。

</details>

每个版本都使用同一密钥签名，证书指纹会发布在发行说明中。隐私详情请参阅[隐私政策](PRIVACY_POLICY.zh-CN.md)。

---

## 应用简介

一款 Android 工具，可为单个应用强制指定**语言区域（locale）** ——即使应用本身没有语言设置，
也从未出现在“设置 → 应用 → 应用语言”中，也可以使用。

你的手机可以保持日语，同时让微信和淘宝使用简体中文、ChatGPT 使用英语、Google 地图保持日语。

> **这不是翻译工具。**
> 它改变的是应用所“看到”的语言区域。如果应用没有提供该语言的资源，界面不会发生任何可见变化。
> 详见[它做不到什么](#它做不到什么)。

本应用提供 25 种[界面语言](app/src/main/res/xml/locales_config.xml)。列表按语言筛选，不区分地区。为应用设置语言时仍可选择具体地区，可选语言不限于这 25 种。

---

## 支持开发

如果 Per-App Language 对你有帮助，欢迎请我喝杯咖啡，支持后续开发。感谢你的支持！

[![通过 GitHub Sponsors 支持](https://img.shields.io/badge/GitHub-Sponsor-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/TakeruF)

**微信赞赏** — 使用微信扫描下方赞赏码即可支持。点击图片可查看原图。

[<img src="docs/donations/wechat.png" alt="TakeruF 的微信赞赏码" width="320">](docs/donations/wechat.png)

---

## 截图

<table>
  <tr>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/zh-CN/list.png" alt="显示各应用语言区域的应用列表" width="100%"><br>
      <sub><b>所有已安装应用</b><br>按语言或设置状态筛选</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/zh-CN/picker.png" alt="语言选择器" width="100%"><br>
      <sub><b>选择语言</b><br>按语言名称或 BCP 47 标签搜索</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/zh-CN/backup.png" alt="备份与恢复" width="100%"><br>
      <sub><b>备份与恢复</b><br>将设置迁移到新设备</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/zh-CN/setup.png" alt="Shizuku 设置指南" width="100%"><br>
      <sub><b>设置 Shizuku</b><br>四个步骤，无需 root，也无需电脑</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/zh-CN/help.png" alt="帮助页面" width="100%"><br>
      <sub><b>帮助</b><br>说明它能做什么，以及能力边界</sub>
    </td>
  </tr>
</table>

---

## 它实际上做了什么

Android 13 引入了**单应用语言区域** 。系统会为每个软件包保存一份 `LocaleList` 覆盖设置，
并在应用启动时将其应用到该应用的 `Configuration`。应用无需主动适配这项功能——
无论应用是否适配，框架都会覆盖其配置。

应用需要主动适配的只是被系统设置**列出** ：“设置 → 应用 → 应用语言”只会显示附带
`locales_config.xml`（`android:localeConfig`）的应用。没有该文件的应用在设置中不可见，
但底层语言区域覆盖机制依然可以正常工作。

本应用会为任意已安装软件包直接写入同一份覆盖设置。

---

## 使用要求

| | |
|---|---|
| Android | 13（API 33）或更高版本 |
| Root | 不需要 |
| [Shizuku](https://shizuku.rikka.app/) | 更改其他应用的语言时需要，已 root 的设备也可使用 Sui |

### 为什么需要 Android 13+

单应用语言区域是 Android 13 新增的平台功能。API 33 之前不存在 `LocaleManager`、
`"locale"` 系统服务和按软件包保存的 `LocaleList`，在 Android 12 及更早版本上也没有
可模拟这一功能的同类机制。

### 为什么需要 Shizuku

公开 API `LocaleManager.setApplicationLocales(LocaleList)` 只能写入**调用方自身** 软件包的
语言区域。其背后的系统服务提供了可指定软件包的版本：

```aidl
// frameworks/base/core/java/android/app/ILocaleManager.aidl
void setApplicationLocales(String packageName, int userId, in LocaleList locales);                          // API 33
void setApplicationLocales(String packageName, int userId, in LocaleList locales, boolean fromDelegate);    // API 34+
LocaleList getApplicationLocales(String packageName, int userId);
```

对其他应用执行这些操作通常需要系统权限。经用户授权后，通过无线调试或 USB 调试启动的 Shizuku 会借助 Android shell 代为执行操作。Per-App Language 本身不会获得这些系统权限。

* `android.permission.CHANGE_CONFIGURATION`——写入语言区域
* `android.permission.READ_APP_SPECIFIC_LOCALES`——读取语言区域
* `android.permission.FORCE_STOP_PACKAGES`——用于“应用并重启”

### 为什么需要完整的应用可见性

核心功能是让用户选择**任意已安装应用** ，而这些应用的软件包名称无法预先得知。
Android 的定向软件包查询无法生成这份列表，因此本应用声明了 `QUERY_ALL_PACKAGES`。
获取的软件包名称、显示名称、图标、语言区域设置和官方支持语言声明在设备本地处理。
本应用没有互联网权限，也不会共享应用清单。详见[隐私政策](PRIVACY_POLICY.zh-CN.md)。

### 备份与恢复

连接 Shizuku 后，在旧设备上选择 **⋮ → 备份与恢复 → 保存为 JSON**，保存当前已单独设置的应用语言，包括隐藏的系统应用，不含待恢复项。文件以明文保存包名、是否为分身和语言标签。存储服务可能同步文件，请选择可信的位置。

在新设备上从同一菜单选择 JSON 文件，核对列表后恢复。未列出的应用不受影响。未安装、无法确定对应分身或设置失败的项目会保留。安装应用或创建分身后，选择 **查看并重试**。

未连接 Shizuku 时，只能导出本应用记录的设置，可能不包含在 Android 设置中所做的更改。导入时选择 **加入待恢复列表** 即可保留全部项目，暂不更改语言。连接 Shizuku 后，选择 **查看并重试** 并确认即可批量应用。

---

## 设置

1. 从 [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) 或 [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest) 安装 Shizuku。已 root 的设备也可使用 Sui。
2. 任选以下一种方式启动 Shizuku。
   - **在设备上** — 连接 Wi-Fi，在开发者选项中开启“无线调试”。首次使用时，在 Shizuku 中开始配对，然后在“无线调试”中选择“使用配对码配对设备”。在 Shizuku 通知中输入配对码，返回 Shizuku 并点按“启动”。
   - **使用电脑** — 开启 USB 调试并授权所连接的电脑。在电脑上运行 Shizuku 中显示的 adb 命令。
3. 打开 Per-App Language，在首次显示的应用列表访问提示中选择“继续”。点按“授予权限”，然后允许 Shizuku 的授权请求。
4. 选择应用和语言，点按“应用”或“应用并重启”。

> 重启设备后，Android 会保留已设置的语言。如果 Shizuku 未运行，请在更改其他应用的语言前重新启动它。[Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0) 新增了自动启动选项，适用于连接到受信任 Wi-Fi 的 Android 13 及以上设备。

[Shizuku 文档](https://shizuku.rikka.app/guide/setup/)

---

## 语言区域更改是如何应用的

```
Per-App Language (uid 10xxx)
        │  ServiceManager.getService("locale")      ← 原始 Binder，此时尚无权限
        ▼
  ShizukuBinderWrapper                              ← 重新转发 Parcel
        │
        ▼
Shizuku 服务进程 (uid 2000 = com.android.shell)
        │  持有 CHANGE_CONFIGURATION / READ_APP_SPECIFIC_LOCALES / FORCE_STOP_PACKAGES
        ▼
LocaleManagerService  →  按软件包保存的 LocaleList 覆盖  →  下次启动应用时生效
```

本应用实现了两种与该服务通信的方式，并会自动回退：

1. **反射调用 `ILocaleManager$Stub.asInterface`** （首选）。它会检查设备上实际存在的方法，
   因此可自行适配 API 33 → 34 的签名变化（`fromDelegate`）以及 OEM 调整。
2. **手写 `Parcel` 事务** （回退方案），在隐藏 API 反射被阻止时使用。它完全不需要隐藏类，
   代价是需要硬编码事务 ID——自 API 33 起，这些接口在 AIDL 中的声明顺序一直没有变化。

**应用** 只写入语言区域。**应用并重启** 还会调用 `IActivityManager.forceStopPackage()`
并重新启动应用，因为运行中的应用只会把语言区域变化当作配置变化，而许多应用会在启动时缓存字符串，
从而忽略这一变化。

选择**系统默认** 会发送一个空的 `LocaleList`，这是系统框架中“清除覆盖设置”的机制。

---

## 它做不到什么

* **它不能翻译。** 为一个只提供英语资源的应用设置 `zh-CN` 不会产生可见变化。
  Android 会回退到应用的默认资源。
* **自行在内部选择语言的应用** （将语言保存在账号/服务器端，或提供自己的应用内设置）
  会忽略系统语言区域。部分中国超级应用属于这种情况。
* **只在进程启动时重新读取语言区域的应用** 需要使用“应用并重启”——这正是该按钮的用途。
* **应用内的网页内容** （WebView、服务器渲染的页面）通常跟随账号设置或 `Accept-Language`，
  而不是单应用语言区域。
* **某些 OEM 系统可能拒绝强制停止。** 语言区域仍会成功写入；你只需自行关闭应用。
  发生这种情况时，界面会明确提示。
* 在支持 Android 克隆配置文件的设备上，可以为原应用和分身分别设置语言。不支持管理工作资料或其他用户的应用。
* 一些深度修改的 OEM ROM 可能会进一步限制 shell 权限。此时，本应用会报告
  `SecurityException`，而不是静默失败。

---

## 兼容性

所有操作均通过标准 AOSP 接口完成——`"locale"` 和 `"activity"` 系统服务、
`PackageManager` 以及 Shizuku。项目没有针对特定 OEM 的分支，也没有设备型号白名单，
因此应能在 AOSP、Pixel、One UI、ColorOS、OriginOS 和 HyperOS 等系统上工作。
当厂商限制某项操作（最常见的是强制停止）时，本应用会显示失败信息，而不会通过特定设备专用的
变通方式绕过。

---

## 验证

特权层功能均经过实际验证，而非仅基于推测。`app/src/debug/.../LocaleGatewayProbe.kt`
会通过 `app_process` 以 uid 2000 运行真实的 `LocaleGateway` 和 `ProcessGateway` 类，
直接连接设备上的 `LocaleManagerService`——不使用 Shizuku，也不使用 mock：

> 探针会更改目标应用的语言，将其重置为系统默认值，然后强行停止该应用。请使用可以安全停止的测试应用。先确认 `adb shell cmd locale get-app-locales com.android.settings` 返回空列表（`[]`）。如果已设置语言，请换用其他测试包并再次检查。

```
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
```

它会同时测试反射路径和原始事务路径，并将每一项结果与
`cmd locale get-app-locales` 交叉核对。在 API 37 模拟器上，全部九项检查均通过，
确认硬编码事务 ID、Parcel 布局和 `fromDelegate` 参数均正确。

还在该模拟器上通过实际运行的 Shizuku 13.6.0 完成了端到端验证：状态转换
（未安装 → 需要授权 → 就绪）、权限对话框、为第三方应用应用 `zh-CN`、强制停止并重新启动，
以及重置为系统默认。每一步都通过 `cmd locale get-app-locales` 确认结果，而非仅相信界面显示。

需要明确说明一个限制：此处唯一可用的 Android 版本是 API 37，因此 API 33 的三参数
`setApplicationLocales` 分支是根据 AOSP 源码实现的，并未实际执行。实际运行的是 API 34+
的四参数分支。

固定的 OEM 横向测试步骤以及 Pixel/AOSP、One UI、ColorOS、HyperOS、vivo OriginOS 6、HONOR MagicOS 10 的当前验证状态记录在
[`docs/OEM_SMOKE_TEST.md`](docs/OEM_SMOKE_TEST.md) 中。

---

## 架构

```
app/src/main/java/com/takeruf/perapplocale/
├── PerAppLocaleApp.kt          Application；解除隐藏 API 限制，持有 ShizukuRepository
├── MainActivity.kt             单 Activity、Compose 宿主与事件衔接
├── core/
│   ├── SystemBinder.kt         服务查找 + ShizukuBinderWrapper
│   ├── LocaleGateway.kt        get/setApplicationLocales——反射 + 原始事务路径
│   └── ProcessGateway.kt       通过 IActivityManager 调用 forceStopPackage
├── shizuku/
│   ├── ShizukuState.kt         READY / PERMISSION_REQUIRED / NOT_RUNNING / NOT_INSTALLED
│   └── ShizukuRepository.kt    Binder + 权限监听器，以 StateFlow 暴露状态
├── data/
│   ├── AppInfo.kt              单行数据
│   ├── AppRepository.kt        PackageManager 查询
│   ├── LocaleOption.kt         语言标签和显示名称
│   ├── LocaleCatalog.kt        语言选项与搜索
│   ├── LocaleBackup.kt
│   ├── BackupJson.kt
│   └── SettingsStore.kt        DataStore：偏好设置 + 本地语言分配镜像
├── ui/                         Compose · Material 3 Expressive
│   ├── MainScreen.kt
│   ├── LocaleSheet.kt
│   ├── BulkLocaleSheet.kt
│   ├── BackupScreen.kt
│   ├── BackupController.kt
│   ├── SetupScreen.kt
│   ├── HelpScreen.kt
│   ├── MainViewModel.kt
│   └── theme/Theme.kt          可用时使用动态颜色；支持浅色 + 深色
└── util/AppIcon.kt             延迟加载、使用 LRU 缓存的启动器图标
```

数据流是单向的：`MainViewModel` 将 Shizuku 状态、软件包列表和 DataStore 偏好设置合并为一个
`MainUiState`；UI 是其纯函数，而 Snackbar、启动应用等一次性事件通过独立事件通道传递。

语言区域以系统记录为事实来源——DataStore 分别保存待恢复项目和当前设置的镜像，使列表可以在按软件包进行的
Binder 扫描完成前立即显示已配置的应用。

---

## 构建

```
git clone https://github.com/TakeruF/android-perapp-language-selector.git
cd android-perapp-language-selector
./gradlew assembleDebug
```

需要 JDK 17 和 Android SDK 37。用 Android Studio 打开后应可直接导入。

### 发布版本构建

如果项目根目录中存在 `keystore.properties`，`assembleRelease` 会为 APK 签名；
如果不存在，构建仍会成功，但生成的是未签名 APK。

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

该文件和密钥库均已加入 `.gitignore`。

---

<a id="ui-languages"></a>

## 界面语言

| [English](store-assets/screenshots/en/list.png) `en` | [Bahasa Indonesia](store-assets/screenshots/id/list.png) `id` | [Français](store-assets/screenshots/fr/list.png) `fr` | [ไทย](store-assets/screenshots/th/list.png) `th` | [فارسی](store-assets/screenshots/fa/list.png) `fa` |
|---|---|---|---|---|
| [简体中文](store-assets/screenshots/zh-CN/list.png) `zh-CN` | [日本語](store-assets/screenshots/ja/list.png) `ja` | [Türkçe](store-assets/screenshots/tr/list.png) `tr` | [Українська](store-assets/screenshots/uk/list.png) `uk` | [Bahasa Melayu](store-assets/screenshots/ms/list.png) `ms` |
| [繁體中文](store-assets/screenshots/zh-TW/list.png) `zh-TW` | [Русский](store-assets/screenshots/ru/list.png) `ru` | [Tiếng Việt](store-assets/screenshots/vi/list.png) `vi` | [Polski](store-assets/screenshots/pl/list.png) `pl` | [Nederlands](store-assets/screenshots/nl/list.png) `nl` |
| [Español](store-assets/screenshots/es/list.png) `es` | [हिन्दी](store-assets/screenshots/hi/list.png) `hi` | [한국어](store-assets/screenshots/ko/list.png) `ko` | [Italiano](store-assets/screenshots/it/list.png) `it` | [اردو](store-assets/screenshots/ur/list.png) `ur` |
| [Português (Brasil)](store-assets/screenshots/pt-BR/list.png) `pt-BR` | [Deutsch](store-assets/screenshots/de/list.png) `de` | [العربية](store-assets/screenshots/ar/list.png) `ar` | [বাংলা](store-assets/screenshots/bn/list.png) `bn` | [Filipino](store-assets/screenshots/fil/list.png) `fil` |

---

## 反馈与贡献

如果发现翻译错误，请使用[翻译错误 Issue 模板](https://github.com/TakeruF/android-perapp-language-selector/issues/new?template=translation-error.yml)报告。
也欢迎提交 [Bug 报告](https://github.com/TakeruF/android-perapp-language-selector/issues)和
[Pull Request](https://github.com/TakeruF/android-perapp-language-selector/pulls)。

---

## 致谢

* **[VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector)** ——
  该先驱项目证明了通过 Shizuku 控制单应用语言区域是可行的。本项目将其总体思路作为参考，
  但依据 AOSP 源码和 Shizuku API 独立实现，不包含其任何代码。（若将来引用其代码，
  会在此正式添加 Apache-2.0 署名。）
* **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** 及 Shizuku API。
* **[LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)** 。

## 许可证

Apache License 2.0——详见 [LICENSE](LICENSE)。
