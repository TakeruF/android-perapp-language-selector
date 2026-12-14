# Per-App Language

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | Español | [Français](README.fr.md)

**[Disponible en 25 idiomas](#ui-languages)**

## Descarga

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/es_badge_web_generic.png" alt="Disponible en Google Play" height="60">](https://play.google.com/store/apps/details?id=com.takeruf.perapplocale)
[<img src="https://raw.githubusercontent.com/machiav3lli/oandbackupx/main/badge_github.png" alt="Get it on GitHub" height="60">](https://github.com/TakeruF/android-perapp-language-selector/releases/latest)

También está disponible en [ShizuStore](https://shizustore.com/apps/android-perapp-language-selector), que enlaza a los APK publicados en GitHub. Seguiremos desarrollando y dando soporte tanto a la versión de Google Play como a la versión APK de descarga directa.

<details>
<summary>Nota para usuarios de la versión 1.0.4 o anteriores</summary>

La versión 1.0.5 cambió el paquete de `dev.takeru.perapplocale` a `com.takeruf.perapplocale`, por lo que se instala como una app independiente. Las preferencias locales no se transfieren; vuelve a conceder el permiso de Shizuku. Los idiomas ya configurados se conservan en Android; **no uses «Restablecer todos los idiomas de las apps» durante la migración**.

Puedes conservar la app anterior hasta comprobar que la actual funciona y desinstalarla después. Ambas tienen el mismo nombre e icono, así que comprueba la versión antes de desinstalar.

</details>

Todas las versiones se firman con la misma clave y la huella del certificado se publica en las notas de la versión. Consulta la [Política de privacidad](PRIVACY_POLICY.md) para obtener más información.

---

## Descripción

Una utilidad para Android que fuerza una **configuración regional** concreta en cada aplicación, incluso si la app no tiene un ajuste de idioma y no aparece en *Ajustes → Aplicaciones → Idioma de la aplicación*.

El teléfono puede seguir en español mientras WeChat y Taobao usan chino simplificado, ChatGPT usa
inglés y Google Maps se mantiene en español.

> **No es un traductor.**
> Cambia la configuración regional que la app *ve*. Si la app no incluye recursos para ese idioma, nada visible cambiará. Consulta [Lo que no puede hacer](#lo-que-no-puede-hacer).

La aplicación tiene 25 [idiomas de interfaz](app/src/main/res/xml/locales_config.xml). Los filtros agrupan las variantes regionales por idioma. Puedes elegir una región para cada app, también en idiomas que no están en esta lista.

---

## Apoya el desarrollo

Si Per-App Language te resulta útil, puedes invitarme a un café para apoyar su desarrollo. ¡Gracias!

[![Apoya en GitHub Sponsors](https://img.shields.io/badge/GitHub-Sponsor-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/TakeruF)

**WeChat** — escanea el código con WeChat para hacer una aportación. Haz clic en la imagen para verla a tamaño completo.

[<img src="docs/donations/wechat.png" alt="Código de WeChat para apoyar a TakeruF" width="320">](docs/donations/wechat.png)

---

## Capturas de pantalla

<table>
  <tr>
    <td align="center" width="20%"><img src="store-assets/screenshots/es/list.png" alt="Lista de apps con su configuración regional" width="100%"><br><sub><b>Todas las apps instaladas</b><br>Filtra por idioma o estado de configuración</sub></td>
    <td align="center" width="20%"><img src="store-assets/screenshots/es/picker.png" alt="Selector de idioma" width="100%"><br><sub><b>Elige un idioma</b><br>Busca por nombre o etiqueta BCP 47</sub></td>
    <td align="center" width="20%">
      <img src="store-assets/screenshots/es/backup.png" alt="Copia y restauración" width="100%"><br>
      <sub><b>Copia y restauración</b><br>Transfiere tus ajustes a otro móvil</sub>
    </td>
    <td align="center" width="20%"><img src="store-assets/screenshots/es/setup.png" alt="Guía de configuración de Shizuku" width="100%"><br><sub><b>Configura Shizuku</b><br>Cuatro pasos, sin root ni ordenador</sub></td>
    <td align="center" width="20%"><img src="store-assets/screenshots/es/help.png" alt="Pantalla de ayuda" width="100%"><br><sub><b>Ayuda</b><br>Qué hace y cuáles son sus límites</sub></td>
  </tr>
</table>

---

## Qué hace realmente

Android 13 introdujo las **configuraciones regionales por app**. El sistema guarda una sustitución `LocaleList` para cada paquete y la aplica a la `Configuration` de la app cuando esta se inicia. La app no tiene que adoptar la función: el framework sustituye su configuración de todos modos.

Lo único que la app debe admitir es *aparecer en la lista*: *Ajustes → Aplicaciones → Idioma de la aplicación* solo muestra apps que incluyen `locales_config.xml` (`android:localeConfig`). Las demás no aparecen en Ajustes, aunque la sustitución interna funciona igualmente.

Esta app escribe directamente esa misma sustitución para cualquier paquete instalado.

---

## Requisitos

| | |
|---|---|
| Android | 13 (API 33) o posterior |
| Root | no es necesario |
| [Shizuku](https://shizuku.rikka.app/) | Necesario para cambiar el idioma de otras apps (también puedes usar Sui si tienes root) |

### Por qué Android 13+

Las configuraciones regionales por app son una función de plataforma añadida en Android 13. `LocaleManager`, el servicio del sistema `"locale"` y el almacén `LocaleList` por paquete no existen antes de API 33, ni hay un mecanismo equivalente para Android 12 o versiones anteriores.

### Por qué Shizuku

La API pública `LocaleManager.setApplicationLocales(LocaleList)` solo modifica la configuración regional del **paquete que la invoca**. El servicio interno expone una variante que recibe un paquete:

```aidl
// frameworks/base/core/java/android/app/ILocaleManager.aidl
void setApplicationLocales(String packageName, int userId, in LocaleList locales);                          // API 33
void setApplicationLocales(String packageName, int userId, in LocaleList locales, boolean fromDelegate);    // API 34+
LocaleList getApplicationLocales(String packageName, int userId);
```

Para realizar estas operaciones en otras apps normalmente se necesitan permisos del sistema. Con la depuración inalámbrica o USB, Shizuku ejecuta las llamadas mediante el shell de Android con tu autorización. Per-App Language no recibe esos permisos del sistema.

* `android.permission.CHANGE_CONFIGURATION` — escribir una configuración regional
* `android.permission.READ_APP_SPECIFIC_LOCALES` — leerla
* `android.permission.FORCE_STOP_PACKAGES` — para *Aplicar y reiniciar*

### Por qué se necesita visibilidad completa de las apps

La función principal permite elegir **cualquier app instalada**, cuyos nombres de paquete no pueden conocerse de antemano. Las consultas limitadas de Android no pueden crear esa lista, por lo que la app declara `QUERY_ALL_PACKAGES`. Los paquetes, nombres, iconos, configuraciones regionales e idiomas declarados se procesan en el dispositivo. La app no tiene permiso de Internet ni comparte el inventario. Consulta la [Política de privacidad](PRIVACY_POLICY.md).

### Copia y restauración

En el dispositivo anterior, conecta Shizuku y elige **⋮ → Copia y restauración → Guardar JSON**. Se guardan los idiomas personalizados, incluso de apps del sistema ocultas, sin las entradas pendientes. El archivo sin cifrar contiene nombres de paquete, indicadores de clonación y etiquetas de idioma. Elige una ubicación de confianza porque el proveedor podría sincronizarlo.

En el dispositivo nuevo, selecciona el JSON en el mismo menú y revisa la lista. Solo cambiarán las apps indicadas. Las apps ausentes, los clones ambiguos y los cambios fallidos quedan pendientes. Tras instalar las apps o crear los clones, pulsa **Revisar y reintentar**.

Sin conexión a Shizuku solo se exportan los ajustes registrados por esta app. Pueden faltar los cambios hechos en Android. Al importar, elige **Dejar pendiente** para conservar las entradas sin cambiar los idiomas. Tras conectar Shizuku, pulsa **Revisar y reintentar** y confirma para aplicarlas juntas.

---

## Configuración

1. Instala Shizuku desde [Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) o [GitHub Releases](https://github.com/RikkaApps/Shizuku/releases/latest). Si tienes acceso root, puedes usar Sui.
2. Inicia Shizuku con uno de estos métodos.
   - **En el teléfono** — Conéctate a una red Wi-Fi y activa la depuración inalámbrica en las opciones de desarrollador. La primera vez, inicia la vinculación en Shizuku. En Depuración inalámbrica, elige vincular con código e introdúcelo en la notificación de Shizuku. Vuelve a Shizuku y pulsa Iniciar.
   - **Con un ordenador** — Activa la depuración USB y autoriza el ordenador conectado. Ejecuta en él el comando adb que muestra Shizuku.
3. Abre Per-App Language y elige **Continuar** en el aviso inicial de acceso a la lista de apps. Pulsa **Conceder permiso** y acepta la solicitud de Shizuku.
4. Elige una app y un idioma y pulsa **Aplicar** o **Aplicar y reiniciar**.

> Android conserva los idiomas al reiniciar el dispositivo. Si Shizuku no está en ejecución, inícialo antes de cambiar el idioma de otras apps. [Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0) añadió el inicio automático opcional al conectarse a una red Wi-Fi de confianza en Android 13 o superior.

[Documentación de Shizuku](https://shizuku.rikka.app/guide/setup/)

---

## Cómo se aplica un cambio

```
Per-App Language (uid 10xxx)
        │  ServiceManager.getService("locale")      ← Binder directo, aún sin permiso
        ▼
  ShizukuBinderWrapper                              ← reencamina el Parcel
        │
        ▼
Proceso servidor de Shizuku (uid 2000 = com.android.shell)
        │  posee CHANGE_CONFIGURATION / READ_APP_SPECIFIC_LOCALES / FORCE_STOP_PACKAGES
        ▼
LocaleManagerService  →  sustitución LocaleList por paquete  →  se aplica al iniciar la app
```

La app implementa dos formas de comunicarse con el servicio y cambia automáticamente a la alternativa:

1. **Reflexión sobre `ILocaleManager$Stub.asInterface`** (principal). Inspecciona el método disponible para adaptarse al cambio de firma de API 33 a 34 (`fromDelegate`) y a modificaciones de fabricantes.
2. **Transacciones `Parcel` escritas a mano** (alternativa), usadas si la reflexión de API ocultas está bloqueada. No necesitan clases ocultas, a cambio de fijar los identificadores de transacción cuyo orden AIDL se mantiene desde API 33.

**Aplicar** solo escribe la configuración regional. **Aplicar y reiniciar** también llama a `IActivityManager.forceStopPackage()` y vuelve a abrir la app, porque muchas apps guardan sus textos al iniciar e ignoran cambios de configuración mientras están abiertas.

Elegir **Predeterminado del sistema** envía un `LocaleList` vacío, la forma del framework de eliminar la sustitución.

---

## Lo que no puede hacer

* **No puede traducir.** Configurar `zh-CN` en una app que solo incluye inglés no cambia nada; Android vuelve a los recursos predeterminados.
* **Las apps que eligen internamente su idioma** pueden ignorar la configuración regional del sistema. Ocurre si el idioma se guarda en la cuenta, el servidor o un ajuste interno, como en algunas superapps chinas.
* **Las apps que solo vuelven a leer la configuración al iniciar** necesitan *Aplicar y reiniciar*.
* **El contenido web dentro de una app** (WebView o pantallas generadas por servidor) suele seguir la cuenta o `Accept-Language`.
* Algunos sistemas de fabricantes pueden rechazar la **detención forzada**. La configuración se escribe igualmente; basta con cerrar la app. La interfaz lo indica.
* Si el dispositivo admite perfiles de clonación de Android, puedes elegir idiomas distintos para la app original y su clon. Los perfiles de trabajo y otros usuarios quedan fuera de esta función.
* Algunas ROM muy modificadas pueden limitar más los permisos shell que AOSP. La app muestra la `SecurityException` en lugar de fallar en silencio.

---

## Compatibilidad

Todo pasa por interfaces AOSP estándar: los servicios `"locale"` y `"activity"`, `PackageManager` y Shizuku. No hay lógica específica por fabricante ni una lista de modelos, por lo que funciona del mismo modo en AOSP, Pixel, One UI, ColorOS, OriginOS y HyperOS. Si un fabricante limita algo —normalmente la detención forzada— la app muestra el error en vez de aplicar soluciones específicas del dispositivo.

---

## Verificación

El comportamiento de la capa con privilegios se ha verificado directamente contra servicios reales
de Android, sin depender de simulaciones (mocks). `app/src/debug/.../LocaleGatewayProbe.kt` ejecuta
las clases reales `LocaleGateway` y `ProcessGateway` como uid 2000 mediante `app_process` y se
conecta al `LocaleManagerService` del sistema sin pasar por Shizuku:

> La prueba cambia el idioma de la aplicación, restablece el predeterminado del sistema y fuerza el cierre de la aplicación. Usa una aplicación de prueba que puedas cerrar sin riesgo. Comprueba primero que `adb shell cmd locale get-app-locales com.android.settings` devuelve una lista vacía (`[]`). Si ya tiene un idioma configurado, elige otro paquete de prueba y vuelve a comprobarlo.

```
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/probe.apk
adb shell CLASSPATH=/data/local/tmp/probe.apk app_process /system/bin \
    --nice-name=locale-probe com.takeruf.perapplocale.probe.LocaleGatewayProbe com.android.settings
```

Ejecuta tanto la ruta de reflexión como la de transacciones directas y compara cada resultado con `cmd locale get-app-locales`. Las nueve pruebas pasan en un emulador API 37, lo que confirma los identificadores de transacción, el formato de Parcel y el argumento `fromDelegate`.

También se verificó de extremo a extremo en ese emulador con Shizuku 13.6.0 real: cambios de estado (no instalado → permiso necesario → listo), diálogo de permisos, aplicación de `zh-CN` a una app de terceros, detención y reapertura, y restablecimiento al valor del sistema. Cada resultado se confirmó con `cmd locale get-app-locales`, no confiando solo en la interfaz.

Una salvedad: la única versión de Android disponible fue API 37. La rama de tres argumentos de `setApplicationLocales` para API 33 se deriva del código AOSP, pero no se ejecutó; sí se ejecutó la rama de cuatro argumentos para API 34+.

El procedimiento fijo entre fabricantes y el estado actual de las pruebas en Pixel/AOSP, One UI,
ColorOS, HyperOS, vivo OriginOS 6 y HONOR MagicOS 10 se registran en [`docs/OEM_SMOKE_TEST.md`](docs/OEM_SMOKE_TEST.md).

---

## Arquitectura

```
app/src/main/java/com/takeruf/perapplocale/
├── PerAppLocaleApp.kt          Application; elimina límites de API ocultas, posee ShizukuRepository
├── MainActivity.kt             Actividad única, host Compose y conexión de eventos
├── core/
│   ├── SystemBinder.kt         Búsqueda de servicios + ShizukuBinderWrapper
│   ├── LocaleGateway.kt        get/setApplicationLocales — reflexión + transacciones directas
│   └── ProcessGateway.kt       forceStopPackage mediante IActivityManager
├── shizuku/
│   ├── ShizukuState.kt         READY / PERMISSION_REQUIRED / NOT_RUNNING / NOT_INSTALLED
│   └── ShizukuRepository.kt    Binder y listeners de permisos como StateFlow
├── data/
│   ├── AppInfo.kt              Una fila de la lista
│   ├── AppRepository.kt        Consultas a PackageManager
│   ├── LocaleOption.kt         Etiquetas y nombres de idiomas
│   ├── LocaleCatalog.kt        Lista y búsqueda de idiomas
│   ├── LocaleBackup.kt
│   ├── BackupJson.kt
│   └── SettingsStore.kt        DataStore: preferencias y copia local de asignaciones
├── ui/                         Compose · Material 3 Expressive
│   ├── MainScreen.kt
│   ├── LocaleSheet.kt
│   ├── BulkLocaleSheet.kt
│   ├── BackupScreen.kt
│   ├── BackupController.kt
│   ├── SetupScreen.kt
│   ├── HelpScreen.kt
│   ├── MainViewModel.kt
│   └── theme/Theme.kt          Color dinámico y temas claro/oscuro
└── util/AppIcon.kt             Iconos con carga diferida y caché LRU
```

`MainViewModel` combina el estado de Shizuku, la lista de paquetes y las preferencias DataStore en un `MainUiState`. La interfaz es una función pura de ese estado; los eventos únicos, como los avisos o abrir una app, viajan por otro canal.

El sistema es la fuente de verdad de las configuraciones regionales. DataStore guarda las entradas pendientes por separado y conserva una copia para mostrar inmediatamente las apps configuradas antes de que termine la lectura Binder.

---

## Compilación

```
git clone https://github.com/TakeruF/android-perapp-language-selector.git
cd android-perapp-language-selector
./gradlew assembleDebug
```

Requiere JDK 17 y Android SDK 37. Android Studio debería importar el proyecto directamente.

### Compilaciones de lanzamiento

`assembleRelease` firma el APK si existe `keystore.properties` en la raíz del proyecto. Sin ese archivo, la compilación también termina correctamente y genera un APK sin firmar.

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

El archivo y el almacén de claves están excluidos de Git.

---

<a id="ui-languages"></a>

## Idiomas de la interfaz

| [English](store-assets/screenshots/en/list.png) `en` | [Bahasa Indonesia](store-assets/screenshots/id/list.png) `id` | [Français](store-assets/screenshots/fr/list.png) `fr` | [ไทย](store-assets/screenshots/th/list.png) `th` | [فارسی](store-assets/screenshots/fa/list.png) `fa` |
|---|---|---|---|---|
| [简体中文](store-assets/screenshots/zh-CN/list.png) `zh-CN` | [日本語](store-assets/screenshots/ja/list.png) `ja` | [Türkçe](store-assets/screenshots/tr/list.png) `tr` | [Українська](store-assets/screenshots/uk/list.png) `uk` | [Bahasa Melayu](store-assets/screenshots/ms/list.png) `ms` |
| [繁體中文](store-assets/screenshots/zh-TW/list.png) `zh-TW` | [Русский](store-assets/screenshots/ru/list.png) `ru` | [Tiếng Việt](store-assets/screenshots/vi/list.png) `vi` | [Polski](store-assets/screenshots/pl/list.png) `pl` | [Nederlands](store-assets/screenshots/nl/list.png) `nl` |
| [Español](store-assets/screenshots/es/list.png) `es` | [हिन्दी](store-assets/screenshots/hi/list.png) `hi` | [한국어](store-assets/screenshots/ko/list.png) `ko` | [Italiano](store-assets/screenshots/it/list.png) `it` | [اردو](store-assets/screenshots/ur/list.png) `ur` |
| [Português (Brasil)](store-assets/screenshots/pt-BR/list.png) `pt-BR` | [Deutsch](store-assets/screenshots/de/list.png) `de` | [العربية](store-assets/screenshots/ar/list.png) `ar` | [বাংলা](store-assets/screenshots/bn/list.png) `bn` | [Filipino](store-assets/screenshots/fil/list.png) `fil` |

---

## Comentarios y contribuciones

Si encuentras un error de traducción, notifícalo mediante la [plantilla de Issue para errores de traducción](https://github.com/TakeruF/android-perapp-language-selector/issues/new?template=translation-error.yml).
También se aceptan [informes de errores](https://github.com/TakeruF/android-perapp-language-selector/issues) y
[Pull Requests](https://github.com/TakeruF/android-perapp-language-selector/pulls).

---

## Agradecimientos

* **[VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector)** — trabajo previo que demostró que el control de configuraciones regionales por app mediante Shizuku es viable. Se consultó como referencia general; este proyecto es una implementación independiente basada en el código AOSP y la API de Shizuku y no incluye su código. Si en el futuro se incorpora código, se añadirá formalmente su atribución Apache-2.0.
* **[RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku)** y la API de Shizuku.
* **[LSPosed/AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)**.

## Licencia

Apache License 2.0 — consulta [LICENSE](LICENSE).
