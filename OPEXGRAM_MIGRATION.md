# Estado de Migración: OpexGram → Código Fuente (`DrKLO/Telegram` 13.3.1)

Este repositorio (`Jose22Yt/opexgram-source`) mantiene la base oficial de **Telegram para Android** (`DrKLO/Telegram` v13.3.1) sincronizable en 1 clic junto con la arquitectura modular de **OpexGram** (`com.opexgram.*`), diseñada con hooks mínimos sobre `org.telegram.*` para evitar conflictos al actualizar Telegram.

---

## Cómo sincronizar con `DrKLO/Telegram`
- **En GitHub (1 clic):** *Actions → Sync with DrKLO/Telegram → Run workflow*.
- **En local:** `git fetch upstream master && git merge upstream/master`.

## Cómo compilar el APK
- **En GitHub (1 clic):** *Actions → Build OpexGram Source (Gradle) → Run workflow*.
  - `abi = arm64-v8a`: compilación rápida (~10 min) para pruebas diarias.
  - `abi = all`: APK universal de 4 arquitecturas para publicar.

---

## Módulos de OpexGram implementados en `opexgram-source`

- [x] **Identidad y compilación base:** `com.opexgram.messenger`, nombre `Opexgram`, `BuildVars` de fork, `google-services.json` actualizado, ícono launcher adaptativo de OpexGram (`ic_launcher.xml` / `ic_launcher_round.xml`).
- [x] **Configuración y respaldo (`com.opexgram.OpexgramConfig`):** gestión centralizada + exportación e importación JSON desde portapapeles + restablecimiento por defecto.
- [x] **Ajustes nativos (`com.opexgram.ui.OpexgramSettingsActivity`):** integrado en `SettingsActivity` con controles de Apariencia/Monet, Chats, IA, Hápticos y Respaldo.
- [x] **Antigüedad de cuenta (`com.opexgram.AccountAgeHelper`):** integrado en `ProfileActivity` usando `assets/opexgram/account_age_table.json`.
- [x] **Chats y medios:** ocultar historias (`MessagesController.storiesEnabled()`) y desactivar reproducción automática (`SharedConfig.isAutoplayVideo()` / `isAutoplayGifs()`).
- [x] **Temas Monet y apariencia (`com.opexgram.OpexgramThemeHelper`):** aplicación directa de `monet_dark.attheme`, `monet_light.attheme` y `monet_black.attheme`, y helper de avatares redondeados.
- [x] **Hápticos personalizados (`com.opexgram.OpexgramHaptics`):** motor con control de amplitud (`VibrationEffect`).
- [x] **Shaders y FX (`com.opexgram.fx.OpexgramShaderManager`):** cargador y caché de los 10 shaders AGSL/GLSL (`aurora`, `glow`, `wave`, `scroll_drum`, `portal`, `shards`, `tnt`) con soporte `RuntimeShader` en Android 13+.
- [x] **Exportación de chats (`com.opexgram.core.ChatExportService`):** servicio registrado en `AndroidManifest.xml` y exportador HTML usando `assets/chatexport/`.
- [x] **OpexGram AI (`com.opexgram.ai.OpexgramAiClient`):** cliente asíncrono compatible con OpenAI (Ask, Summarize, Fact-Check, Test Connection) configurable desde Ajustes de Opexgram.
- [x] **Voz local ASR (`com.opexgram.ai.OpexgramAsrManager`):** gestor de modelos offline Sherpa-ONNX.
