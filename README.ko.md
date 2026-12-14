# Per-App Language

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md) | 한국어 | [Español](README.es.md) | [Français](README.fr.md)

**[25개 언어 지원](#ui-languages)**

## 다운로드

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/ko_badge_web_generic.png" alt="Google Play에서 다운로드" height="60">](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
[<img src="https://raw.githubusercontent.com/machiav3lli/oandbackupx/main/badge_github.png" alt="Get it on GitHub" height="60">](https://github.com/TakeruF/android-perapp-language-selector/releases/latest)

[ShizuStore](https://shizustore.com/apps/android-perapp-language-selector)에서도 다운로드할 수 있으며, GitHub에 게시된 APK로 연결됩니다. Google Play 버전과 직접 다운로드하는 APK 버전 모두 지속적으로 개발하고 지원합니다.

<details>
<summary>1.0.4 이하 버전 사용자를 위한 안내</summary>

1.0.5에서 패키지 이름이 `dev.takeru.perapplocale`에서 `com.takeruf.perapplocale`로 변경되어 별도 앱으로 설치됩니다. 로컬 설정은 이전되지 않으며 Shizuku 권한을 다시 허용해야 합니다. 기존 앱별 언어는 Android에 유지되므로 **이전할 때 “모든 앱 언어 초기화”를 실행하지 마세요**.

현재 버전이 정상 작동하는지 확인한 뒤 이전 버전을 제거할 수 있습니다. 이름과 아이콘이 같으므로 제거 전에 버전을 확인하세요.

</details>

모든 릴리스는 같은 키로 서명되며 인증서 지문은 릴리스 노트에 공개됩니다. 개인정보 처리 내용은 [개인정보 처리방침](PRIVACY_POLICY.md)을 참고하세요.

---

## 앱 소개

앱 내부에 언어 설정이 없고 *설정 → 앱 → 앱 언어*에 표시되지 않는 앱에도 특정 **로캘** 을 강제로 적용하는 Android 유틸리티입니다.

기기 시스템 언어는 한국어로 유지하면서 WeChat과 Taobao는 중국어 간체(简体中文),
ChatGPT는 영어, Google 지도는 한국어로 각각 설정해 사용할 수 있습니다.

> **번역 앱이 아닙니다.**
> 앱에 전달되는 로캘만 변경합니다. 앱에 해당 언어 리소스가 없으면 화면은 바뀌지 않습니다. [지원하지 않는 기능](#지원하지-않는-기능)을 참고하세요.

이 앱은 [화면 표시 언어](app/src/main/res/xml/locales_config.xml) 25가지를 지원합니다. 목록에서는 같은 언어의 지역별 변형을 한데 묶습니다. 앱별 설정에서는 여전히 지역을 선택할 수 있으며, 선택 가능한 언어는 25개로 제한되지 않습니다.

---

## 개발 후원

Per-App Language가 도움이 되었다면 커피 한 잔으로 지속적인 개발을 응원해 주세요. 감사합니다!

[![GitHub Sponsors로 후원](https://img.shields.io/badge/GitHub-Sponsor-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/TakeruF)

**WeChat(위챗)** — WeChat에서 아래 코드를 스캔하여 후원할 수 있습니다. 이미지를 클릭하면 원본 크기로 볼 수 있습니다.

[<img src="docs/donations/wechat.png" alt="TakeruF의 WeChat 후원 코드" width="320">](docs/donations/wechat.png)

---

## 스크린샷

<table>
  <tr>
    <td align="center" width="20%"><img src="store-assets/screenshots/ko/list.png" alt="앱별 로캘 목록" width="100%"><br><sub><b>설치된 모든 앱</b><br>언어 또는 설정 여부로 필터링</sub></td>
    <td align="center" width="20%"><img src="store-assets/screenshots/ko/picker.png" alt="언어 선택기" width="100%"><br><sub><b>언어 선택</b><br>언어 이름 또는 BCP 47 태그로 검색</sub></td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/ko/backup.png" alt="백업 및 복원" width="100%"><br>
      <sub><b>백업 및 복원</b><br>새 기기로 설정 이전</sub>
    </td>
    <td align="center" width="20%"><img src="store-assets/screenshots/ko/setup.png" alt="Shizuku 설정 안내" width="100%"><br><sub><b>Shizuku 설정</b><br>4단계, 루팅과 컴퓨터 불필요</sub></td>
    <td align="center" width="20%"><img src="store-assets/screenshots/ko/help.png" alt="도움말 화면" width="100%"><br><sub><b>도움말</b><br>기능과 한계</sub></td>
  </tr>
</table>

---

## 실제 작동 방식

Android 13에는 **앱별 로캘** 기능이 추가되었습니다. 시스템은 패키지별 `LocaleList` 재정의를 저장하고 앱이 시작될 때 해당 `Configuration`에 적용합니다. 프레임워크가 구성을 직접 재정의하므로 앱이 이 기능을 별도로 채택하지 않아도 됩니다.

앱이 직접 지원해야 하는 부분은 *목록에 표시되는 것*뿐입니다. *설정 → 앱 → 앱 언어*에는 `locales_config.xml`(`android:localeConfig`)을 포함한 앱만 나타납니다. 이 파일이 없는 앱은 설정에 보이지 않아도 내부 재정의는 정상적으로 작동합니다.

이 앱은 설치된 모든 패키지에 같은 재정의를 직접 기록합니다.

---

## 요구 사항

| | |
|---|---|
| Android | 13(API 33) 이상 |
| 루팅 | 필요 없음 |
| [Shizuku](https://shizuku.rikka.app/) | 다른 앱의 언어 변경에 필요하며 루팅된 기기에서는 Sui도 사용 가능 |

### Android 13 이상이 필요한 이유

앱별 로캘은 Android 13에 추가된 플랫폼 기능입니다. `LocaleManager`, `"locale"` 시스템 서비스와 패키지별 `LocaleList` 저장소는 API 33 이전에 존재하지 않으며 Android 12 이하에서 대체할 방법도 없습니다.

### Shizuku가 필요한 이유

공개 API인 `LocaleManager.setApplicationLocales(LocaleList)`는 **호출한 패키지** 의 로캘만 변경합니다. 내부 시스템 서비스에는 패키지를 지정하는 다음 메서드가 있습니다.

```aidl
// frameworks/base/core/java/android/app/ILocaleManager.aidl
void setApplicationLocales(String packageName, int userId, in LocaleList locales);                          // API 33
void setApplicationLocales(String packageName, int userId, in LocaleList locales, boolean fromDelegate);    // API 34+
LocaleList getApplicationLocales(String packageName, int userId);
```

다른 앱에서 이 작업을 수행하려면 일반적으로 시스템 권한이 필요합니다. 무선 또는 USB 디버깅으로 시작한 Shizuku는 사용자의 허가를 받아 Android 셸을 통해 작업을 수행합니다. Per-App Language가 해당 시스템 권한을 직접 얻지는 않습니다.

* `android.permission.CHANGE_CONFIGURATION` — 로캘 쓰기
* `android.permission.READ_APP_SPECIFIC_LOCALES` — 로캘 읽기
* `android.permission.FORCE_STOP_PACKAGES` — *적용 후 다시 시작*

### 전체 앱 목록이 필요한 이유

핵심 기능은 패키지 이름을 미리 알 수 없는 **모든 설치된 앱** 을 선택하는 것입니다. Android의 제한된 패키지 쿼리로는 이 목록을 만들 수 없어 `QUERY_ALL_PACKAGES`를 선언합니다. 가져온 패키지 이름, 표시 이름, 아이콘, 로캘 설정과 공식 언어 선언은 기기 안에서 처리합니다. 인터넷 권한이 없으며 앱 목록을 공유하지 않습니다. [개인정보 처리방침](PRIVACY_POLICY.md)을 참고하세요.

### 백업 및 복원

이전 기기에서 Shizuku에 연결한 후 **⋮ → 백업 및 복원 → JSON으로 저장**을 선택하세요. 숨겨진 시스템 앱을 포함해 개별적으로 설정한 언어가 저장되며 대기 중인 항목은 제외됩니다. 파일에는 패키지 이름, 복제 여부, 언어 태그가 암호화되지 않은 상태로 저장됩니다. 저장 서비스가 파일을 동기화할 수 있으므로 신뢰할 수 있는 위치를 선택하세요.

새 기기의 같은 메뉴에서 JSON 파일을 선택하고 목록을 확인한 후 복원하세요. 목록에 있는 앱만 변경됩니다. 미설치 앱, 구별할 수 없는 복제 앱, 적용에 실패한 항목은 보류됩니다. 앱 설치나 복제를 마치면 **대기 목록 확인 및 재시도**를 선택하세요.

Shizuku에 연결되지 않은 경우 이 앱에 기록된 설정만 내보내므로 Android 설정에서 변경한 내용이 누락될 수 있습니다. 가져올 때 **대기 목록에 저장**을 선택하면 언어를 변경하지 않고 모두 보류합니다. Shizuku에 연결한 후 **대기 목록 확인 및 재시도**를 선택하고 확인하면 한 번에 적용됩니다.

---

## 설정

1. [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) 또는 [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest)에서 Shizuku를 설치하세요. 루팅된 기기에서는 Sui를 사용할 수도 있습니다.
2. 다음 방법 중 하나로 Shizuku를 시작하세요.
   - **기기에서** — Wi-Fi에 연결하고 개발자 옵션에서 무선 디버깅을 켜세요. 처음에는 Shizuku에서 페어링을 시작한 후 무선 디버깅에서 ‘페어링 코드로 기기 페어링’을 선택하세요. Shizuku 알림에 코드를 입력하고 Shizuku로 돌아가 ‘시작’을 누르세요.
   - **컴퓨터에서** — USB 디버깅을 켜고 연결한 컴퓨터를 허용하세요. 컴퓨터에서 Shizuku에 표시된 adb 명령을 실행하세요.
3. Per-App Language를 열고 최초 앱 목록 접근 안내에서 **계속**을 선택하세요. **권한 허용**을 누르고 Shizuku의 요청을 승인하세요.
4. 앱과 언어를 선택하고 **적용** 또는 **적용 후 다시 시작**을 누르세요.

> 기기를 다시 시작해도 Android는 언어 설정을 유지합니다. Shizuku가 실행 중이 아니면 다른 앱의 언어를 변경하기 전에 다시 시작하세요. [Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0)부터 Android 13 이상에서 신뢰할 수 있는 Wi-Fi에 연결할 때 자동으로 시작하는 옵션을 사용할 수 있습니다.

[Shizuku 문서](https://shizuku.rikka.app/guide/setup/)

---

## 로캘 변경이 적용되는 과정

```
Per-App Language (uid 10xxx)
        │  ServiceManager.getService("locale")      ← 원시 Binder, 아직 권한 없음
        ▼
  ShizukuBinderWrapper                              ← Parcel 중계
        │
        ▼
Shizuku server process (uid 2000 = com.android.shell)
        │  CHANGE_CONFIGURATION / READ_APP_SPECIFIC_LOCALES / FORCE_STOP_PACKAGES 보유
        ▼
LocaleManagerService  →  패키지별 LocaleList 재정의  →  다음 앱 시작 시 적용
```

앱은 서비스와 통신하는 두 가지 방식을 구현하며 자동으로 대체 경로를 사용합니다.

1. **`ILocaleManager$Stub.asInterface` 리플렉션** (기본). 기기의 메서드를 검사해 API 33 → 34 시그니처 변경(`fromDelegate`)과 OEM 변경에 대응합니다.
2. **직접 구현한 `Parcel` 트랜잭션** (대체). 숨겨진 API 리플렉션이 차단될 때 사용합니다. 숨겨진 클래스는 필요 없지만 API 33 이후 유지된 AIDL 선언 순서의 트랜잭션 ID를 사용합니다.

**적용** 은 로캘만 씁니다. **적용 후 다시 시작** 은 `IActivityManager.forceStopPackage()`를 호출하고 앱을 다시 엽니다. 많은 앱이 시작 시 문자열을 캐시하고 실행 중 구성 변경을 무시하기 때문입니다.

**시스템 기본값** 을 선택하면 빈 `LocaleList`를 보내 재정의를 제거합니다.

---

## 지원하지 않는 기능

* **번역할 수 없습니다.** 영어 리소스만 있는 앱에 `zh-CN`을 설정해도 화면은 바뀌지 않으며 Android는 앱의 기본 리소스로 대체합니다.
* **자체적으로 언어를 선택하는 앱** 은 시스템 로캘을 무시할 수 있습니다. 언어를 계정, 서버 또는 앱 내부 설정에 저장하는 일부 중국 슈퍼앱이 해당합니다.
* **프로세스 시작 시에만 로캘을 읽는 앱** 에는 *적용 후 다시 시작*이 필요합니다.
* **앱 내부 웹 콘텐츠** (WebView, 서버 렌더링 화면)는 일반적으로 앱별 로캘이 아니라 계정 또는 `Accept-Language`를 따릅니다.
* 일부 OEM 시스템에서는 **강제 종료가 거부될 수 있습니다.** 로캘은 기록되므로 앱을 직접 닫으면 되며 UI에서 이를 안내합니다.
* Android 복제 프로필을 지원하는 기기에서는 원본 앱과 복제 앱에 서로 다른 언어를 설정할 수 있습니다. 업무 프로필과 다른 사용자의 앱은 지원하지 않습니다.
* 크게 수정된 일부 OEM ROM은 AOSP보다 shell 권한을 더 제한할 수 있습니다. 이 경우 앱은 조용히 실패하지 않고 `SecurityException`을 표시합니다.

---

## 호환성

모든 기능은 표준 AOSP 인터페이스인 `"locale"` 및 `"activity"` 시스템 서비스, `PackageManager`, Shizuku를 사용합니다. OEM별 분기나 기기 허용 목록이 없으므로 AOSP, Pixel, One UI, ColorOS, OriginOS, HyperOS에서 같은 방식으로 작동합니다. 제조사가 기능을 제한하면(주로 강제 종료) 기기별 우회 대신 오류를 표시합니다.

---

## 검증

특권 계층의 동작은 단순한 추측이나 모의 구현(mock)에 의존하지 않고 실제 Android 환경에서
엄격히 검증했습니다. `app/src/debug/.../LocaleGatewayProbe.kt`는 실제 `LocaleGateway`와
`ProcessGateway`를 uid 2000의 `app_process`로 실행해 Shizuku나 mock 없이 기기의
`LocaleManagerService`에 직접 연결합니다.

> 프로브는 대상 앱의 언어를 변경한 뒤 시스템 기본값으로 재설정하고 앱을 강제 종료합니다. 종료해도 안전한 테스트 앱을 사용하세요. 먼저 `adb shell cmd locale get-app-locales com.android.settings` 결과가 빈 목록(`[]`)인지 확인하세요. 언어가 설정되어 있다면 다른 테스트 패키지로 바꿔 다시 확인하세요.

```
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
```

리플렉션 경로와 원시 트랜잭션 경로를 모두 실행하고 `cmd locale get-app-locales`와 결과를 대조했습니다. API 37 에뮬레이터에서 9개 검사가 통과하여 트랜잭션 ID, Parcel 레이아웃과 `fromDelegate` 인수를 확인했습니다.

같은 에뮬레이터에서 실제 Shizuku 13.6.0으로 상태 변화(미설치 → 권한 필요 → 준비됨), 권한 대화상자, 타사 앱에 `zh-CN` 적용, 강제 종료 및 재실행, 시스템 기본값 복원을 엔드투엔드로 검증했습니다. 각 결과는 UI가 아닌 `cmd locale get-app-locales`로 확인했습니다.

단, 사용할 수 있었던 Android 버전은 API 37뿐이므로 API 33의 인수 3개 `setApplicationLocales` 분기는 AOSP 소스에 근거하며 실제 실행되지는 않았습니다. 실행된 것은 API 34 이상의 인수 4개 분기입니다.

고정된 OEM 교차 테스트 절차와 Pixel/AOSP, One UI, ColorOS, HyperOS, vivo OriginOS 6, HONOR MagicOS 10의 현재 검증 상태는
[`docs/OEM_SMOKE_TEST.md`](docs/OEM_SMOKE_TEST.md)에서 관리합니다.

---

## 구조

```
app/src/main/java/com/takeruf/perapplocale/
├── PerAppLocaleApp.kt          Application; 숨겨진 API 제한 해제, ShizukuRepository 소유
├── MainActivity.kt             단일 Activity, Compose 호스트, 이벤트 연결
├── core/
│   ├── SystemBinder.kt         서비스 조회 + ShizukuBinderWrapper
│   ├── LocaleGateway.kt        get/setApplicationLocales — 리플렉션 + 원시 트랜잭션
│   └── ProcessGateway.kt       IActivityManager를 통한 forceStopPackage
├── shizuku/
│   ├── ShizukuState.kt         READY / PERMISSION_REQUIRED / NOT_RUNNING / NOT_INSTALLED
│   └── ShizukuRepository.kt    Binder + 권한 리스너를 StateFlow로 노출
├── data/
│   ├── AppInfo.kt              목록의 한 행
│   ├── AppRepository.kt        PackageManager 조회
│   ├── LocaleOption.kt         언어 태그 및 표시 이름
│   ├── LocaleCatalog.kt        언어 목록 및 검색
│   ├── LocaleBackup.kt
│   ├── BackupJson.kt
│   └── SettingsStore.kt        DataStore 환경설정 + 할당 내역의 로컬 미러
├── ui/                         Compose · Material 3 Expressive
│   ├── MainScreen.kt
│   ├── LocaleSheet.kt
│   ├── BulkLocaleSheet.kt
│   ├── BackupScreen.kt
│   ├── BackupController.kt
│   ├── SetupScreen.kt
│   ├── HelpScreen.kt
│   ├── MainViewModel.kt
│   └── theme/Theme.kt          동적 색상, 라이트/다크 테마
└── util/AppIcon.kt             지연 로딩, LRU 캐시 앱 아이콘
```

`MainViewModel`은 Shizuku 상태, 패키지 목록과 DataStore 설정을 하나의 `MainUiState`로 결합합니다. UI는 이 상태의 순수 함수이며 스낵바와 앱 실행 같은 일회성 이벤트는 별도 채널로 전달됩니다.

로캘의 기준은 시스템입니다. DataStore는 복원 대기 목록과 Binder 검색이 끝나기 전 설정된 앱을 표시하기 위한 사본을 따로 보관합니다.

---

## 빌드

```
git clone https://github.com/TakeruF/android-perapp-language-selector.git
cd android-perapp-language-selector
./gradlew assembleDebug
```

JDK 17과 Android SDK 37이 필요합니다. Android Studio에서 열면 바로 가져올 수 있습니다.

### 릴리스 빌드

프로젝트 루트에 `keystore.properties`가 있으면 `assembleRelease`가 APK에 서명합니다. 파일이 없어도 빌드는 성공하며 서명되지 않은 APK를 생성합니다.

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

이 파일과 키 저장소는 모두 Git에서 제외됩니다.

---

<a id="ui-languages"></a>

## 앱 표시 언어

| [English](store-assets/screenshots/en/list.png) `en` | [Bahasa Indonesia](store-assets/screenshots/id/list.png) `id` | [Français](store-assets/screenshots/fr/list.png) `fr` | [ไทย](store-assets/screenshots/th/list.png) `th` | [فارسی](store-assets/screenshots/fa/list.png) `fa` |
|---|---|---|---|---|
| [简体中文](store-assets/screenshots/zh-CN/list.png) `zh-CN` | [日本語](store-assets/screenshots/ja/list.png) `ja` | [Türkçe](store-assets/screenshots/tr/list.png) `tr` | [Українська](store-assets/screenshots/uk/list.png) `uk` | [Bahasa Melayu](store-assets/screenshots/ms/list.png) `ms` |
| [繁體中文](store-assets/screenshots/zh-TW/list.png) `zh-TW` | [Русский](store-assets/screenshots/ru/list.png) `ru` | [Tiếng Việt](store-assets/screenshots/vi/list.png) `vi` | [Polski](store-assets/screenshots/pl/list.png) `pl` | [Nederlands](store-assets/screenshots/nl/list.png) `nl` |
| [Español](store-assets/screenshots/es/list.png) `es` | [हिन्दी](store-assets/screenshots/hi/list.png) `hi` | [한국어](store-assets/screenshots/ko/list.png) `ko` | [Italiano](store-assets/screenshots/it/list.png) `it` | [اردو](store-assets/screenshots/ur/list.png) `ur` |
| [Português (Brasil)](store-assets/screenshots/pt-BR/list.png) `pt-BR` | [Deutsch](store-assets/screenshots/de/list.png) `de` | [العربية](store-assets/screenshots/ar/list.png) `ar` | [বাংলা](store-assets/screenshots/bn/list.png) `bn` | [Filipino](store-assets/screenshots/fil/list.png) `fil` |

---

## 피드백 및 기여

번역 오류를 발견하면 [번역 오류 Issue 템플릿](https://github.com/TakeruF/android-perapp-language-selector/issues/new?template=translation-error.yml)을 사용해 제보해 주세요.
[버그 제보](https://github.com/TakeruF/android-perapp-language-selector/issues)와
[Pull Request](https://github.com/TakeruF/android-perapp-language-selector/pulls)도 환영합니다.

---

## 감사의 말

* **[VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector)** — Shizuku를 통한 앱별 로캘 제어가 가능함을 보여 준 선행 프로젝트입니다. 일반적인 접근 방식만 참고했으며 이 프로젝트는 AOSP 소스와 Shizuku API를 기반으로 독립 구현되었고 해당 코드를 포함하지 않습니다. 향후 코드를 포함한다면 Apache-2.0 저작자 표시를 정식으로 추가합니다.
* **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** 및 Shizuku API.
* **[LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)** .

## 라이선스

Apache License 2.0 — [LICENSE](LICENSE)를 참고하세요.
