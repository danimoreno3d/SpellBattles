# SpellBattles — Fondo de pantalla animado mágico

App Android (live wallpaper) con un fondo **animado y generativo** de temática mágica/fantasía
para tu **Google Pixel 9 Pro XL** (y cualquier Android 8.0+). Todo se genera en el propio móvil:
no necesita internet ni IA externa.

## ✨ Qué hace

- **Partículas mágicas** que flotan y brillan por toda la pantalla.
- **Runas / círculos arcanos** que rotan y laten con luz propia.
- **Ráfagas de hechizo** automáticas cada pocos segundos.
- **Toca la pantalla** y lanzas un hechizo de partículas en ese punto.
- **Fondo degradado** que respira y cambia de tono lentamente.
- **4 paletas:** Arcano (morado), Fuego (ámbar), Hielo (cian), Naturaleza (esmeralda).
- Botón **"Generar nueva variación"**: cada toque crea una composición única (nueva semilla + paleta).
- Controles de **intensidad** (nº de partículas) y **velocidad**.

## 📲 Cómo instalarlo en tu Pixel

1. En el repositorio de GitHub, abre la **Release** llamada *"SpellBattles (última build)"*
   (sección **Releases**, etiqueta `latest`). Cada push a la rama genera el APK automáticamente.
2. Desde el navegador de tu Pixel, descarga el archivo **`SpellBattles.apk`**.
3. Ábrelo. Android pedirá permiso para **instalar apps de orígenes desconocidos**: actívalo para
   tu navegador y continúa con la instalación.
4. Abre la app **SpellBattles** y pulsa **"Aplicar como fondo"**.
   - Alternativa: *Ajustes → Fondo de pantalla y estilo → Fondos de pantalla → Fondos animados →
     SpellBattles*.
5. Ajusta paleta, intensidad y velocidad a tu gusto, o pulsa **"Generar nueva variación"**.

> Es una build **debug** firmada con la clave de depuración estándar: instalable por *sideload* sin
> Google Play. Perfecta para uso personal.

## 🛠️ Compilar manualmente (opcional)

Requiere JDK 17 y el SDK de Android (API 34).

```bash
gradle assembleDebug
# APK resultante en: app/build/outputs/apk/debug/app-debug.apk
```

> El repo no incluye el binario `gradle-wrapper.jar`. Si quieres usar `./gradlew`, genera el wrapper
> una vez con `gradle wrapper`. La compilación en CI usa Gradle 8.7 directamente.

## 🏗️ Estructura

- `app/src/main/java/com/spellbattles/wallpaper/`
  - `SpellRenderer.kt` — motor generativo (partículas, runas, hechizos, paletas).
  - `SpellWallpaperService.kt` — el live wallpaper (bucle de animación + toque).
  - `SpellPreviewView.kt` — vista de previsualización en la app.
  - `MainActivity.kt` — pantalla de ajustes y previsualización.
  - `WallpaperPrefs.kt` — preferencias compartidas.
- `.github/workflows/build-apk.yml` — compila el APK y lo publica en la Release `latest`.

## ⚙️ Compatibilidad

- `minSdk 26` (Android 8.0) · `targetSdk 34` · Kotlin.
- Renderizado con Canvas 2D acelerado por hardware (`lockHardwareCanvas`), se adapta a la resolución
  QHD+ del Pixel 9 Pro XL automáticamente.
