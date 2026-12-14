# Per-App Language

[English](README.md) | [简体中文](README.zh-CN.md) | 日本語 | [한국어](README.ko.md) | [Español](README.es.md) | [Français](README.fr.md)

**[25言語に対応](#ui-languages)**

## ダウンロード

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/ja_badge_web_generic.png" alt="Google Play で手に入れよう" height="60">](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
[<img src="https://raw.githubusercontent.com/machiav3lli/oandbackupx/main/badge_github.png" alt="Get it on GitHub" height="60">](https://github.com/TakeruF/android-perapp-language-selector/releases/latest)

[ShizuStore（シズクストア）](https://shizustore.com/apps/android-perapp-language-selector)からもダウンロードできます。シズクストアでは GitHub で公開している APK を案内しています。Google Play 版と APK 版の両方を継続して開発・サポートします。

<details>
<summary>1.0.4 以前をお使いの方への注意</summary>

1.0.5 でパッケージ名が `dev.takeru.perapplocale` から `com.takeruf.perapplocale` に変わったため、別アプリとしてインストールされます。アプリ内の設定は引き継がれず、Shizuku の権限を再度許可する必要があります。設定済みのアプリごとの言語は Android に保持されるため、**移行時に「すべてのアプリ言語をリセット」を実行しないでください**。

旧版は現行版の動作を確認してからアンインストールできます。名前とアイコンが同じなので、削除前にバージョンを確認してください。

</details>

すべてのリリースは同じ鍵で署名され、証明書のフィンガープリントはリリースノートに掲載されます。
プライバシーについては[プライバシーポリシー](PRIVACY_POLICY.md)を参照してください。

---

## 概要

アプリごとに特定の**ロケール** を強制適用する Android ユーティリティです。アプリ内に言語設定がなく、
「設定 → アプリ → アプリの言語」に表示されないアプリにも対応しています。

端末自体は日本語のまま、WeChat と淘宝は简体中文、ChatGPT は英語、Google マップは日本語、
というように使い分けられます。

> **翻訳ツールではありません。**
> アプリから「見える」ロケールを変更します。アプリにその言語のリソースが含まれていなければ、
> 表示は何も変わりません。詳しくは[できないこと](#できないこと)を参照してください。

本アプリの[表示言語](app/src/main/res/xml/locales_config.xml)は25言語です。アプリ一覧では地域を問わず言語単位で絞り込めます。たとえば、英語のタブには米国英語と英国英語の両方が入ります。各アプリの設定では引き続き地域を選べ、指定できる言語はこの25言語に限られません。

---

## 開発を支援

Per-App Language が役に立ったら、コーヒー1杯分のご支援で継続的な開発を応援していただけるとうれしいです。

[![GitHub Sponsors で支援](https://img.shields.io/badge/GitHub-Sponsor-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/TakeruF)

**WeChat（微信）** — WeChat でコードをスキャンすると支援できます。画像をクリックすると原寸で開きます。

[<img src="docs/donations/wechat.png" alt="TakeruF の WeChat 支援コード（赞赏码）" width="320">](docs/donations/wechat.png)

---

## スクリーンショット

<table>
  <tr>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/ja/list.png" alt="アプリごとのロケールを表示するアプリ一覧" width="100%"><br>
      <sub><b>インストール済みの全アプリ</b><br>設定の有無や言語で絞り込み</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/ja/picker.png" alt="言語選択画面" width="100%"><br>
      <sub><b>言語を選択</b><br>言語名や BCP 47 タグで候補を検索</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/ja/backup.png" alt="バックアップと復元" width="100%"><br>
      <sub><b>バックアップと復元</b><br>新しい端末に設定を引き継ぐ</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/ja/setup.png" alt="Shizuku セットアップガイド" width="100%"><br>
      <sub><b>Shizuku のセットアップ</b><br>4 ステップ、root もパソコンも不要です</sub>
    </td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/ja/help.png" alt="ヘルプ画面" width="100%"><br>
      <sub><b>ヘルプ</b><br>できることと、その限界を説明します</sub>
    </td>
  </tr>
</table>

---

## 実際の動作

Android 13 では**アプリごとのロケール** が導入されました。システムはパッケージごとに
`LocaleList` の上書き設定を保持し、アプリの起動時にその `Configuration` へ適用します。
この動作にアプリ側の対応は必要ありません。フレームワークがアプリの対応状況にかかわらず設定を
上書きします。

アプリ側の対応が必要なのは、システム設定に**表示されること** だけです。
「設定 → アプリ → アプリの言語」には `locales_config.xml`（`android:localeConfig`）を
同梱したアプリしか表示されません。このファイルがないアプリは設定画面には現れませんが、
基盤となるロケールの上書き機能自体は問題なく動作します。

このアプリは、任意のインストール済みパッケージに同じ上書き設定を直接書き込みます。

---

## 必要環境

| | |
|---|---|
| Android | 13（API 33）以降 |
| Root | 不要 |
| [Shizuku](https://shizuku.rikka.app/) | 他のアプリの言語変更に必要（root 化端末では Sui も利用可能） |

### Android 13 以降が必要な理由

アプリごとのロケールは Android 13 で追加されたプラットフォーム機能です。API 33 より前には
`LocaleManager`、`"locale"` システムサービス、パッケージ単位の `LocaleList` ストアが
存在せず、Android 12 以前で代替できる同等の仕組みもありません。

### Shizuku が必要な理由

公開 API の `LocaleManager.setApplicationLocales(LocaleList)` が書き込めるのは、
**呼び出し元自身** のパッケージのロケールだけです。その背後のシステムサービスには、
パッケージを指定できる次の API があります。

```aidl
// frameworks/base/core/java/android/app/ILocaleManager.aidl
void setApplicationLocales(String packageName, int userId, in LocaleList locales);                          // API 33
void setApplicationLocales(String packageName, int userId, in LocaleList locales, boolean fromDelegate);    // API 34+
LocaleList getApplicationLocales(String packageName, int userId);
```

他のアプリに対するこれらの操作には通常、システム権限が必要です。ワイヤレス デバッグや USB デバッグで起動した Shizuku は、ユーザーの許可を受けて Android の shell 経由で操作を代行します。Per-App Language 自体にこれらのシステム権限は付与されません。

* `android.permission.CHANGE_CONFIGURATION` — ロケールの書き込み
* `android.permission.READ_APP_SPECIFIC_LOCALES` — ロケールの読み取り
* `android.permission.FORCE_STOP_PACKAGES` — 「適用して再起動」で使用

### 完全なアプリ一覧が必要な理由

コア機能は、パッケージ名を事前に知ることのできない**任意のインストール済みアプリ** を選ぶことです。
対象を限定したパッケージ照会ではこの一覧を作れないため、`QUERY_ALL_PACKAGES` を宣言しています。
取得したパッケージ名、表示名、アイコン、ロケール設定、公式の対応言語宣言は端末内で処理します。
インターネット権限はなく、アプリ一覧を共有しません。詳しくは[プライバシーポリシー](PRIVACY_POLICY.md)を参照してください。

### バックアップと復元

Shizuku 接続時は、旧端末の **⋮ → バックアップと復元 → JSON で保存** で、非表示のシステムアプリを含む現在の個別設定を保存できます。復元保留中の設定は含みません。ファイルにはパッケージ名、クローンの区別、言語タグが平文で入ります。保存先のサービスが同期することもあるため、信頼できる場所を選んでください。

新端末で同じメニューから JSON ファイルを選び、対象を確認して復元します。一覧にないアプリの言語は変わりません。未インストールのアプリや、クローンを特定できない場合、適用に失敗した場合は保留されます。アプリのインストールやクローンの作成後に **保留分を確認して再試行** を選んでください。

Shizuku 未接続時は、このアプリに記録された設定だけを書き出します。Android の設定画面での変更は反映されない場合があります。読み込み時は **保留リストに保存** を選ぶと、言語を変更せずに全件を保留できます。接続後に **保留分を確認して再試行** から一括適用してください。

---

## セットアップ

1. [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) または [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest) から Shizuku をインストールします。root 化端末では Sui も利用できます。
2. 次の**いずれか一方**の方法で Shizuku を起動します。
   - **端末のみ** — Wi-Fi に接続し、開発者向けオプションで「ワイヤレス デバッグ」をオンにします。初回は Shizuku でペア設定を開始し、「ワイヤレス デバッグ」で「ペア設定コードによるデバイスのペア設定」を選びます。表示されたコードを Shizuku の通知に入力し、Shizuku に戻って「開始」をタップします。
   - **パソコンを使う場合** — USB デバッグをオンにし、接続したパソコンを許可します。Shizuku に表示される adb コマンドを、そのパソコンで実行します。
3. Per-App Language を開き、初回のアプリ一覧へのアクセス案内で「続ける」を選びます。「権限を許可」をタップし、Shizuku の確認画面で許可します。
4. 対象アプリと言語を選び、「適用」または「適用して再起動」をタップします。

> 端末を再起動しても、設定済みの言語は Android に保持されます。Shizuku が停止している場合は、他のアプリの言語を変更する前に起動してください。[Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0) では、Android 13 以降で信頼済みの Wi-Fi に接続したときに自動起動する機能が追加されました。

[Shizuku ドキュメント](https://shizuku.rikka.app/guide/setup/)

---

## ロケール変更が適用される仕組み

```
Per-App Language (uid 10xxx)
        │  ServiceManager.getService("locale")      ← raw Binder、この時点では権限なし
        ▼
  ShizukuBinderWrapper                              ← Parcel の送信先を変更
        │
        ▼
Shizuku サーバープロセス (uid 2000 = com.android.shell)
        │  CHANGE_CONFIGURATION / READ_APP_SPECIFIC_LOCALES / FORCE_STOP_PACKAGES を保有
        ▼
LocaleManagerService  →  パッケージ単位の LocaleList 上書き  →  次回のアプリ起動時に適用
```

このアプリはサービスと通信する方法を 2 つ実装し、自動的にフォールバックします。

1. **`ILocaleManager$Stub.asInterface` のリフレクション** （優先）。端末上で見つかった
   メソッドを調べるため、API 33 → 34 のシグネチャ変更（`fromDelegate`）や OEM 独自の
   調整に自動で対応します。
2. **手書きの `Parcel` トランザクション** （フォールバック）。hidden API のリフレクションが
   ブロックされた場合に使います。hidden クラスが一切不要になる代わりに、トランザクション ID を
   ハードコードします。ただし、その AIDL 宣言順は API 33 以降変わっていません。

**適用** はロケールの書き込みだけを行います。**適用して再起動** はさらに
`IActivityManager.forceStopPackage()` を呼び出してアプリを再起動します。ロケール変更は
実行中のアプリには構成変更として通知されますが、多くのアプリは起動時に文字列をキャッシュし、
その通知を無視するためです。

**システムのデフォルト** を選ぶと、空の `LocaleList` が送られます。これはフレームワークにおける
「上書き設定を削除」の表現です。

---

## できないこと

* **翻訳はできません。** 英語リソースしか含まないアプリに `zh-CN` を設定しても、
  表示は何も変わりません。Android はアプリのデフォルトリソースにフォールバックします。
* **独自に言語を選ぶアプリ** （言語をアカウントやサーバーに保存するもの、独自のアプリ内設定を
  持つもの）は、システムのロケールを無視します。一部の中国系スーパーアプリが該当します。
* **プロセス起動時にしかロケールを読み直さないアプリ** では「適用して再起動」が必要です。
  このボタンはそのためにあります。
* **アプリ内の Web コンテンツ** （WebView やサーバー側でレンダリングされた画面）は通常、
  アプリごとのロケールではなく、アカウント設定や `Accept-Language` に従います。
* **一部の OEM ビルドでは強制停止が拒否される場合があります。** ロケール自体は書き込まれるので、
  アプリを手動で閉じれば適用できます。この場合は UI にその旨が表示されます。
* Android のクローンプロファイルに対応した端末では、元のアプリとクローンに別々の言語を設定できます。仕事用プロファイルやほかのユーザーのアプリは対象外です。
* 大幅に変更された OEM ROM では、shell 権限がさらに制限されている場合があります。その場合、
  アプリは黙って失敗せず、`SecurityException` を表示します。

---

## 互換性

すべての処理は標準の AOSP インターフェース、すなわち `"locale"` と `"activity"` の
システムサービス、`PackageManager`、Shizuku を通して行います。OEM ごとの分岐や
端末モデルの許可リストはありません。そのため、AOSP、Pixel、One UI、ColorOS、OriginOS、
HyperOS などで動作することが期待できます。ベンダーが何らかの操作（特に強制停止）を制限している
場合、端末固有の回避策は使わず、エラーをそのまま表示します。

---

## 検証

特権レイヤーの動作は、推測ではなく実際の Android 環境で検証しています。
`app/src/debug/.../LocaleGatewayProbe.kt` は
実際の `LocaleGateway` と `ProcessGateway` クラスを `app_process` により uid 2000 で
実行し、端末上の `LocaleManagerService` に直接接続します。Shizuku もモックも使いません。

> プローブは対象アプリの言語を変更し、システムのデフォルトに戻してからアプリを強制停止します。停止しても問題ないテスト用アプリを使ってください。実行前に `adb shell cmd locale get-app-locales com.android.settings` の結果が空のリスト（`[]`）であることを確認します。言語が設定されている場合は別のテスト用パッケージに変更し、同様に確認してください。

```
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
```

リフレクション経路と raw トランザクション経路の両方を実行し、すべての結果を
`cmd locale get-app-locales` と照合します。API 37 エミュレーターでは 9 項目すべてに合格し、
ハードコードしたトランザクション ID、Parcel のレイアウト、`fromDelegate` 引数が正しいことを
確認しました。

同じエミュレーター上で Shizuku 13.6.0 を実際に起動したエンドツーエンド検証も行っています。
状態遷移（未インストール → 権限が必要 → 準備完了）、権限ダイアログ、サードパーティ製アプリへの
`zh-CN` の適用、強制停止と再起動、システムのデフォルトへのリセットを確認しました。
各段階で UI の表示だけを信用せず、`cmd locale get-app-locales` で結果を確認しています。

ただし、検証環境で利用できた Android バージョンは API 37 だけです。そのため、API 33 の
3 引数版 `setApplicationLocales` 分岐は AOSP ソースを基に実装しており、実機では未実行です。
実行されたのは API 34 以降の 4 引数版です。

固定の OEM 横断手順と、Pixel/AOSP、One UI、ColorOS、HyperOS、vivo OriginOS 6、HONOR MagicOS 10 の現在の検証状況は
[`docs/OEM_SMOKE_TEST.md`](docs/OEM_SMOKE_TEST.md) で管理しています。

---

## アーキテクチャ

```
app/src/main/java/com/takeruf/perapplocale/
├── PerAppLocaleApp.kt          Application。hidden API 制限を解除し、ShizukuRepository を所有
├── MainActivity.kt             単一 Activity、Compose のホスト、イベントの橋渡し
├── core/
│   ├── SystemBinder.kt         サービス検索 + ShizukuBinderWrapper
│   ├── LocaleGateway.kt        get/setApplicationLocales — リフレクション + raw トランザクション
│   └── ProcessGateway.kt       IActivityManager 経由の forceStopPackage
├── shizuku/
│   ├── ShizukuState.kt         READY / PERMISSION_REQUIRED / NOT_RUNNING / NOT_INSTALLED
│   └── ShizukuRepository.kt    Binder + 権限リスナーを StateFlow として公開
├── data/
│   ├── AppInfo.kt              一覧の 1 行分
│   ├── AppRepository.kt        PackageManager クエリ
│   ├── LocaleOption.kt         言語タグと表示名
│   ├── LocaleCatalog.kt        言語候補と検索
│   ├── LocaleBackup.kt
│   ├── BackupJson.kt
│   └── SettingsStore.kt        DataStore：設定 + ロケール割り当てのローカルミラー
├── ui/                         Compose · Material 3 Expressive
│   ├── MainScreen.kt
│   ├── LocaleSheet.kt
│   ├── BulkLocaleSheet.kt
│   ├── BackupScreen.kt
│   ├── BackupController.kt
│   ├── SetupScreen.kt
│   ├── HelpScreen.kt
│   ├── MainViewModel.kt
│   └── theme/Theme.kt          利用可能ならダイナミックカラー。ライト + ダーク
└── util/AppIcon.kt             遅延読み込み、LRU キャッシュ付きのランチャーアイコン
```

データフローは単方向です。`MainViewModel` が Shizuku の状態、パッケージ一覧、DataStore の
設定を 1 つの `MainUiState` にまとめ、UI はその純粋関数として動作します。Snackbar や
アプリ起動などの一度限りの処理は、別のイベントチャンネルを通ります。

ロケールの正しい状態はシステムを情報源とします。DataStore は復元保留分と別に設定のコピーを保持し、
パッケージごとの Binder スキャンが終わる前でも、設定済みアプリを一覧へ即座に表示するために使います。

---

## ビルド

```
git clone https://github.com/TakeruF/android-perapp-language-selector.git
cd android-perapp-language-selector
./gradlew assembleDebug
```

JDK 17 と Android SDK 37 が必要です。Android Studio で開けば、そのままインポートできます。

### リリースビルド

プロジェクトのルートに `keystore.properties` があれば、`assembleRelease` は APK に署名します。
なくてもビルドは成功しますが、生成される APK は未署名です。

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

このファイルとキーストアはいずれも gitignore の対象です。

---

<a id="ui-languages"></a>

## アプリの表示言語

| [English](store-assets/screenshots/en/list.png) `en` | [Bahasa Indonesia](store-assets/screenshots/id/list.png) `id` | [Français](store-assets/screenshots/fr/list.png) `fr` | [ไทย](store-assets/screenshots/th/list.png) `th` | [فارسی](store-assets/screenshots/fa/list.png) `fa` |
|---|---|---|---|---|
| [简体中文](store-assets/screenshots/zh-CN/list.png) `zh-CN` | [日本語](store-assets/screenshots/ja/list.png) `ja` | [Türkçe](store-assets/screenshots/tr/list.png) `tr` | [Українська](store-assets/screenshots/uk/list.png) `uk` | [Bahasa Melayu](store-assets/screenshots/ms/list.png) `ms` |
| [繁體中文](store-assets/screenshots/zh-TW/list.png) `zh-TW` | [Русский](store-assets/screenshots/ru/list.png) `ru` | [Tiếng Việt](store-assets/screenshots/vi/list.png) `vi` | [Polski](store-assets/screenshots/pl/list.png) `pl` | [Nederlands](store-assets/screenshots/nl/list.png) `nl` |
| [Español](store-assets/screenshots/es/list.png) `es` | [हिन्दी](store-assets/screenshots/hi/list.png) `hi` | [한국어](store-assets/screenshots/ko/list.png) `ko` | [Italiano](store-assets/screenshots/it/list.png) `it` | [اردو](store-assets/screenshots/ur/list.png) `ur` |
| [Português (Brasil)](store-assets/screenshots/pt-BR/list.png) `pt-BR` | [Deutsch](store-assets/screenshots/de/list.png) `de` | [العربية](store-assets/screenshots/ar/list.png) `ar` | [বাংলা](store-assets/screenshots/bn/list.png) `bn` | [Filipino](store-assets/screenshots/fil/list.png) `fil` |

---

## フィードバックと貢献

翻訳の誤りを見つけた場合は、[翻訳エラー報告用 Issue テンプレート](https://github.com/TakeruF/android-perapp-language-selector/issues/new?template=translation-error.yml)から報告してください。
[バグ報告](https://github.com/TakeruF/android-perapp-language-selector/issues)や
[Pull Request](https://github.com/TakeruF/android-perapp-language-selector/pulls)も歓迎しています。

---

## 謝辞

* **[VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector)** —
  Shizuku によるアプリごとのロケール制御が可能であることを示した先行プロジェクトです。
  全体的なアプローチの参考にしましたが、本プロジェクトは AOSP ソースと Shizuku API を基にした
  独立実装であり、同プロジェクトのコードは含みません。（将来コードを取り込む場合は、
  Apache-2.0 の帰属表示を正式に追加します。）
* **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** および Shizuku API。
* **[LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)** 。

## ライセンス

Apache License 2.0 — [LICENSE](LICENSE)を参照してください。
