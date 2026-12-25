<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Иконка Tap to Lock" />

  <h1>Tap to Lock</h1>

  <p>
    <strong>Ультралёгкий прозрачный виджет 1×1 для блокировки экрана Pixel (Android 14–18) с 0% фоновой нагрузки, нативным виброоткликом и дизайном Material 3 Expressive</strong>
  </p>

  <p>
    <a href="README.md"><strong>Read in English</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/tap-to-lock/releases/latest"><strong>Скачать APK</strong></a>
    &nbsp;•&nbsp;
    <a href="#преимущества">Преимущества</a>
    &nbsp;•&nbsp;
    <a href="#установка-и-настройка">Настройка</a>
    &nbsp;•&nbsp;
    <a href="#как-это-работает">Как работает</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-14%2B-3B63F6?style=flat-square&logo=android&logoColor=white" alt="Android 14+" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-6338E8?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Фон-0%25%20JIT-0F9D58?style=flat-square" alt="0% фона" />
    <a href="https://github.com/stonepulse/tap-to-lock/releases/latest"><img src="https://img.shields.io/badge/APK-1.8%20МБ-1E8E3E?style=flat-square" alt="APK 1.8 МБ" /></a>
  </p>
</div>

---

> **О проекте:**
> Большинство виджетов блокировки либо держат **AccessibilityService** включённым 24/7, либо вешают тяжёлые оверлеи поверх экрана, либо используют Device Admin (после которого телефон требует ПИН вместо отпечатка). **Tap to Lock** работает по схеме **JIT Ephemeral Accessibility**: сервис включается ровно на ~100 мс в момент нажатия по прозрачному виджету, гасит экран со штатной анимацией и сохранением биометрии и сразу самоуничтожается.

---

## Скриншоты

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/screen_main.png" width="270" alt="Главный экран Tap to Lock" />
      <br />
      <sub><b>Настройки (готово к работе)</b><br />Material 3 Expressive + Google Sans Flex, статус простоя и пресеты виброотклика</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/screen_setup.png" width="270" alt="Одноразовая настройка ADB" />
      <br />
      <sub><b>Одноразовая настройка через ADB</b><br />Копируемая команда — переживает перезагрузки и OTA Pixel</sub>
    </td>
  </tr>
</table>

---

## Преимущества

- **Честные 0% в фоне:** нет постоянно работающего `AccessibilityService`, нет foreground-сервисов, `WAKE_LOCK`, `AlarmManager` и `updatePeriodMillis="0"`. Телефон спокойно уходит в Deep Doze.
- **Сохраняет биометрию:** используется `GLOBAL_ACTION_LOCK_SCREEN`, поэтому отпечаток пальца, Face Unlock и Active Unlock работают штатно без ввода ПИН-кода.
- **На 100% невидимый масштабируемый виджет 1×1:** чистый XML `RemoteViews` с нулевой битовой памятью, без вспышки/ripple на первом тапе двойного нажатия и с удобной временной рамкой для размещения.
- **Без Shizuku, root и оверлеев:** в манифесте только `WRITE_SECURE_SETTINGS` и `VIBRATE`. Нет `INTERNET`, `SYSTEM_ALERT_WINDOW` и аналитики.
- **Переживает перезагрузки и обновления Pixel (OTA):** в отличие от Shizuku / Wireless Debugging, выданное один раз право `WRITE_SECURE_SETTINGS` сохраняется системой постоянно.
- **Бережно относится к другим сервисам Accessibility:** меняет строку `enabled_accessibility_services` точечно (добавляет и удаляет *только* свой компонент) и защищён watchdog-откатом на 1.5 секунды — соседние сервисы не сбрасываются.
- **3 нативных пресета виброотклика Pixel:** аппаратные примитивы (`PRIMITIVE_CLICK` + `PRIMITIVE_TICK`) с учётом системной интенсивности и запуском через `USAGE_ACCESSIBILITY` (Android не отбрасывает их как фоновые):
  - **Клик:** лёгкий одиночный «тук» (~60 мс, системный token 12).
  - **Открытие:** точный отклик разблокировки Pixel — `TICK → 52 мс → CLICK` (token 9).
  - **Замок:** зеркальная защёлка — `CLICK → 38 мс → TICK` (успевает полностью до погасания экрана).
- **Двойной тап по умолчанию:** защищает от случайных нажатий при свайпах (переключается на мгновенный одинарный тап).
- **Material 3 Expressive и два языка:** динамические цвета обоев, системный вариативный шрифт **Google Sans Flex** (с оптической коррекцией `GRADE=-25` в тёмной теме), русский и английский языки и монохромная иконка под Pixel Themed Icons.

---

## Установка и настройка

1. Скачайте свежий APK из [GitHub Releases](https://github.com/stonepulse/tap-to-lock/releases/latest) и установите.
2. Выдайте разрешение **один раз** через ADB с ПК или локальный aShell:

   ```bash
   adb shell pm grant com.pavel.taptolock android.permission.WRITE_SECURE_SETTINGS
   ```

   *(Если на сторонней установке включён блок Restricted Settings, дополнительно выполните `adb shell appops set com.pavel.taptolock ACCESS_RESTRICTED_SETTINGS allow`.)*

3. Откройте **Tap to Lock**, при желании включите **Показать контур виджета**, нажмите **Добавить виджет 1×1 на экран**, разместите/растяните его и выключите контур.

**Полный и чистый откат:**

```bash
adb uninstall com.pavel.taptolock
```

Удаление приложения автоматически отзывает `WRITE_SECURE_SETTINGS` и не оставляет следов в системе.

---

## Как это работает

```text
Прозрачный виджет 1×1 (двойной тап)
  → LockTapReceiver (FLAG_RECEIVER_FOREGROUND, не экспортирован)
  → JitLockController (добавляет ТОЛЬКО наш сервис в enabled_accessibility_services)
  → EphemeralLockService.onServiceConnected() (~80–120 мс)
      • Проигрывает нативный пресет виброотклика Pixel (USAGE_ACCESSIBILITY)
      • Вызывает performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
      • Удаляет ТОЛЬКО свой компонент и вызывает disableSelf()
  → 0% фона, биометрия сохранена
```

> **Про расширенную защиту (Advanced Protection Mode):** если на Android 17+ включён режим *Advanced Protection*, система глобально блокирует сторонние сервисы Accessibility (`DISALLOW_NON_TOOL_ACCESSIBILITY_SERVICES`), поэтому в этом режиме приложение работать не сможет.

---

## Сборка из исходников

Требуется JDK 17+ и Android SDK 36.

```bash
./gradlew assembleRelease
```

Для подписи своим ключом укажите `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` и `RELEASE_KEY_PASSWORD` в `local.properties` (файл исключён из git). Релизный APK подписан по схеме v3 (RSA 4096 бит) и выровнен под 16 KB page size.

---

## Лицензия

Распространяется под лицензией [MIT](LICENSE).
