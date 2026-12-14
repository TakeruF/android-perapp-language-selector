# Privacy Policy for Per-App Language

[简体中文](PRIVACY_POLICY.zh-CN.md)

Effective date: December 14, 2026

Per-App Language is developed by TakeruF. This policy explains how the app handles information.

## Information the app accesses

Per-App Language reads the list of applications installed on your Android device, including package names, app names, icons, current per-app locale settings, and official language-support declarations. This access is necessary so you can select any installed app, understand its declared language support, and view or change its language setting.

Android classifies the complete installed-app inventory as sensitive information. The app therefore uses `QUERY_ALL_PACKAGES` only for this visible, user-initiated core feature. A narrower package query cannot provide a picker for arbitrary installed apps because their package names are not known in advance.

The app also stores the following information locally on your device:

- display preferences, such as whether to show system apps, and whether you acknowledged the app visibility notice
- package names, Android profile identifiers and language tags for settings applied or restored through this app
- package names, clone status and language tags for pending restores

## How information is used

The app uses this information to display and filter apps, show declared language support and carry out the language changes, backups and restores you request. With your authorization, the app uses Shizuku on the same device to read and change other apps’ language settings. You can change Per-App Language’s own language without Shizuku.

## Data collection and sharing

Per-App Language has no Internet permission and does not itself send app data over the internet. The developer does not use the app to collect, sell, or share personal or device data. The app contains no advertising or analytics SDKs.

Shizuku is a separate application that you choose to install and authorize. Communication with Shizuku occurs locally on your device. You can review Shizuku's project and documentation at <https://shizuku.rikka.app/>.

## Manual JSON backups

When you choose to export, the app writes a plain-text JSON file containing configured package names, clone status and language tags to the location you select. With Shizuku disconnected, exports use the app’s local records, which can include previous settings for uninstalled apps. Your storage provider can read or sync that file. Delete exported copies separately, even after uninstalling the app.

When you import a file, you can review its contents before confirming. If Shizuku is disconnected, you can save the entries as pending without changing any languages. Connect Shizuku and confirm the restore to apply them. The app keeps entries locally until it verifies the changes. Missing apps, ambiguous matches and failed changes stay pending until you retry successfully, replace the entries or clear the pending list.

## Android backup and device transfer

Android may include the preferences listed above in its cloud backup or copy them to a new device during device-to-device transfer, depending on your device and Android backup settings. The full installed-app list read by Per-App Language is not saved in these preferences. Android and your backup provider handle backup and restore. TakeruF does not receive these backups. You can manage backups in your Android settings and through your backup provider.

## Data retention and deletion

The app does not store app data on developer-operated servers. Clearing app storage or uninstalling removes local preferences, including pending restores. Exported JSON files and existing system backups are managed separately. Android may restore saved preferences from a system backup. Choosing System Default for a target app resets its Android language override and removes the corresponding local assignment after a successful reset.

## Security

Access to Shizuku requires an explicit permission grant from you, which you can revoke in Shizuku at any time.

## Children

Per-App Language is intended for users aged 18 and over and is not directed to children.

## Changes to this policy

Material changes to this policy will be published in this repository with an updated effective date.

## Contact

For privacy questions or requests, email [support@takeruf.com](mailto:support@takeruf.com). If you open a [public GitHub issue](https://github.com/TakeruF/android-perapp-language-selector/issues), please leave out personal information.
