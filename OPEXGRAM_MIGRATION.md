# Plan de Migración: OpexGram → Código Fuente (`DrKLO/Telegram`)

Este repositorio (`Jose22Yt/opexgram-source`) contiene el **código fuente oficial de Telegram para Android** (`DrKLO/Telegram`, base `13.3.1`), listo para mantenerse sincronizado con Telegram oficial mientras migramos los módulos propios de **OpexGram** desde el APK desempaquetado en [`Jose22Yt/opexgram`](https://github.com/Jose22Yt/opexgram).

---

## Cómo sincronizar con `DrKLO/Telegram`

### Opción 1: Desde GitHub (1 clic)
1. Ve a **Actions → Sync with DrKLO/Telegram → Run workflow**.
2. El workflow actualiza la rama `upstream-telegram` con `DrKLO/Telegram` (`master`) y abre un Pull Request hacia `main` si hay commits nuevos.

### Opción 2: En local (Git)
```bash
git remote add upstream https://github.com/DrKLO/Telegram.git   # solo la primera vez
git fetch upstream master
git merge upstream/master
```

---

## Hoja de ruta de migración de OpexGram

Características detectadas en `opexgram-13.1.1-beta10.apk` para portar ordenadamente al código fuente:

1. **Identidad y compilación base**
   - Configurar `applicationId = "com.opexgram.messenger"`, nombre `Opexgram`, íconos (`opexgram_icon_*`, Monet) y splash.
   - Configurar `APP_ID` / `APP_HASH` propios (de `my.telegram.org`) y workflow de compilación Gradle en GitHub Actions.
2. **Apariencia, temas y shaders**
   - Temas Monet (`monet_light.attheme`, `monet_dark.attheme`, `monet_black.attheme`).
   - Shaders y efectos (`opexgram_fx_aurora`, `opexgram_portal_*`, `opexgram_shards_*`, `opexgram_tnt_*`).
3. **Utilidades principales**
   - Estimación de antigüedad de cuenta (`assets/opexgram/account_age_table.json`).
   - Exportación de chats (`com.opexgram.core.ChatExportService` + `assets/chatexport/`).
   - Renderizado matemático LaTeX (`ru.noties.jlatexmath`).
4. **Funciones de IA y voz**
   - OpexGram AI (Ask, Summary, Image, FactCheck, configuración de endpoint/API key).
   - Transcripción local ASR con Sherpa-ONNX (`com.k2fsa.sherpa`).
5. **Ajustes propios y extras**
   - Menú `Opexgram Settings`, backup/restore de ajustes, hápticos personalizados y créditos.
