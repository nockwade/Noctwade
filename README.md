<p align="center">
  <img src="docs/images/noctwade.png" width="100%" alt="Noctwade — Android / sing-box">
</p>

<p align="center">
  <strong>Прокси-клиент для Android с избранными серверами, маршрутизацией по приложениям и своими темами.</strong><br>
  Android 7.0+ · Лицензия <a href="LICENSE">GPL-3.0</a> · Неофициальный форк <a href="https://github.com/throneproj/ThroneForAndroid">ThroneForAndroid</a> · Создан с помощью ИИ
</p>

<p align="center">
  <strong><a href="https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-arm64-v8a.apk">Скачать 2.1.2 · ARM64</a></strong>　·　<a href="https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-universal.apk">Универсальный APK</a>　·　<a href="https://github.com/nockwade/Noctwade/releases/latest">Все файлы</a>　·　<a href="#english">English</a>
</p>

<p align="center">
  <a href="docs/images/home.png"><img src="docs/images/home.png" width="29%" alt="Главная: подключение, трафик и выбранный сервер"></a>&nbsp;
  <a href="docs/images/servers.png"><img src="docs/images/servers.png" width="29%" alt="Панель серверов: подписки, поиск и избранное"></a>&nbsp;
  <a href="docs/images/themes.png"><img src="docs/images/themes.png" width="29%" alt="Темы и персонализация: выбран тёмный «Аметист»"></a>
</p>

<p align="center"><sub>Главная · Серверы · Темы — снимки с телефона, тема «Аметист». Названия и данные подписок заменены примерами.</sub></p>

## Какой файл скачать?

| Устройство | APK 2.1.2 | Размер |
| :--- | :--- | ---: |
| Большинство современных телефонов | **[ARM64](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-arm64-v8a.apk)** | 48,4 МиБ |
| Не знаете архитектуру | **[Универсальный](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-universal.apk)** | 110,6 МиБ |
| Телефон с 32-битной системой ARM | [armeabi-v7a](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-armeabi-v7a.apk) | 48,8 МиБ |
| Эмулятор или Chromebook на x86-64 | [x86_64](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-x86_64.apk) | 50,7 МиБ |

**Первый запуск.** Установите APK, нажмите **+** и добавьте собственный профиль или подписку. Выберите сервер и нажмите кнопку подключения. В режиме VPN Android запросит разрешение. Noctwade не предоставляет серверы или подписки.

**Обновление.** Сначала экспортируйте профили и настройки. Поверх релизной 2.0.6 с той же подписью можно установить новый APK без удаления. Noctwade и Throne устанавливаются отдельно. В 2.1.2 отключено облачное копирование данных приложения: на Android 7–11 используйте ручной экспорт, на Android 12+ также доступен прямой перенос между устройствами. Старые копии автоматически не удаляются.

## Изменения 2.2.0

[Описание локальной версии](CHANGELOG.md). Ссылки на скачивание выше относятся к опубликованной версии 2.1.2.

## Что нового в [2.1.2](https://github.com/nockwade/Noctwade/releases/tag/v2.1.2)

- **Избранное.** Нажмите ★ у сервера, затем звезду рядом с поиском. В списке останутся отмеченные серверы из всех групп. Проверка пинга учитывает фильтр.
- **Подписки.** Свёрнутые группы запоминаются. Поиск временно раскрывает совпадения. В меню **⋯** можно редактировать группу или выбрать «Обновить и показать изменения» без постоянных уведомлений.
- **Подключение.** В новой базе Throne появились IKEv2, Kill switch и составные тесты. Встроены наборы правил для маршрутизации.
- **Оформление.** Можно задать два цвета по RGB или HEX. Во время проверки группы виден короткий счётчик, а не обрезанная подпись.

[История версий](CHANGELOG.md) · [Отличия от оригинала](CHANGES.md) · [Исходники ядра](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/ThroneCore-source.zip)

## Настроить под себя

**Маршрутизация.** В разделе **TUN / VPN → Режим VPN для приложений** выберите приложения. Если включён «Обход», они будут подключаться напрямую, иначе только выбранные приложения пойдут через VPN. Профили маршрутизации можно импортировать и экспортировать.

**Темы.** В меню **Темы и персонализация** доступны 12 палитр, светлый и тёмный режим, собственные градиенты и фоны. Для импорта ZIP откройте **Фон → Пакеты тем**. На Android 13+ можно добавить собственный AGSL-шейдер во вкладке **Нимб**.

| Для авторов | Описание | Пример задания для ИИ |
| :--- | :--- | :--- |
| Темы и фоны | [Формат пакета](THEME-PACKS.md) | [Создать тему](docs/prompts/theme-pack-prompt.md) |
| Нимб кнопки | [Руководство по AGSL](HALO-SHADERS.md) | [Создать шейдер](docs/prompts/halo-shader-prompt.md) |

Пакеты с персонажами в приложение не входят. Используйте только свои материалы или те, на использование и распространение которых у вас есть права.

<details>
<summary><strong>Как проверить подпись и что делать, если APK не устанавливается</strong></summary>

Скачивайте файлы только со [страницы релизов Noctwade](https://github.com/nockwade/Noctwade/releases). Сравните SHA-256 файла с [SHA256SUMS](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/SHA256SUMS) для той же версии. Отдельно проверьте сертификат через Android SDK Build Tools:

```sh
apksigner verify --print-certs Noctwade-2.1.2-arm64-v8a.apk
```

SHA-256 **сертификата**, который проверяет и встроенный обновлятор:

```text
65c97c27b88e53e24c60e1b4d6b62224a125d0f01cdcda0c847662b4a7f3e319
```

При несовпадении подписи не устанавливайте файл. Проверьте версию Android, полноту загрузки и архитектуру устройства. Если установлена тестовая версия с другой подписью, сначала экспортируйте профили и проверьте, что копия сохранилась. Такие версии нельзя обновить поверх существующей установки.

</details>

## English

**Noctwade** is an unofficial Android proxy client based on [ThroneForAndroid v2.2.0](https://github.com/throneproj/ThroneForAndroid/releases/tag/v2.2.0) and sing-box. It is not affiliated with or supported by Throne or SagerNet. Built with AI assistance, licensed under GPL-3.0. No subscription or servers are included. The screenshots above were captured on a phone using the Amethyst theme. Server names and subscription details have been replaced with sample data.

[Download ARM64](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-arm64-v8a.apk) · [Universal APK](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/Noctwade-2.1.2-universal.apk) · [All releases](https://github.com/nockwade/Noctwade/releases) · [Checksums](https://github.com/nockwade/Noctwade/releases/download/v2.1.2/SHA256SUMS)

Install on Android 7.0 or newer, tap **+** to add your profile or subscription, select a server and connect. Star individual servers, filter favorites across groups, review subscription changes and configure per-app routing. Choose a palette or import [your own theme](THEME-PACKS.md) or [halo shader](HALO-SHADERS.md). Only share artwork you have permission to distribute.

Export your profiles before upgrading. Android cloud backup is disabled for the app; direct device transfer is available on Android 12+. The package is `com.noctwade.android`. Check the APK against `SHA256SUMS` and the certificate fingerprint above. A build signed with a different key cannot update an existing installation.

## Лицензия и авторство

Noctwade — **неофициальный форк** [ThroneForAndroid](https://github.com/throneproj/ThroneForAndroid/tree/0da491bdf097a653506aa100a04385a91b1cc3b9). Авторы Throne и SagerNet его не поддерживают. Не направляйте им отчёты об ошибках этого форка. Изменения распространяются на условиях GNU GPL v3.0. У сторонних компонентов свои лицензии.

[LICENSE](LICENSE) · [AUTHORS](AUTHORS) · [Сторонние материалы](THIRD-PARTY.md) · [README оригинала](README.upstream.md)

## Made with AI / Создано с помощью нейросетей

This fork was developed with heavy use of AI assistants (an AI coding assistant, Claude Code, and an AI image generator for some artwork). Code and assets have been checked by builds and automated tests only, **not by an independent security audit and not extensively on real devices**. Review the source before trusting it with anything sensitive.

Проект создан с активным использованием нейросетей (ИИ-помощник для кода, в том числе Claude Code, и генерация части изображений). Проверка выполнялась сборкой и автотестами; независимого аудита безопасности не было.

## Credits / Участники

- **[nockwade](https://github.com/nockwade)** — maintainer and author of Noctwade.
- **Claude (Anthropic)** and **Codex (OpenAI)** — AI assistants used to write and check code and assets; they are tools, not independent authors, and their output was directed and reviewed by the maintainer.
- **[throneproj / Throne](https://github.com/throneproj/ThroneForAndroid)**, **SagerNet / NekoBox** and the upstream contributors — the original application (GPL-3.0); see [AUTHORS](AUTHORS) and the git history.

## Build from source / Сборка

Requirements: JDK 17+ (21 used), Android SDK 36 (target 35), Go (see `core/go.mod` of the core) for the core library.

1. Build the core: the app embeds `ThroneCore.aar` (Go, gomobile, targets `android/arm64,android/arm,android/amd64`) built from [throneproj/Throne](https://github.com/throneproj/Throne) at the commit in `THRONE_CORE_REF` of [nb4a.properties](nb4a.properties), see the `.github/actions/throne-core` action. Place the result at `app/libs/ThroneCore.aar`.
2. Generate `app/src/main/assets/schema` (sing-box schema), `routeprofiles`, `rule-sets` (`buildScript/fetch_rulesets.sh`) and `sb-dashboard` like `.github/actions/*` does.
3. Build:

```
./gradlew app:assembleOssRelease
```

Signing: set `SIGNING_KEYSTORE_B64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` (see `buildSrc`); pin the updater with `-Pthrone.updateSignerSha256=<cert sha256>`.

### Corresponding source of the core

The APK uses the **unmodified** [throneproj/Throne](https://github.com/throneproj/Throne) `core/` at `b029b56ab1bc08a4cd07dca195495d548f42f381` (sing-box v1.15.0-beta.6 via `throneproj/sing-box` `7d5e7e22a5df`; see `core/go.mod`). For the local 2.2.0 build, use [script/build_android.sh](https://github.com/throneproj/Throne/blob/b029b56ab1bc08a4cd07dca195495d548f42f381/script/build_android.sh) from its matching `ThroneCore-source.zip` (GPLv3 §6): the ARMv7 link runs separately with `-debugtramp=2`, keeping the release's protocol tags.

## Disclaimer

Provided "as is", without warranty (GPLv3 §15–16). For research and lawful use only; you are responsible for how you use it. See also the disclaimer in the [upstream README](README.upstream.md).
