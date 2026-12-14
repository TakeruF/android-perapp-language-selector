# Google Play reviewer instructions

Per-App Language is [published on Google Play](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale).
This document maintains the reviewer instructions and the source wording for Play Console App
content and Permissions Declaration entries used in future updates.

## App access

No sign-in is required. Changing other apps’ languages requires a running Shizuku service and explicit authorization. You can change Per-App Language’s own language without Shizuku.

Reviewer steps:

1. Install and open Per-App Language.
2. On first launch, read the installed-app access notice and choose **Continue**. Choosing **Not now** leaves the installed-app inventory unread and the list empty.
3. Install Shizuku from [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) or [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest). On Wi-Fi, enable Wireless debugging, pair using the Shizuku notification and tap **Start** in Shizuku. Alternatively, enable USB debugging, authorize the computer and run the adb command shown in Shizuku. Rooted devices can also use Sui.
4. Return to Per-App Language, tap **Grant permission** and approve the Shizuku request. Verify **Connected** in **⋮ → Shizuku setup guide**.
5. Select a third-party test app, note its original language, choose a language such as English (`en-US`) or Simplified Chinese (`zh-CN`), and choose **Apply**.
6. Reopen the target app to observe the system per-app locale. **Apply & Restart** also requests a force-stop and relaunch where the device permits it.
7. Restore the original language and tap **Apply**. Choose **System Default** if there was no override.

With Shizuku disconnected, you can still browse the list after consent and open **⋮ → Backup & restore**. **Save JSON** uses only local language records, which may be out of date. **Choose JSON file** lets you preview a backup and **Save as pending** without changing any languages. After connecting, choose **Review pending apps** and confirm **Restore** to apply the settings.

## QUERY_ALL_PACKAGES declaration

**Core functionality:** app search and interoperability with any installed application.

**Why it is required:** the primary screen is a user-facing picker for any installed package. Package names are not known in advance, and valid targets may have no launcher activity or intent filter. Finite `<queries>` declarations or intent-based queries cannot provide the same picker and would make the core feature incomplete.

**Data used:** package names, labels, icons, current per-app locale settings, and official `LocaleConfig` declarations support the picker, filters, language compatibility display, user-requested changes and backup or restore of language settings.

**Data handling:** the app processes the inventory locally. It uses the authorized Shizuku service on the device to read and change other apps’ language settings. It stores language records and pending restores locally. An explicit export writes package names, clone status and language tags as plain-text JSON to the user-selected storage provider.

## Prominent disclosure

The first-run access notice explains what installed-app information is read, why the list is required, that the app has no Internet permission, and that a user-selected provider may sync exported backups. The user must choose **Continue** before the app reads the installed-app inventory. **Not now** and back/dismiss leave the inventory unread.

## Data safety

- The developer does not receive or sell app inventory or language data.
- The installed-app list is processed locally. Android may back up local settings and pending restores. A user-selected storage provider can read and sync explicitly exported JSON files.
- There is no account creation, advertising SDK, analytics SDK, or Internet permission.
- Clearing storage or uninstalling removes local preferences. Exported files and Android backups are managed separately.

## Privacy policy

Use the publicly accessible, non-geofenced URL below in Play Console and keep it synchronized with the repository policy:

<https://takeruf.com/en/projects/per-app-language/privacy>

The same URL is linked from the in-app Help screen.

## Technical review notes

- Package: `com.takeruf.perapplocale`
- Minimum Android version: Android 13 / API 33
- Target API: 36
- Release version in this checkout: `1.1.0` / version code `11`
- The release artifact uses Shizuku for the user-authorized system-service call; it does not install, update, or modify other APKs.
- Locale writes follow a user action, including bulk changes, resets and confirmed restores. There is no background locale scanning or remote command path.
- Hidden API exemptions are limited to the specific framework classes required for Shizuku's service lookup and the locale, activity, package, user, and profile calls; the app does not exempt all hidden APIs.
