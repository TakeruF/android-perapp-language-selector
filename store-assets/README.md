# Google Play store assets

This directory contains the source and exported assets used for the Google Play listing.

Published app: [Per-App Language on Google Play](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale).
See [publication notes](PLAY_PUBLICATION_NOTES.md) for listing copy and the update checklist.

- `app-icon-source.png`: source artwork for the app icon
- `app-icon-512.png`: 512 x 512 store icon
- `app-icon-monochrome-source.png`: measured monochrome mask for Android themed icons
- `feature-graphic.svg` / `feature-graphic-1024x500.png`: 1024 x 500 feature graphic
- [screenshots/](screenshots/) holds the 125 original 1080 × 1920 captures for 1.1.0, grouped by interface language. Use list, picker, backup, setup, help in that order. Both Spanish listings use the same images.
- [release-notes/1.1.0/](release-notes/1.1.0/) contains the six approved changes in all 26 Play locales.
- `phone-*.png` and the older phone captures under `localized/` are historical assets.
- `query-all-packages-demo.mp4`: 24-second reviewer video for the `QUERY_ALL_PACKAGES` declaration
- `review-video/*.svg`: editable caption panels used to build the reviewer video
- `../docs/privacy-policy.html`: static GitHub Pages copy of the privacy policy

The phone screenshots are captures of the real app UI and were not generated with AI. The current
app icon and feature graphic were created or edited with AI assistance and are labeled accordingly
in Google Play Console. The app icon uses the supplied generated artwork in `app-icon-source.png`.

## Localized store materials

[Listing text](listings/) contains the localized copy for 1.1.0. The seven existing listings retain their original text in Play Console. The new listings use the translated files here.
These files do not change the published listing. Each Play locale has a title, a short
description and a full description. The product name stays **Per-App Language** across
languages. Spanish has both Spain and Latin America listings. The two Chinese listings
target Simplified and Traditional Chinese separately. Portuguese targets Brazil.

Run `python3 store-assets/validate_localizations.py` from the repository root to compare the
[UI language declarations](../app/src/main/res/xml/locales_config.xml) with the localized
resources and check Play copy lengths. Google Play uses its own
[listing locale codes](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en).
The interface translation list is independent of the regional choices in the target app picker.
Existing localized graphics are in [localized/](localized/).
