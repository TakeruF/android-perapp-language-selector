# Google Play publication copy and consistency checklist

This file is the canonical wording for the app's use of broad package visibility. Keep the Play
Console declaration, store listing, in-app Help, README, and Privacy Policy aligned with it.

## Published listing

- App: [Per-App Language on Google Play](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
- Package: `com.takeruf.perapplocale`
- Direct APK distribution continues through [GitHub Releases](https://github.com/TakeruF/android-perapp-language-selector/releases/latest) and [ShizuStore](https://shizustore.com/apps/android-perapp-language-selector), which links to the GitHub APKs.
- Both Google Play and direct APK distribution will continue to receive development and support.

Use this existing Play listing for future updates. The [localized copy](listings/), [screenshots](screenshots/) and [release notes](release-notes/1.1.0/) cover 25 interface languages and 26 Play listings, including both Spanish regions.

## Core-purpose statement for the store listing

Per-App Language lets users browse any app installed on their device, inspect its officially
declared languages and current Android per-app locale, and change that locale. Users can also apply changes in bulk, reset overrides or confirm a restore from a JSON backup.

The short description should make the same core purpose immediately clear:

> Browse any installed app and set its language with Shizuku.

## `QUERY_ALL_PACKAGES` Permissions Declaration

**Core functionality:** App search and interoperability with any installed application.

**Why broad visibility is required:** The app's primary user-facing screen is a picker containing
all installed applications. Package names are not known in advance, and users must be able to
select applications that expose no launcher activity or intent filter. Finite `<queries>` entries
or intent-based queries would omit valid targets and make the core feature unusable.

**How the data is used:** Package names, application labels, icons, current per-app locale settings,
and official `LocaleConfig` declarations support the picker, filters, language compatibility display,
user-requested changes and backup or restore of language settings.

**Data handling:** The app processes the installed-app list locally. The app has no Internet
permission and contains no advertising or analytics SDK. The developer does not receive or sell app inventory data.
The app uses the locally authorized Shizuku service to read and change other apps’ language settings.
An explicit export writes package names, clone status and language tags as plain-text JSON to
the location chosen by the user. The provider can read or sync the file.

## Reviewer evidence

- Video: `store-assets/query-all-packages-demo.mp4`
- The video should show the app opening, the installed-app access notice, the complete app list,
  selection of a third-party app, its declared languages, the locale picker, and the user-selected
  locale operation. It should also show the no-consent path if the declaration flow requests it.
- Reviewer instructions are maintained in `docs/PLAY_REVIEW.md` and explain how to install/start
  Shizuku and grant this app permission.

## Data safety consistency

- The app does not store the complete inventory. The developer does not receive exported backups.
- Display preferences, recorded languages and pending restores are stored in DataStore.
  Android backup and device transfer may include these records.
- Clearing app storage or uninstalling removes the local records. User-exported JSON files
  and system backups are managed separately.
- Privacy Policy source: `PRIVACY_POLICY.md`
- Privacy Policy URL: `https://takeruf.com/en/projects/per-app-language/privacy`

## Before each submission

- Confirm the permission is still necessary for the core picker and no narrower API can provide
  equivalent functionality.
- Update the Permissions Declaration if the use of installed-app information changes.
- Confirm the store description prominently describes browsing and changing any installed app.
- Check that the public privacy URL above and the static copy in `docs/privacy-policy.html` match
  `PRIVACY_POLICY.md`, including manual JSON backups, pending restores and the support address.
- Check the setup and help screenshots in the README and each store locale against the current build.
- Re-record reviewer evidence if the relevant UI or workflow changes materially.
