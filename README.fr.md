# Per-App Language

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | Français

**[Disponible en 25 langues](#ui-languages)**

## Téléchargement

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/fr_badge_web_generic.png" alt="Disponible sur Google Play" height="60">](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
[<img src="https://raw.githubusercontent.com/machiav3lli/oandbackupx/main/badge_github.png" alt="Get it on GitHub" height="60">](https://github.com/TakeruF/android-perapp-language-selector/releases/latest)

Également disponible sur [ShizuStore](https://shizustore.com/apps/android-perapp-language-selector), qui renvoie vers les APK publiés sur GitHub. Nous continuerons à développer et à prendre en charge les versions Google Play et APK en téléchargement direct.

<details>
<summary>Note pour les utilisateurs de la version 1.0.4 ou antérieure</summary>

La version 1.0.5 a changé le nom du package de `dev.takeru.perapplocale` à `com.takeruf.perapplocale` : elle s’installe donc comme une application distincte. Les préférences locales ne sont pas transférées ; accordez à nouveau l’autorisation Shizuku. Les langues déjà configurées restent enregistrées dans Android ; **n’utilisez pas « Réinitialiser toutes les langues des applis » pendant la migration**.

Vous pouvez conserver l’ancienne application jusqu’à avoir vérifié que la version actuelle fonctionne, puis la désinstaller. Les deux ont le même nom et la même icône : vérifiez la version avant la désinstallation.

</details>

Toutes les versions sont signées avec la même clé ; l’empreinte du certificat figure dans les notes de version. Consultez la [Politique de confidentialité](PRIVACY_POLICY.md) pour plus de détails.

---

## Présentation

Un utilitaire Android qui impose des **paramètres régionaux** à chaque application, même si celle-ci ne propose aucun choix de langue et n’apparaît jamais dans *Paramètres → Applications → Langue de l’application*.

Votre téléphone peut rester en français tandis que WeChat et Taobao utilisent le chinois simplifié,
ChatGPT l’anglais et Google Maps le français.

> **Ce n’est pas un traducteur.**
> Il modifie les paramètres régionaux que l’application *voit*. Si elle ne contient pas de ressources dans cette langue, rien ne changera à l’écran. Consultez [Ce que l’application ne peut pas faire](#ce-que-lapplication-ne-peut-pas-faire).

L’application propose 25 [langues d’interface](app/src/main/res/xml/locales_config.xml). Les filtres regroupent les variantes régionales par langue. Vous pouvez choisir une région pour chaque application, même pour les langues absentes de cette liste.

---

## Soutenir le développement

Si Per-App Language vous est utile, vous pouvez m’offrir un café pour soutenir la poursuite du développement. Merci !

[![Soutenir sur GitHub Sponsors](https://img.shields.io/badge/GitHub-Sponsor-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/TakeruF)

**WeChat** — scannez le code avec WeChat pour faire un don. Cliquez sur l’image pour l’afficher en taille réelle.

[<img src="docs/donations/wechat.png" alt="Code WeChat pour soutenir TakeruF" width="320">](docs/donations/wechat.png)

---

## Captures d’écran

<table>
  <tr>
    <td align="center" width="20%"><img src="store-assets/screenshots/fr/list.png" alt="Liste des applications avec leurs paramètres régionaux" width="100%"><br><sub><b>Toutes les applis installées</b><br>Filtrer par langue ou par état de configuration</sub></td>
    <td align="center" width="20%"><img src="store-assets/screenshots/fr/picker.png" alt="Sélecteur de langue" width="100%"><br><sub><b>Choisissez une langue</b><br>Recherche par nom ou balise BCP 47</sub></td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/fr/backup.png" alt="Sauvegarde et restauration" width="100%"><br>
      <sub><b>Sauvegarde et restauration</b><br>Transférer les réglages vers un autre appareil</sub>
    </td>
    <td align="center" width="20%"><img src="store-assets/screenshots/fr/setup.png" alt="Guide de configuration de Shizuku" width="100%"><br><sub><b>Configurez Shizuku</b><br>Quatre étapes, sans root ni ordinateur</sub></td>
    <td align="center" width="20%"><img src="store-assets/screenshots/fr/help.png" alt="Écran d’aide" width="100%"><br><sub><b>Aide</b><br>Fonctionnement et limites</sub></td>
  </tr>
</table>

---

## Fonctionnement réel

Android 13 a introduit les **paramètres régionaux par application**. Le système conserve un remplacement `LocaleList` pour chaque package et l’applique à sa `Configuration` au démarrage. L’application n’a pas besoin d’adopter cette fonction : le framework remplace sa configuration dans tous les cas.

Elle doit seulement l’adopter pour *figurer dans la liste* : *Paramètres → Applications → Langue de l’application* affiche uniquement les applications contenant `locales_config.xml` (`android:localeConfig`). Les autres restent invisibles dans les paramètres, même si le remplacement sous-jacent fonctionne parfaitement.

Cette application écrit directement ce même remplacement pour tout package installé.

---

## Prérequis

| | |
|---|---|
| Android | 13 (API 33) ou version ultérieure |
| Root | non requis |
| [Shizuku](https://shizuku.rikka.app/) | Nécessaire pour changer la langue des autres applis (Sui est aussi possible sur un appareil rooté) |

### Pourquoi Android 13+

Les paramètres régionaux par application sont une fonction de plateforme ajoutée dans Android 13. `LocaleManager`, le service système `"locale"` et le stockage `LocaleList` par package n’existent pas avant l’API 33, et aucun mécanisme comparable ne permet de les reproduire sous Android 12 ou une version antérieure.

### Pourquoi Shizuku

L’API publique `LocaleManager.setApplicationLocales(LocaleList)` modifie uniquement les paramètres régionaux du **package appelant**. Le service interne expose une variante qui reçoit un package :

```aidl
// frameworks/base/core/java/android/app/ILocaleManager.aidl
void setApplicationLocales(String packageName, int userId, in LocaleList locales);                          // API 33
void setApplicationLocales(String packageName, int userId, in LocaleList locales, boolean fromDelegate);    // API 34+
LocaleList getApplicationLocales(String packageName, int userId);
```

Ces opérations sur d’autres applis nécessitent normalement des autorisations système. Avec le débogage sans fil ou USB, Shizuku les effectue via le shell Android après votre accord. Per-App Language ne reçoit pas ces autorisations système.

* `android.permission.CHANGE_CONFIGURATION` — écrire des paramètres régionaux
* `android.permission.READ_APP_SPECIFIC_LOCALES` — les lire
* `android.permission.FORCE_STOP_PACKAGES` — pour *Appliquer et redémarrer*

### Pourquoi la visibilité complète des applications est nécessaire

La fonction principale permet de choisir **n’importe quelle application installée**, dont le nom de package ne peut pas être connu à l’avance. Les requêtes ciblées d’Android ne peuvent pas produire cette liste ; l’application déclare donc `QUERY_ALL_PACKAGES`. Les packages, noms, icônes, paramètres régionaux et langues déclarées sont traités sur l’appareil. L’application n’a pas d’autorisation Internet et ne partage pas cet inventaire. Consultez la [Politique de confidentialité](PRIVACY_POLICY.md).

### Sauvegarde et restauration

Sur l’ancien appareil, connectez Shizuku et choisissez **⋮ → Sauvegarde et restauration → Enregistrer le JSON**. Les langues personnalisées des applis système masquées sont incluses, les entrées en attente sont exclues. Le fichier non chiffré contient les noms de package, le statut de clone et les codes de langue. Choisissez un emplacement fiable, car le fournisseur peut synchroniser le fichier.

Sur le nouvel appareil, choisissez le JSON dans le même menu et vérifiez la liste. Seules les applis indiquées seront modifiées. Les applis absentes, les clones difficiles à identifier et les échecs restent en attente. Après avoir installé les applis ou créé les clones, choisissez **Vérifier et réessayer**.

Sans connexion à Shizuku, seuls les réglages enregistrés par cette appli sont exportés. Les changements effectués dans Android peuvent manquer. Lors de l’importation, choisissez **Mettre en attente** pour conserver les entrées sans changer les langues. Après connexion à Shizuku, choisissez **Vérifier et réessayer** puis confirmez pour tout appliquer.

---

## Configuration

1. Installez Shizuku depuis [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) ou [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest). Vous pouvez aussi utiliser Sui sur un appareil rooté.
2. Démarrez Shizuku avec l’une de ces méthodes.
   - **Sur le téléphone** — Connectez-vous au Wi-Fi et activez le débogage sans fil dans les options pour les développeurs. La première fois, lancez l’association dans Shizuku. Dans Débogage sans fil, choisissez l’association par code et saisissez le code dans la notification de Shizuku. Revenez dans Shizuku et appuyez sur Démarrer.
   - **Avec un ordinateur** — Activez le débogage USB et autorisez l’ordinateur connecté. Sur celui-ci, exécutez la commande adb affichée par Shizuku.
3. Ouvrez Per-App Language et choisissez **Continuer** dans l’avis initial d’accès à la liste des applis. Appuyez sur **Accorder l’autorisation** et acceptez la demande de Shizuku.
4. Sélectionnez une appli et une langue, puis appuyez sur **Appliquer** ou **Appliquer et redémarrer**.

> Android conserve les langues après un redémarrage. Si Shizuku est à l’arrêt, relancez-le avant de changer la langue d’autres applis. [Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0) a ajouté une option de démarrage automatique lors de la connexion à un réseau Wi-Fi de confiance sous Android 13 ou version ultérieure.

[Documentation Shizuku](https://shizuku.rikka.app/guide/setup/)

---

## Application d’un changement de paramètres régionaux

```
Per-App Language (uid 10xxx)
        │  ServiceManager.getService("locale")      ← Binder brut, aucune autorisation à ce stade
        ▼
  ShizukuBinderWrapper                              ← réachemine le Parcel
        │
        ▼
Processus serveur Shizuku (uid 2000 = com.android.shell)
        │  détient CHANGE_CONFIGURATION / READ_APP_SPECIFIC_LOCALES / FORCE_STOP_PACKAGES
        ▼
LocaleManagerService  →  remplacement LocaleList par package  →  appliqué au prochain démarrage
```

L’application propose deux moyens de communiquer avec ce service et bascule automatiquement sur le second :

1. **Réflexion sur `ILocaleManager$Stub.asInterface`** (principal). Elle inspecte la méthode présente sur l’appareil afin de s’adapter au changement de signature entre les API 33 et 34 (`fromDelegate`) et aux modifications des fabricants.
2. **Transactions `Parcel` écrites manuellement** (secours), utilisées si la réflexion sur les API cachées est bloquée. Elles n’utilisent aucune classe cachée, au prix d’identifiants de transaction codés en dur dont l’ordre AIDL reste inchangé depuis l’API 33.

**Appliquer** écrit uniquement les paramètres régionaux. **Appliquer et redémarrer** appelle également `IActivityManager.forceStopPackage()` et rouvre l’application, car beaucoup d’applications mettent leurs chaînes en cache au démarrage et ignorent les changements de configuration en cours d’exécution.

Choisir **Valeur par défaut du système** envoie une `LocaleList` vide, ce qui demande au framework de supprimer le remplacement.

---

## Ce que l’application ne peut pas faire

* **Elle ne peut pas traduire.** Définir `zh-CN` sur une application qui ne contient que des ressources anglaises ne change rien ; Android revient aux ressources par défaut.
* **Les applications qui choisissent leur langue en interne** peuvent ignorer les paramètres régionaux du système. C’est le cas lorsque la langue est stockée dans le compte, sur le serveur ou dans un réglage interne, notamment pour certaines super-apps chinoises.
* **Les applications qui relisent les paramètres uniquement au démarrage** nécessitent *Appliquer et redémarrer*.
* **Le contenu web d’une application** (WebView ou écrans générés par un serveur) suit généralement le compte ou `Accept-Language`.
* Certains systèmes de fabricants peuvent refuser **l’arrêt forcé**. Les paramètres sont tout de même écrits ; il suffit de fermer l’application. L’interface vous le signale.
* Sur les appareils compatibles avec les profils de clonage Android, vous pouvez choisir des langues différentes pour une application et son clone. Les profils professionnels et les autres utilisateurs sont exclus.
* Certaines ROM fortement modifiées peuvent restreindre davantage les autorisations shell qu’AOSP. L’application affiche alors la `SecurityException` au lieu d’échouer silencieusement.

---

## Compatibilité

Tout passe par des interfaces AOSP standard : les services système `"locale"` et `"activity"`, `PackageManager` et Shizuku. Il n’existe aucune branche propre à un fabricant ni liste de modèles, ce qui permet un fonctionnement identique sur AOSP, Pixel, One UI, ColorOS, OriginOS et HyperOS. Lorsqu’un fabricant limite une opération — le plus souvent l’arrêt forcé — l’application affiche l’échec au lieu d’utiliser un contournement propre à l’appareil.

---

## Vérification

Le fonctionnement de la couche privilégiée a été validé directement avec les services système
Android réels, sans dépendre de mocks. `app/src/debug/.../LocaleGatewayProbe.kt` exécute les vraies
classes `LocaleGateway` et `ProcessGateway` avec l’uid 2000 via `app_process`, puis se connecte au
`LocaleManagerService` du système sans passer par Shizuku :

> La sonde modifie la langue de l’application cible, rétablit la langue du système puis force son arrêt. Utilisez une application de test que vous pouvez arrêter sans risque. Vérifiez d’abord que `adb shell cmd locale get-app-locales com.android.settings` renvoie une liste vide (`[]`). Si une langue est déjà définie, choisissez un autre paquet de test et vérifiez-le avant de continuer.

```
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
```

La sonde exécute la voie par réflexion et celle par transaction brute, puis compare chaque résultat avec `cmd locale get-app-locales`. Les neuf vérifications réussissent sur un émulateur API 37, confirmant les identifiants de transaction, la disposition du Parcel et l’argument `fromDelegate`.

Le parcours a aussi été vérifié de bout en bout sur cet émulateur avec Shizuku 13.6.0 réellement actif : changements d’état (non installé → autorisation requise → prêt), dialogue d’autorisation, application de `zh-CN` à une application tierce, arrêt et relance, puis retour aux paramètres du système. Chaque résultat a été confirmé avec `cmd locale get-app-locales`, sans se fier uniquement à l’interface.

Une réserve : la seule version Android disponible était l’API 37. La branche à trois arguments de `setApplicationLocales` pour l’API 33 provient donc du code source AOSP mais n’a pas été exécutée ; la branche à quatre arguments pour l’API 34+ l’a été.

La procédure inter-OEM fixe et l’état actuel des validations Pixel/AOSP, One UI, ColorOS, HyperOS,
vivo OriginOS 6 et HONOR MagicOS 10 sont suivis dans [`docs/OEM_SMOKE_TEST.md`](docs/OEM_SMOKE_TEST.md).

---

## Architecture

```
app/src/main/java/com/takeruf/perapplocale/
├── PerAppLocaleApp.kt          Application ; lève les limites d’API cachées, possède ShizukuRepository
├── MainActivity.kt             Activité unique, hôte Compose et gestion des événements
├── core/
│   ├── SystemBinder.kt         Recherche de service + ShizukuBinderWrapper
│   ├── LocaleGateway.kt        get/setApplicationLocales — réflexion + transactions brutes
│   └── ProcessGateway.kt       forceStopPackage via IActivityManager
├── shizuku/
│   ├── ShizukuState.kt         READY / PERMISSION_REQUIRED / NOT_RUNNING / NOT_INSTALLED
│   └── ShizukuRepository.kt    Binder + écouteurs d’autorisation exposés par StateFlow
├── data/
│   ├── AppInfo.kt              Une ligne de la liste
│   ├── AppRepository.kt        Requêtes PackageManager
│   ├── LocaleOption.kt         Balises et noms de langues
│   ├── LocaleCatalog.kt        Liste et recherche de langues
│   ├── LocaleBackup.kt
│   ├── BackupJson.kt
│   └── SettingsStore.kt        DataStore : préférences + copie locale des affectations
├── ui/                         Compose · Material 3 Expressive
│   ├── MainScreen.kt
│   ├── LocaleSheet.kt
│   ├── BulkLocaleSheet.kt
│   ├── BackupScreen.kt
│   ├── BackupController.kt
│   ├── SetupScreen.kt
│   ├── HelpScreen.kt
│   ├── MainViewModel.kt
│   └── theme/Theme.kt          Couleurs dynamiques, thèmes clair et sombre
└── util/AppIcon.kt             Icônes chargées à la demande avec cache LRU
```

`MainViewModel` combine l’état de Shizuku, la liste des packages et les préférences DataStore dans un `MainUiState`. L’interface est une fonction pure de cet état ; les événements ponctuels, tels que les messages et le lancement d’une application, passent par un canal séparé.

Le système est la source de vérité des paramètres régionaux. DataStore conserve séparément les entrées en attente et une copie des réglages afin d’afficher immédiatement les applications configurées avant la fin de l’analyse Binder.

---

## Compilation

```
git clone https://github.com/TakeruF/android-perapp-language-selector.git
cd android-perapp-language-selector
./gradlew assembleDebug
```

JDK 17 et Android SDK 37 sont requis. Android Studio devrait importer directement le projet.

### Versions de publication

`assembleRelease` signe l’APK si un fichier `keystore.properties` se trouve à la racine du projet. Sans ce fichier, la compilation réussit tout de même et produit un APK non signé.

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

Ce fichier et le magasin de clés sont tous deux ignorés par Git.

---

<a id="ui-languages"></a>

## Langues de l’interface

| [English](store-assets/screenshots/en/list.png) `en` | [Bahasa Indonesia](store-assets/screenshots/id/list.png) `id` | [Français](store-assets/screenshots/fr/list.png) `fr` | [ไทย](store-assets/screenshots/th/list.png) `th` | [فارسی](store-assets/screenshots/fa/list.png) `fa` |
|---|---|---|---|---|
| [简体中文](store-assets/screenshots/zh-CN/list.png) `zh-CN` | [日本語](store-assets/screenshots/ja/list.png) `ja` | [Türkçe](store-assets/screenshots/tr/list.png) `tr` | [Українська](store-assets/screenshots/uk/list.png) `uk` | [Bahasa Melayu](store-assets/screenshots/ms/list.png) `ms` |
| [繁體中文](store-assets/screenshots/zh-TW/list.png) `zh-TW` | [Русский](store-assets/screenshots/ru/list.png) `ru` | [Tiếng Việt](store-assets/screenshots/vi/list.png) `vi` | [Polski](store-assets/screenshots/pl/list.png) `pl` | [Nederlands](store-assets/screenshots/nl/list.png) `nl` |
| [Español](store-assets/screenshots/es/list.png) `es` | [हिन्दी](store-assets/screenshots/hi/list.png) `hi` | [한국어](store-assets/screenshots/ko/list.png) `ko` | [Italiano](store-assets/screenshots/it/list.png) `it` | [اردو](store-assets/screenshots/ur/list.png) `ur` |
| [Português (Brasil)](store-assets/screenshots/pt-BR/list.png) `pt-BR` | [Deutsch](store-assets/screenshots/de/list.png) `de` | [العربية](store-assets/screenshots/ar/list.png) `ar` | [বাংলা](store-assets/screenshots/bn/list.png) `bn` | [Filipino](store-assets/screenshots/fil/list.png) `fil` |

---

## Retours et contributions

Si vous repérez une erreur de traduction, signalez-la à l’aide du [modèle d’Issue dédié aux erreurs de traduction](https://github.com/TakeruF/android-perapp-language-selector/issues/new?template=translation-error.yml).
Les [rapports de bugs](https://github.com/TakeruF/android-perapp-language-selector/issues) et les
[Pull Requests](https://github.com/TakeruF/android-perapp-language-selector/pulls) sont également les bienvenus.

---

## Remerciements

* **[VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector)** — projet antérieur ayant démontré la faisabilité du contrôle des paramètres régionaux par application via Shizuku. Il a servi de référence pour l’approche générale ; ce projet est une implémentation indépendante écrite à partir des sources AOSP et de l’API Shizuku, sans reprendre son code. Si du code devait être intégré à l’avenir, son attribution Apache-2.0 serait ajoutée formellement.
* **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** et l’API Shizuku.
* **[LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)**.

## Licence

Apache License 2.0 — voir [LICENSE](LICENSE).
