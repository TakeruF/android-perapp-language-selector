# OEM smoke-test matrix

Run this matrix on every supported OEM before a public release. A successful build or an AOSP-only
test is not evidence for another manufacturer's firmware.

## Fixed user flow

Use a normal launchable app that is safe to stop, record its original per-app locale, and then:

1. In Per-App Language, open **⋮ → Shizuku setup guide** and confirm that it shows **Connected**.
2. Read the target app's current locale.
3. Select a different declared language and tap **Apply & Restart**.
4. Confirm that the target app relaunches and displays the selected language.
5. Return to Per-App Language and confirm that the selected locale is still shown.
6. Restore the recorded language with **Apply**. Use **System Default** if there was no override. Verify the result.
7. Copy the diagnostics block from **Help → About** and attach it to the test result.

The debug probe checks both reflection and raw Binder calls against Android's command-line
result. It changes the target's language, resets it to System Default and force-stops the app.
Use a test app that is safe to stop. First run `adb shell cmd locale get-app-locales com.android.settings`
and confirm the result is empty (`[]`). If an override exists, choose another test package and
check it before continuing.

```sh
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
adb shell cmd locale get-app-locales com.android.settings
```

The final command must report an empty locale list. If you choose a different test app,
replace both occurrences of `com.android.settings` in the example.

## Evidence matrix

| Platform | Device / API | Read | Apply | Restart | Verify | Reset | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Google / AOSP | `sdk_gphone16k_arm64`, Android 17 / API 37 | Pass | Pass | Pass | Pass | Pass | 2026-08-26: Shizuku 13.6.0; debug probe 9/9; final locale `[]` |
| Samsung One UI | Galaxy S26 (`SM-S942U`), Android 16 / API 36 | Pass | Pass | Pass | Pass | Pass | 2026-09-01: all fixed-flow items passed |
| OPPO ColorOS | OPPO Find X9 Pro (China), `PLG110`, Android 16 / API 36 | Pass | Pass | Pass | Pass | Pass | 2026-08-30: ColorOS build `PLG110_16.0.10.501(CN01B110P02)`; Android security update 2026-08-01; fixed smoke-test flow verified on device |
| Xiaomi HyperOS | Xiaomi 14 Pro (China), HyperOS 3 | Pass | Pass | Pass | Pass | Pass | 2026-08-30: HyperOS `3.0.307.0.WNBCNXM`; fixed smoke-test flow verified on device |
| vivo OriginOS 6 | vivo X Fold3 Pro; API not recorded | — | — | — | — | — | Tested on device; recorded 2026-10-06 |
| HONOR MagicOS 10 | Model / API unknown (user report) | — | — | — | — | — | User-reported tested; recorded 2026-10-06 |

“—” means the individual fixed-flow result was not recorded.

Do not turn a pending row into “supported” based only on code review or another OEM's result.
