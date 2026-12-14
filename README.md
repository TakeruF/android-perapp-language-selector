# Per-App Language

English | [简体中文](README.zh-CN.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Français](README.fr.md)

**[Available in 25 languages](#ui-languages)**

## Download

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="60">](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
[<img src="https://raw.githubusercontent.com/machiav3lli/oandbackupx/main/badge_github.png" alt="Get it on GitHub" height="60">](https://github.com/TakeruF/android-perapp-language-selector/releases/latest)

Also available on [ShizuStore](https://shizustore.com/apps/android-perapp-language-selector), which links to the APKs published on GitHub. We will continue developing and supporting both the Google Play and direct APK releases.

<details>
<summary>Note for users of version 1.0.4 or earlier</summary>

Version 1.0.5 changed the package from `dev.takeru.perapplocale` to `com.takeruf.perapplocale`, so it installs as a separate app. Local preferences do not carry over; grant Shizuku permission again. Existing per-app languages remain stored in Android; **do not use “Reset all app languages” during migration**.

You can keep the old app until you confirm the current app works, then uninstall it. Both have the same name and icon, so check the version before uninstalling.

</details>

Every release is signed with the same key; the certificate fingerprint is published in the
release notes. Read the [Privacy Policy](https://takeruf.com/en/projects/per-app-language/privacy)
for privacy details; the editable source is [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

---

## About

An Android utility that forces a specific **locale** on individual apps — even apps that have no
in-app language setting and never show up under *Settings → Apps → App language*.

Your phone can stay in Japanese while WeChat and Taobao run in Simplified Chinese, ChatGPT runs
in English, and Google Maps stays in Japanese.

> **This is not a translator.**
> It changes the locale an app *sees*. If the app does not ship resources for that language,
> nothing visible will change. See [What this cannot do](#what-this-cannot-do).

Per-App Language supports 25 [interface languages](app/src/main/res/xml/locales_config.xml). The app list groups regional variants under one language filter. The target picker still offers individual regional locales, including languages outside the interface list.

---

## Support development

If Per-App Language is useful to you, you can support its continued development by buying me a coffee. Thank you!

[![Sponsor on GitHub](https://img.shields.io/badge/GitHub-Sponsor-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/TakeruF)

**WeChat** — scan the code in WeChat to send a tip. Click the image to view it at full size.

[<img src="docs/donations/wechat.png" alt="WeChat tipping code for TakeruF" width="320">](docs/donations/wechat.png)

---

## Screenshots

<table>
  <tr>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/en/list.png" alt="App list with per-app locales" width="100%"><br>
      <sub><b>Every installed app</b><br>Filter by language or configuration status</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/en/picker.png" alt="Language picker" width="100%"><br>
      <sub><b>Pick a language</b><br>Search by name or BCP 47 tag</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/en/backup.png" alt="Backup & restore" width="100%"><br>
      <sub><b>Backup & restore</b><br>Move settings to a new phone</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/en/setup.png" alt="Shizuku setup guide" width="100%"><br>
      <sub><b>Shizuku setup</b><br>Four steps, no root, no computer required</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/en/help.png" alt="Help screen" width="100%"><br>
      <sub><b>Help</b><br>What it does, and where it stops</sub>
    </td>
  </tr>
</table>

---

## What it actually does

Android 13 introduced **per-app locales**. The system keeps a per-package `LocaleList` override and
applies it to that app's `Configuration` when the app starts. Apps do not have to opt in for this
to work — the framework overrides the configuration regardless.

What apps *do* have to opt in to is being *listed*: *Settings → Apps → App language* only shows
apps that ship a `locales_config.xml` (`android:localeConfig`). Apps without it are invisible in
Settings even though the underlying override works perfectly.

This app writes that same override directly, for any installed package.

When an OEM's app-cloner is backed by Android's standard clone-profile type (such as compatible
ColorOS App Cloner setups), the original and cloned installation are separate rows. Their identity
is `packageName + userId`, so each can retain a different locale override.
Runtime system calls use that user ID, while the local assignment cache uses the Android user
serial number plus package name. This prevents a deleted clone profile's cached choice from being
applied if an OEM later reuses its numeric user ID.

---

## Requirements

| | |
|---|---|
| Android | 13 (API 33) or newer |
| Root | not required |
| [Shizuku](https://shizuku.rikka.app/) | Required to change other apps’ languages (or use Sui on a rooted device) |

### Why Android 13+

Per-app locales are a platform feature added in Android 13. `LocaleManager`, the `"locale"` system
service and the per-package `LocaleList` store simply do not exist before API 33, and there is no
comparable mechanism to emulate them on Android 12 and earlier.

### Why Shizuku

The public API, `LocaleManager.setApplicationLocales(LocaleList)`, only ever writes the **calling**
package's locales. The system service behind it exposes a package-scoped variant:

```aidl
// frameworks/base/core/java/android/app/ILocaleManager.aidl
void setApplicationLocales(String packageName, int userId, in LocaleList locales);                          // API 33
void setApplicationLocales(String packageName, int userId, in LocaleList locales, boolean fromDelegate);    // API 34+
LocaleList getApplicationLocales(String packageName, int userId);
```

These operations on other apps normally require system privileges. With wireless or USB debugging, Shizuku forwards the calls through the Android shell after you authorize Per-App Language. The app does not acquire those system permissions.

* `android.permission.CHANGE_CONFIGURATION` — to write a locale
* `android.permission.READ_APP_SPECIFIC_LOCALES` — to read one
* `android.permission.FORCE_STOP_PACKAGES` — for *Apply & Restart*

### Why full app visibility

The core feature is a picker for **any installed app**, whose package names cannot be known in
advance. Android's targeted package queries cannot build that list, so the app declares
`QUERY_ALL_PACKAGES`. It uses the resulting package names, labels, icons, locale settings, and
official language declarations locally. The app has no Internet permission and does not
share the inventory. See the [Privacy Policy](PRIVACY_POLICY.md).

### Backup & restore

On your old device, connect Shizuku and open **⋮ → Backup & restore → Save JSON**. This saves current overrides, including hidden system apps, without pending entries. The file is unencrypted and includes package names, clone status and language tags. Choose a trusted location as your provider may sync the file.

On the new device, choose the JSON file in the same menu and review the listed apps before restoring. Other apps keep their current languages. After installing missing apps or creating their clones, select **Review pending apps** to retry. Failed or ambiguous matches also stay pending.

With Shizuku disconnected, exports use only the settings recorded by this app. They may miss changes made in Android settings. Choose **Save as pending** to import without changing any languages. After connecting Shizuku, select **Review pending apps** and confirm to apply them together.

---

## Setup

1. Install Shizuku from [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) or [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest). On a rooted device you can use Sui instead.
2. Start Shizuku using **one** of these methods.
   - **On your phone** — Connect to Wi-Fi and enable Wireless debugging in Developer options. For first-time pairing, start pairing in Shizuku, choose “Pair device with pairing code” in Wireless debugging and enter the code in the Shizuku notification. Return to Shizuku and tap Start.
   - **With a computer** — Enable USB debugging and authorize your computer. Run the adb command shown in Shizuku on that computer.
3. Open Per-App Language and choose **Continue** on the installed-app notice. Tap **Grant permission** and approve the Shizuku request.
4. Select an app, choose a language and tap **Apply** or **Apply & Restart**.

> Android keeps existing language settings across reboots. If Shizuku is not running, start it again before changing other apps. [Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0) added optional automatic startup on Android 13+ when connected to trusted Wi-Fi.

[Shizuku documentation](https://shizuku.rikka.app/guide/setup/)

---

## How a locale change is applied

```
Per-App Language (uid 10xxx)
        │  ServiceManager.getService("locale")      ← raw binder, no permission yet
        ▼
  ShizukuBinderWrapper                              ← re-routes the parcel
        │
        ▼
Shizuku server process (uid 2000 = com.android.shell)
        │  holds CHANGE_CONFIGURATION / READ_APP_SPECIFIC_LOCALES / FORCE_STOP_PACKAGES
        ▼
LocaleManagerService  →  per-package LocaleList override  →  applied on next app start
```

The app implements two ways of speaking to that service, and falls back automatically:

1. **Reflection on `ILocaleManager$Stub.asInterface`** (primary). It inspects the method it finds
   on the device, so it adapts by itself to the API 33 → 34 signature change (`fromDelegate`) and
   to OEM tweaks.
2. **Hand-written `Parcel` transactions** (fallback), used when hidden-API reflection is blocked.
   It needs no hidden class at all, at the price of hard-coding transaction ids — which have kept
   the same AIDL declaration order since API 33.

**Apply** writes the locale only. **Apply & Restart** additionally calls
`IActivityManager.forceStopPackage()` and relaunches the app, because a locale change reaches a
running app as a configuration change, and many apps cache their strings at startup and ignore it.

Selecting **System Default** sends an empty `LocaleList`, which is how the framework spells
"remove the override".

---

## What this cannot do

* **It cannot translate.** Setting `zh-CN` on an app that only ships English resources changes
  nothing visible. Android falls back to the app's default resources.
* **Apps that pick their own language internally** (a language stored in the account/server, or
  their own in-app setting) will ignore the system locale. Some Chinese super-apps do this.
* **Apps that re-read the locale only at process start** need *Apply & Restart* — that is what
  the button is for.
* **Web content inside an app** (WebViews, server-rendered screens) usually follows the account or
  `Accept-Language`, not the per-app locale.
* **Force-stop may be refused** on some OEM builds. The locale is still written; you just have to
  close the app yourself. The UI says so when this happens.
* You can set separate languages for the original app and its clone on devices that expose Android clone profiles. Work profiles and other users are outside the scope of this app.
* Some heavily modified OEM ROMs may restrict shell permissions further than AOSP does. In that
  case the app reports the `SecurityException` instead of silently failing.

---

## Compatibility

Everything here goes through standard AOSP interfaces — the `"locale"` and `"activity"` system
services, `PackageManager`, and Shizuku. There is no per-OEM branching and no device model
allowlist. This design is intended to maximize compatibility across AOSP, Pixel, One UI, ColorOS,
OriginOS, and HyperOS. Where a vendor restricts something (most commonly force-stop), the app
surfaces the failure rather than working around it with device-specific hacks.

---

## Verification

### Clone-profile diagnostics

Clone discovery uses `IUserManager`'s standard `android.os.usertype.profile.CLONE` type and
user-aware `IPackageManager` enumeration over Shizuku; it does not assume a vendor-specific user
ID. Check the actual profile and package IDs on a device with:

```bash
adb shell pm list users
adb shell pm list packages --user <USER_ID>
```

Some ColorOS devices expose the clone as user `999`, so `adb shell pm list packages --user 999`
is an example diagnostic only—not a universal Android or ColorOS contract.

The privileged layer is verified against live Android system services rather than assumptions or
mocks. `app/src/debug/.../LocaleGatewayProbe.kt` runs the real `LocaleGateway` and `ProcessGateway`
classes as uid 2000 via `app_process`, straight against the live `LocaleManagerService` — no
Shizuku, no mocks:

> The probe changes the target’s language, resets it to System Default and force-stops the app. Use a test app that is safe to stop. First check that `adb shell cmd locale get-app-locales com.android.settings` returns an empty list (`[]`). If it has an override, choose another test package and check it before proceeding.

```
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
```

It exercises the reflection path *and* the raw-transaction path, and cross-checks every result
against `cmd locale get-app-locales`. On an API 37 emulator all nine checks pass, which confirms
the hard-coded transaction ids, the parcel layout and the `fromDelegate` argument are right.

Verified end-to-end on that emulator with Shizuku 13.6.0 actually running: state transitions
(not installed → permission needed → ready), the permission dialog, applying `zh-CN` to a
third-party app, force-stop-and-relaunch, and resetting back to System Default — each time
confirming the result with `cmd locale get-app-locales` rather than trusting the UI.

One caveat, stated plainly: the only Android version available here was API 37, so the API 33
three-argument `setApplicationLocales` branch is derived from the AOSP sources rather than executed.
The four-argument branch (API 34+) is the one that ran.

The fixed cross-OEM procedure and the current Pixel/AOSP, One UI, ColorOS, HyperOS, vivo OriginOS 6, and HONOR MagicOS 10 evidence
status are tracked in [`docs/OEM_SMOKE_TEST.md`](docs/OEM_SMOKE_TEST.md).

---

## Architecture

```
app/src/main/java/com/takeruf/perapplocale/
├── PerAppLocaleApp.kt          Application; lifts hidden-API restrictions, owns ShizukuRepository
├── MainActivity.kt             Single activity, Compose host, event plumbing
├── core/
│   ├── SystemBinder.kt         Service lookup + ShizukuBinderWrapper
│   ├── LocaleGateway.kt        get/setApplicationLocales — reflection + raw-transaction paths
│   └── ProcessGateway.kt       forceStopPackage via IActivityManager
├── shizuku/
│   ├── ShizukuState.kt         READY / PERMISSION_REQUIRED / NOT_RUNNING / NOT_INSTALLED
│   └── ShizukuRepository.kt    Binder + permission listeners exposed as a StateFlow
├── data/
│   ├── AppInfo.kt              One row
│   ├── AppRepository.kt        PackageManager queries
│   ├── LocaleOption.kt         Language tags and display names
│   ├── LocaleCatalog.kt        Language choices and search
│   ├── LocaleBackup.kt
│   ├── BackupJson.kt
│   └── SettingsStore.kt        DataStore: preferences + local mirror of assignments
├── ui/                         Compose · Material 3 Expressive
│   ├── MainScreen.kt
│   ├── LocaleSheet.kt
│   ├── BulkLocaleSheet.kt
│   ├── BackupScreen.kt
│   ├── BackupController.kt
│   ├── SetupScreen.kt
│   ├── HelpScreen.kt
│   ├── MainViewModel.kt
│   └── theme/Theme.kt          Dynamic color where available; light + dark
└── util/AppIcon.kt             Lazy, LRU-cached launcher icons
```

Unidirectional data flow: `MainViewModel` combines the Shizuku state, the package list and
DataStore preferences into one `MainUiState`; the UI is a pure function of it, and one-shot things
(snackbars, launching an app) travel over a separate event channel.

The system is the source of truth for locales — DataStore stores pending restores separately and keeps a mirror so the list can show
configured apps instantly before the (per-package) binder scan finishes.

---

## Building

```
git clone https://github.com/TakeruF/android-perapp-language-selector.git
cd android-perapp-language-selector
./gradlew assembleDebug
```

Requires JDK 17 and Android SDK 37. Open in Android Studio and it should just import.

### Release builds

`assembleRelease` signs the APK when a `keystore.properties` sits in the project root; without
it the build still succeeds and produces an unsigned APK.

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

The file and the keystore are both gitignored.

---

<a id="ui-languages"></a>

## Interface languages

| [English](store-assets/screenshots/en/list.png) `en` | [Bahasa Indonesia](store-assets/screenshots/id/list.png) `id` | [Français](store-assets/screenshots/fr/list.png) `fr` | [ไทย](store-assets/screenshots/th/list.png) `th` | [فارسی](store-assets/screenshots/fa/list.png) `fa` |
|---|---|---|---|---|
| [简体中文](store-assets/screenshots/zh-CN/list.png) `zh-CN` | [日本語](store-assets/screenshots/ja/list.png) `ja` | [Türkçe](store-assets/screenshots/tr/list.png) `tr` | [Українська](store-assets/screenshots/uk/list.png) `uk` | [Bahasa Melayu](store-assets/screenshots/ms/list.png) `ms` |
| [繁體中文](store-assets/screenshots/zh-TW/list.png) `zh-TW` | [Русский](store-assets/screenshots/ru/list.png) `ru` | [Tiếng Việt](store-assets/screenshots/vi/list.png) `vi` | [Polski](store-assets/screenshots/pl/list.png) `pl` | [Nederlands](store-assets/screenshots/nl/list.png) `nl` |
| [Español](store-assets/screenshots/es/list.png) `es` | [हिन्दी](store-assets/screenshots/hi/list.png) `hi` | [한국어](store-assets/screenshots/ko/list.png) `ko` | [Italiano](store-assets/screenshots/it/list.png) `it` | [اردو](store-assets/screenshots/ur/list.png) `ur` |
| [Português (Brasil)](store-assets/screenshots/pt-BR/list.png) `pt-BR` | [Deutsch](store-assets/screenshots/de/list.png) `de` | [العربية](store-assets/screenshots/ar/list.png) `ar` | [বাংলা](store-assets/screenshots/bn/list.png) `bn` | [Filipino](store-assets/screenshots/fil/list.png) `fil` |

---

## Feedback and contributions

Found a translation error? Please report it with the
[translation error issue template](https://github.com/TakeruF/android-perapp-language-selector/issues/new?template=translation-error.yml).
[Bug reports](https://github.com/TakeruF/android-perapp-language-selector/issues) and
[pull requests](https://github.com/TakeruF/android-perapp-language-selector/pulls) are also welcome.

---

## Acknowledgements

* **[VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector)** — prior art that
  demonstrated per-app locale control over Shizuku is feasible. It was consulted as a reference
  for the general approach; this project is an independent implementation written against the
  AOSP sources and the Shizuku API, and contains no code from it. (Should any code ever be
  incorporated, its Apache-2.0 attribution will be added here formally.)
* **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** and the Shizuku API.
* **[LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)**.

## License

Apache License 2.0 — see [LICENSE](LICENSE).
