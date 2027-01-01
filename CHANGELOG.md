#### 2.2.0

**Noctwade · 31.12.2026**

* Сборка 120004 (01.01.2027): автоматический и ручной пинг на главной используют URL-тест активного соединения вместо проверки доступности сервисов. При смене соединения старый ответ отбрасывается.
* Анимация кнопки подключения синхронизирована с экраном. В экономном режиме сохраняется обратная связь при подключении, но не постоянное движение в покое.
* Зависимые параметры выглядят приглушёнными, пока функция отключена. После включения восстанавливается полная яркость.
* Локальная сборка 120003 (01.01.2027): значок пакета и служб — цветной PNG «Лунное озеро». Убрана «Классика», прежний ярлык переключается на новый значок.
* При первом запуске — отдельный экран выбора HWID с анимациями появления и закрытия. Предыдущий ответ сохраняется.
* Каждая подписка получает отдельную группу. После первой успешной загрузки серверов пустая начальная группа удаляется. Группы с профилями и изменёнными настройками сохраняются.
* Бета 120002: убрано второе изображение в карточке уведомления; значок пакета сменён на отдельный ресурс «Лунного озера».
* Сборка 120001: уведомления используют цветной значок «Лунное озеро» для карточки и отдельную одноцветную маску из графики лаунчера для строки состояния. Итоговый вид зависит от Android.
* Обновление поверх локальной 2.1.3: сохранены «Лунное озеро», нимбы, персонализация и «Классика». В уведомлении и плитке быстрых настроек теперь луна со звездой и отражением.
* В компактном режиме без диалога остаются состояние подключения, подсказка и таймер сеанса. При возврате из меню главная не запускает повторную анимацию появления. Панель сервера больше не обрезается по границе отступа, флаг не дублируется в названии.
* База ThroneForAndroid 2.2.0, ядро b029b56a. Добавлены Tailscale, NetBird, SSTP, Sudoku, экспериментальный режим Root и действия при смене сети.
* В тестах URL и автовыборе — проверка зависаний. Автовыбор учитывает проверки сервисов, его можно указать в правилах. Маршруты поддерживают Endpoints, множественное выделение, свой DNS и порядок правил DNS.
* WireGuard и WARP MASQUE: отдельный профиль для рукопожатия. Экспорт WireGuard и AmneziaWG в .conf, загрузка ключей и сертификатов из файлов, Camouflage для OpenConnect.
* Перенесены исправления Kill switch, VPN, исключённых приложений, запуска Xray, сохранения черновиков при повороте и поддержки 32-битного ARM.
* Перед установкой экспортируйте резервную копию. База обновляется с версии 23 до 26. Не устанавливайте старый APK поверх новой базы.

#### 2.1.3

**Noctwade · 31.12.2026**

* Новая тема «Лунное озеро», лунная кнопка подключения и обновлённые нимбы.
* Более спокойные градиенты, однотонные меню и уточнённое описание Kill switch.
* Новая иконка по умолчанию. Прежняя доступна в персонализации как «Классика».
* Миграция профилей не требуется.

#### 2.1.2

**Noctwade · 22.12.2026**

* Избранное по всем подпискам, сохранение свёрнутых групп и разовый отчёт об обновлении.
* В приложении отключено автоматическое облачное резервное копирование. Перед сменой устройства экспортируйте профили.
* На странице проекта — снимки с телефона с обезличенными данными и инструкции по установке.

- Exclude private app data (including profiles, subscription URLs and database WAL) from Android Auto Backup. Direct Android 12+ device transfer and manual export remain available. On Android 7–11 use manual export.
- Accept single-rule RoscomVPN profiles: DNS hijacking is now generated separately by Throne. Empty imports remain rejected.
- Group checks show one compact progress counter, with a full spoken description for screen readers.
- Explicit subscription change reports work even with automatic popups off. Favorite changes animate only the star (150 ms) and respect reduced motion.
- Jump directly to the group editor from Servers. Settings search includes Kill switch. Retain the 64 Mi code-point Clash document limit.
- Manual import: replace retired Juicity with IKEv2.
- Servers: star a server to pin it in its own group, filter favorites across groups and search inside favorites. Folds persist across launches; filtered lists reveal matches without changing saved folds. Group ping follows the active filter. Group menu: update with a change report. Progress updates no longer restart the fold animation.

* Based on Throne for Android 2.1.2 (5501bf32), including IKEv2, kill switch, compound tests and bundled routing sets.
* Noctwade: subscription and group headers in Servers stand apart from the servers: an accent edge and tint, an icon tile (subscription or folder) and more room above each group
* Noctwade: Home no longer shows the previous server for a moment when connecting after choosing another one

* Noctwade: the connect button and its halo no longer shrink under the finger
* Noctwade: switching light / dark / system or a colour theme starts at once (no wait for the pill): the new look opens in a smooth anti-aliased circle with a soft ring in the new accent colour, and the pill finishes its slide in the new look; taps during the change never stack a second circle on the first — going back closes the circle again, any other choice follows when it has finished
* Noctwade: the server card on Home shows only the protocol, not the subscription's name again
* Noctwade: a new rename dialog for groups: a rounded field, a short hint when the name is empty, Cancel and a filled Save
* Noctwade: no white glints or sweeping light stripes on the built-in halos (Celestial, Runes, Star crown); highlights stay in the halo's own colours
* Noctwade: custom theme colours are picked freely like in a paint program (saturation / brightness plane, hue bar, R/G/B, hex) for both the main and the second colour; the theme uses the nearest of 426 colours
* Noctwade: subscription entries that are only headings (a made-up address such as "flozvpn", 0.0.0.0 or port 1, often with a made-up SNI) import without warnings and show as headings in the server list; they are not pinged, picked or counted
* Noctwade: characters from any theme pack are now the same height on Home, from the top of the head to the feet, whatever else the picture holds (a halo, a raised weapon, a big tool, empty margins); the head is found in the picture automatically
* Noctwade: with the interface hidden the character's head sits right under the connect button and in the middle of the screen, so the button never covers her face


**ThroneForAndroid 2.1.2**

* Add IKEv2 profiles
* Add Kill switch **1**
* Add Compound test **2**
* Rework navigation **3**
* Add a filterable list of all groups when the tabs don't fit
* Add Go to running profile to the stats bar menu
* Bundle the built-in routing profiles' rule-sets
* Import AmneziaWG, WARP, MASQUE, Hysteria2 realm and Mieru config links
* Support multi-peer WireGuard, Snell 5 and Clash proxy providers
* Add a first packet fragment preset to Mieru
* Update sing-box, Xray, Mieru and Go
* Fix the VPN freezing at screen off on Huawei devices
* Fixes and Improvements

**1**:
In VPN mode, blocks all traffic outside Throne, even with no profile on, until turned off.

**2**:
Runs the URL test, service check and speed test in turn, each on the profiles that passed the one before.

**3**:
Backup & restore replaces Tools in the drawer, and the Routing screen has Add and Update menus.

#### 2.1.1

* Add Use network gateway to SOCKS profiles **1**
* Add Bypass WARP as a routing rule outbound **2**
* Allow Xray configs as routing rule outbounds
* Import several files or zips at once and open .ovpn and .conf files with Throne
* Allow importing and moving profiles into subscription groups
* Accept .json rule-sets
* Add Traffic to Show in rows
* Show the node of WARP endpoints and filter the finder by node
* Retry the WARP endpoint finder with longer timeouts when it finds nothing
* Mark URL tests taken while the network was down as Unknown
* Improve the subscription card and allow hiding it
* Update sing-box
* Fix speed test upload showing -0.01Kbps through Xray profiles
* Fixes and Improvements

**1**:
Connects to the current network's gateway, e.g. a phone sharing its hotspot with Allow connections from the LAN on.

**2**:
Like Proxy, but skips WARP while it is on.

#### 2.1.0

* Add WARP endpoint finder **1**
* Add resolver scan for DNS tunnels **2**
* Add IP lists as a server address source **3**
* Add sign-in prompt for OpenVPN and OpenConnect **4**
* Add country filter to subscriptions **5**
* Rework the subscription card **6**
* Choose which test results a group shows and clear them by kind
* Add a list editor for DNS servers
* Simplify Auto Selector settings
* Reduce battery usage while the screen is off
* Remove Juicity
* Keep only the Persian, Russian and Simplified Chinese translations
* Update sing-box and Go
* Fix Use proxy requests going direct when the mixed inbound is disabled
* Fix WARP through an Xray VLESS profile dropping connections
* Fixes and Improvements

**1**:
In a WARP profile's editor, searches for an endpoint that works on your network.

**2**:
In a DNSTT, MasterDNS or XDNS profile's editor, scans an IP list for resolvers that relay the tunnel.

**3**:
IP lists are managed from the Routing menu. A profile can take its server address from one, e.g. a scan's results.

**4**:
A notification asks for the one-time password or other answer the server requests while connecting.

**5**:
Set Countries in the group's settings, e.g. HK,JP to keep only those or !RU to remove one.

**6**:
The card shows only the group name. Provider info and announcements moved to Subscription details, with a dot for a new announcement.

#### 2.0.7

* Add Service check **1**
* Add Route path lookup to routing profiles **2**
* Add priority tiers and learning from real connections to the Auto Selector **3**
* Add hop-by-hop chain testing and allow an Auto Selector as a chain hop
* Add profile pinning
* Add QR code sharing for multiple profiles
* Add QUIC Opener **4**
* Add TLS fragmentation for WARP registration
* Add basic subscription filters
* Allow multiple DNS servers, queried together
* Use MTU 1280 for WireGuard files without an MTU
* Improve XHTTP and Clash import compatibility
* Update sing-box and Xray
* Fix subscription traffic not showing without a total
* Fixes and Improvements

**1**:
Checks which AI, streaming and social services work through a profile and what kind of IP it exits from.

**2**:
Shows which rule and outbound an app, domain or IP would take.

**3**:
With Choose set to In priority order, the selector stays on the highest tier that has a working profile, e.g. a preferred group first and another as fallback.

**4**:
Helps HTTP/3 profiles (MASQUE, Hysteria2, TUIC) on networks that block QUIC by its first packet.

#### 2.0.6

**New in Noctwade / Новое в Noctwade**

* Noctwade: install fix for phones whose installer refused 2.0.5 as "incompatible with your phone" (HyperOS, POCO X6 Pro): the default launcher icon alias no longer carries its own icon and label
* Noctwade: the halo can be turned from any side of the ring (a scrolling parent no longer takes the drag at the left and right)
* Noctwade: the white highlight on the connect button and the bright spot in the classic halo are gone
* Noctwade: a full RGB colour picker for gradient colours (plane, hue bar, R/G/B, hex)
* Noctwade: turn the halo by hand like a spinner
* Noctwade: with character dialogues off the box is gone and the status sits under the button
* Noctwade: the connection comes back after the app restarts itself (backup restore, reset, log level)
* Noctwade: new setting "Block traffic while switching servers" (off by default)
* Noctwade: pick several servers and ping only them
* Noctwade: an optional universal APK for people who are not sure which file fits their phone
* Noctwade: a "hide the interface" button in the top bar of Home (left of +): everything fades out and stops taking touches, only the wallpaper, the character, her dialogue box, the connect button with its halo, the menu button and the app name stay: she grows to fill the screen, her text sits on a dark fade along the bottom of the screen like in a visual novel, the connect button stays in place, and the button slides into the corner where + was; the icon becomes an eye, tap it (or Back) to bring everything back smoothly. It can be switched off in Themes › More › Home screen
* Noctwade: on the first start a banner says that HWID is off and subscriptions need it, with "Turn on" and "Later"

**From Throne 2.0.6 / Из Throne 2.0.6**

* DNS tunnels: DNSTT / VayDNS, MasterDNS / StormDNS and XDNS (see the [Throne documentation](https://throneproj.github.io/advanced/dns_tunnels/))
* mKCP transport in Xray
* S3 storage for XDRIVE
* Improved WARP MASQUE over HTTP/3
* Updated sing-box, Xray and Go
* Fixed: the log export crashing in a loop
* Other fixes and improvements

Noctwade 2.0.5-pre.2 (beta) was published before this release; everything in it is part of 2.0.6.

#### 2.0.5

**New in Noctwade / Новое в Noctwade**

* **Themes**: 12 colour themes plus your own colours (accent + second colour from a 36-swatch palette, saved for reuse); appearance Light / Dark / System; the new look spreads in a circle from the tapped control
* **Backgrounds**: theme gradient, your own 2–4 colour gradients, a picture from the gallery, or backgrounds from theme packs
* **Theme packs** (.zip): backgrounds, characters with animated sprites and a dialogue box on the home screen (status, timer, lines in the character's voice) and halos for the connect button; any background works with any character; a long press deletes a single entry (format: THEME-PACKS.md, AI prompt: docs/prompts/theme-pack-prompt.md)
* **Button halo**: the animated ring around the connect button — Classic, Rings, none, built-in shader halos, halos from packs and your own **AGSL shaders** (Android 13+): import one .agsl, a .zip of many, or a whole pack from the last "+" tile; shaders are checked on import and the compiler message is shown on errors; in-app guide with an AI prompt that can be copied or shared (HALO-SHADERS.md, docs/prompts/halo-shader-prompt.md)
* **17 app icons** to choose from
* New personalization screen: four tabs (Themes, Background, Halo, More), tile grids with a check on the chosen item, choices apply instantly without reloading the screen
* One card style for every dialog, including the text-field and multi-choice dialogs in Settings; settings screens grow out of the tapped menu tile; smoother start of the home screen; softer screen and menu animations
* Clearer light theme: cards, buttons and switches no longer blend into the page
* Routing profiles: import from a JSON file or the clipboard, export to a file or as JSON; per-app routing exports / imports its list (JSON file or clipboard)
* When another app holds the local proxy port, Noctwade moves to a free port instead of failing to start
* The in-app updater reads `noctwade-update.json` (and still `throne-update.json`)

**From Throne 2.0.5 / Из Throne 2.0.5**

* Per-group routing profiles: a group can connect with its own routing profile (group settings)
* Routing profile import from subscriptions (Happ format); DNS settings from the subscription are never used
* AmneziaWG mode for WARP
* Compact profile rows and compact group cards (Settings › Appearance)
* Allow apps to bypass VPN (Settings › General, off by default)
* Exclude countries in the Auto Selector: `!RU` uses every country but Russia; the Auto Selector starts as soon as enough profiles work
* Reconnect to the replacement when a subscription update removes the running profile
* Clear test results and Clear traffic statistics in the profile menu; Xray logs in the app log
* sing-box core updated (`throneproj/Throne` core `36b6bc4`)

**Fixes / Исправления**

* Buttons turned the stock purple after switching between light and dark until the next theme change
* Theme switching was slow; Dark → System on a dark phone needed two taps and blinked; fast switching could leave the wrong light/dark look
* A thin line flickered across the home screen with theme-pack backgrounds; a faint stripe came and went on the animated background
* The connect button jumped when a character's line took three or four rows
* A bright smear on character tiles; backgrounds and characters blinked when switched
* Halo animations around the button stopped when interface animations were off
* App icon: the app could open only "App info" after an update (no enabled launcher entry)
* Halo shader import failed for files over 48 KB (limit now 256 KB)
* From Throne: Xray profiles stalling for about a minute after a network change, Xray XHTTP connection leak, connections not recovering after a network loss, AmneziaWG on devices with UDP GSO, the per-app proxy switch not turning off
#### 2.0.4

* **Noctwade (unofficial fork)**: new glass interface with 14 themes, wallpapers and a redesigned home screen
* Noctwade: server list as a bottom sheet, sorting, country flags, ping quality indicator
* Noctwade: shared DNS tab (Cloudflare / Google / Quad9 / manual) replaces per-routing-profile DNS
* Noctwade: route templates with OutIP and RoscomVPN rule-sets; app routing hides system apps by default
* Noctwade: random login/password for the local mixed proxy on first launch
* Noctwade: sing-box core 1.15.0-alpha.13, builds for arm64-v8a / armeabi-v7a / x86_64, signed with the Noctwade release key
* Add DNS settings to routing profiles **1**
* Add enable/disable toggle for route rules
* Extend the Multiplex preset and allow custom per-profile Multiplex settings **2**
* Update Xray and add XDRIVE transport **3**
* Share WebDAV backups with Throne desktop **4**
* Add Resolve domain to the profile menu and resolve through the core
* Improve performance with large profile lists, search, subscriptions and logs
* Make cloning a remote routing profile create a local copy **5**
* Move Speed test current connection to the stats bar's long-press menu
* Update sing-box
* Fix rule-set list crash on older devices
* Fix subscription updates failing while disconnected in Proxy mode
* Fix AmneziaWG on devices with UDP GSO
* Fix status bar exit country differing from the IP & country test
* Fixes and Improvements

**1**:
A routing profile can use its own remote and direct DNS servers instead of the ones in Settings › DNS.

**2**:
Multiplex in a profile is now Keep default, On, Off or Custom. Custom gives the profile its own mode (max streams or max connections), padding and TCP Brutal speeds. Xray Multiplex adds max connections, XUDP concurrency and UDP/443 handling.

**3**:
For security reasons, XDRIVE profiles have no share link; import the server's JSON configuration instead.

**4**:
WebDAV backups now use the same backup list as Throne desktop, so backups from all your devices show up together with their device, platform, app version and contents. Backups can be deleted from the list, downloads are checked against it, and each device can be given a name in WebDAV settings.

**5**:
Every update of a remote routing profile replaces its rules, so edits made to it are lost. Its clone is a local copy that is never updated and keeps your edits.

#### 2.0.3

* Add multi-group Auto Selector **1**
* Add input validation to editors and imports **2**
* Add live graphs
* Add core performance profiling in Settings › Diagnostics
* Add log filter
* Add TLS and HTTP version settings for subscriptions
* Add per-subscription update interval
* Add persistent group sorting
* Add TLS fragment options to route rules
* Add cipher suites and the unsafe fingerprint
* Add AmneziaWG QUIC signature generator
* Allow customizing the exit country lookup **3**
* Keep route rules attached to subscription profiles after updates
* Remove Xray forced deprecations
* Fix Auto Selector with Xray profiles
* Fix subscription auto-update after reboot
* Fix subscription URLs with credentials
* Fix TUIC and Hysteria2 link import
* Fix dashboard on older WebView versions
* Fix WireGuard startup memory usage
* Fixes and Improvements

**1**:
An Auto Selector can now track several groups at once.

**2**:
Editors now point out invalid fields, and imports report what was skipped. Extra Core, Chain and Auto Selector profiles are no longer imported.

**3**:
The exit country lookup can be turned off or switched to another service in Settings › Testing.

#### 2.0.2

* Add sing-box dashboard, bundled and enabled by default **1**
* Add automatic Xray geo asset download (geoip.dat / geosite.dat)
* Add subscription info card to subscription groups
* Add include/exclude name filters to subscriptions
* Add network type (Wi-Fi / mobile data) and metered network conditions to route rules
* Add package name regex and "Unknown apps" to route rules
* Add exit IP and country to the status bar
* Add ECH support for Xray and `ech=` share links
* Add certificate SHA-256 pinning
* Allow connecting without rule-sets that could not be downloaded **2**
* Allow editing the running profile
* Allow changing the DNS inbound port
* Make the system HTTP proxy optional and off by default **3**
* Enforce go Tun stack **4**
* Skip unsupported nodes on import
* Fix URL test with Xray balancer configs
* Fix log level setting being ignored
* Fix ECH DNS loop
* Fix XHTTP/TLS share link import
* Fix IPv6 FakeIP range
* Log URL test errors
* Use a monochrome notification icon
* Fixes and Improvements

**1**:
The in-app Clash panel is replaced by the official sing-box dashboard, served by the core's sing-box API (Settings › Core). It ships with the app and opens from the side menu while connected.

**2**:
When a connection fails because remote rule-sets cannot be downloaded, Throne offers to connect without them. They are then downloaded through the proxy and kept for later connections.

**3**:
The local mixed inbound used to be set as the VPN's system HTTP proxy automatically. It is now a separate switch in Inbound settings, off by default, and unavailable while inbound authorization is on.

**4**:
As on desktop, the go Tun stack of sing-box replaces the system/gVisor stacks, giving better performance and fewer compatibility issues.

#### 2.0.1

* Fixed DNS issues and updated the Throne kernel. (Thanks @Mahdi-zarei)
* Completed i18n.
* Fixed some UI issues.

#### 2.0.0

**ThroneForAndroid v2.0.0 — A New Chapter 🚀**

We are thrilled to announce **v2.0.0**, a milestone release that brings a fundamental architectural shift and deep convergence with the **Throne Desktop** ecosystem.

By transitioning to the unified `throneproj/sing-box` core, this version addresses long-standing legacy limitations, resolves numerous open feature requests, and paves the way for seamless cross-platform feature parity.

**🌟 What's New & Major Highlights**

**1. Architectural Evolution: Core Convergence**
* **Unified Core Logic:** Ported core features directly from Throne Desktop, including embedded Xray support, native speed testing (`urlTest`), and advanced protocol routing.
* **Streamlined Migration:** Re-implemented data nodes and parsing logic to align with Throne Desktop, paving the way for smooth profile import/export between devices.

**2. Cleaner Architecture & Feature Deprecations**
* **Plugin System Removal:** Legacy NekoBox plugins have been officially deprecated and removed. With our comprehensive built-in core capabilities, external plugins are no longer necessary, drastically reducing maintenance overhead and improving security.

**3. Android-Native Enhancements**
* Maintained Android-exclusive workflow essentials such as **Per-App Proxy / Bypass Rules**.
* Preserved the intuitive mobile UI while running a desktop-grade networking engine under the hood.

**⚠️ Important Breaking Changes & Migration Notes**

* **New Signing Key & Package Conflict:** Starting with v2.0.0, release APKs are signed with a new signing key to mark a clean separation from pre-v2 builds. Since the package name remains `com.nb4a.throne`, installing v2.0.0 directly over a pre-v2 release will trigger a signature conflict error. **You must uninstall the older release before installing v2.0.0.**
* **Dual Installation & Migration Tip:** If you need to keep your old configuration accessible side-by-side during the migration, the legacy preview debug builds do **not** conflict with the new release key. You can download the last legacy debug APK from [GitHub Actions Run #34730820603](https://github.com/throneproj/ThroneForAndroid/actions/runs/34730820603) to run both versions simultaneously and export your profile details.
* **Config Reset:** Due to sweeping changes in config parsing and node structures, legacy local configurations will not auto-migrate. Please re-import your subscription/profiles upon upgrading.
* **Network Stack Recommendation:** System stack (LWIP/System) is currently undergoing refinement. We strongly recommend using **`gvisor`** as your primary TUN network stack in this release for optimal stability.

**Acknowledgments**

A massive thank you to all contributors and community members for testing, reporting issues, and helping us shape the future of **ThroneForAndroid**!

#### 1.6.4

* 手动颜色主题加入了纯白/暗夜模式，并兼容OLED开关开启纯黑版本
* 主题修改即时生效
* 支持订阅并发更新
* 合并了Own v2.6.0中IPv6等多项修复性改进

#### 1.6.3

* 增加了`OLED暗色模式`
* **尝试**吸纳了[OwnBox v2.5.0](https://github.com/Own716/OwnBoxForAndroid)中对Snell、TLS分片、Hysteria等多项修复性改进

T4A更新至此，已经积累了大量改动。为了确保不因为配置残留导致的异常，本次更新上移了软件版本号。
这意味着：
* 更新后你的订阅和规则会丢失，请**提前导出备份文件**！
* 退回老版本必须卸载重装。

#### 1.6.2

* 修复了关于页URL问题

#### 1.6.1

* **加入了`XHTTP`支持**
* 加入了`自定义图标`功能 **1**
* 修复了切换UI有概率闪退的bug
* 调整了UI细节
* 调整了副版本命名格式：`pc[当前对齐的Throne版本号]-[基于此第几次修改]`

**1**:
受限于Android应用规范，图标替换以创建快捷方式的方式实现。

#### 1.5.11

* 改进了`授权协议`的UI
* 此release标志着新Action工作流运行成功

#### 1.5.10

* 修复了`链式代理`相关的节点切换导致的闪退问题
* 修复了关于页的UI逻辑问题
* 规范LICENSE为`GPL v3.0`正文本身
* 完善了日志记录

🎉ThroneForAndroid（T4A）已正式转移至 `throneproj` 组织名下！ 🚀

即日起，T4A 将作为 Throne 生态的官方 Android 客户端 开展后续迭代。我们将与桌面端进一步紧密协同，持续推进跨平台功能对齐与优化，为大家带来更加统一、丝滑的使用体验。特别感谢 Throne 开发组与社区每一位小伙伴的支持！

#### 1.5.9

* 同步了Throne v1.2.4的`URL 测速`解决方案
* 移除了TCPing和ICMPing代码残留

#### 1.5.8

* 修复了路由资源更新toast不显示的问题
* 改进了OpenSpec执行效率

#### 1.5.7

* 新增了WireGuard协议支持

#### 1.5.6

* 优化了 `扫描二维码` 页面布局，加入了从相册导入的功能。

#### 1.5.2

* **尝试**修复了数据/WiFi切换导致的界面卡顿问题

#### 1.5.1

* 增强了日志记录，方便后继debug
* 完善了singbox内核CI/CD构建

#### 1.5.0

* 备份工具加入了**从Throne电脑版导入**选项，初步兼容Throne v1.2.3的`.thrbackup`格式
* 优化了默认的`屏蔽 QUIC`规则，使其更精确
* 修复了备份页的文字UI细节

#### 1.4.12

* 更新内核到singbox v1.13.16，对齐Throne v1.2.3

#### 1.4.11

* 优化了代码，缓解了订阅自动更新失败的问题
* 进一步清理了移植官核的残留冲突代码
* **尝试**增强了长时间使用的稳定性

#### 1.4.9

* 重构了`URL Test`相关代码，改善了部分订阅中的异常问题。

#### 1.4.8

* 改进了关于`URL Test`的日志保留
* 进一步优化了`URL Test`实现
* **尝试**修复有些订阅会更新失败问题

#### 1.4.7

优化了HTTP代理逻辑，向Throne对齐：
* `禁用混合入栈`就是纯TUN
* 关闭`禁用混合入栈`时就是`127.0.0.1`可连接的
* 允许用户自行设置账密

#### 1.4.6

* 修复了`日志级别`失控的问题

#### 1.4.5

* 解决了`URL Test`闪退的问题

#### 1.4.3

Throne for Android（T4A）从今日起使用sing-box官方内核！

* **大量重构**了内核接驳代码，切换到了Throne同款的sing-box v1.13.15
* 解决了原neko魔改内核导致的dns路由泄露问题
* **暂时**移除了官核没有的并发拨号功能
* **疑似**加入了双网络加速功能
* sniff方式同步sing-box最新版：`探测结果用于目标地址`已废弃
* 路由规则兼容Throne系命名（如`geosite-cn`）
* 简化版本号命名方式

#### 1.4.2-m20-16

* 为预览版提示加入`不再显示`功能

#### 1.4.2-m20-15

* 重构了订阅解析，支持sing-box系订阅加载 **1**
* 调整了默认UA，默认请求Singbox系订阅

**1**:
由于个人订阅节点种类有限，此次改动在一大半的节点种类上尚未经过测试，有bug请及时反馈！

#### 1.4.2-m20-14

* **加入了`禁用混合入站`功能**，Throne同款
* 修复了版本更新检查异常
* 疑似修复了订阅自动更新失效 **1**
* 修复了按键导航栏在某些取色下会不恰当变黑的问题

**1**:
长期稳定性需要大家众测一下，如果稳定没问题请在下方点点赞，谢谢！

#### 1.4.2-m20-10

* 重构HTTP后端，兼容HTTP/2节点

#### 1.4.2-mod-20

本分支正式以Throne for Android命名！

* 同步了Throne的名字和logo
* 合入上游1.4.2-mod-20的UI改进
* 移除了关于页非必要的内容

#### 1.4.2-m20-9

* 调整版本号格式，方便独立feat迭代
* 修复了“路由”和“规则”页在启用SagerNet底栏时挡住最下方内容的问题

#### 1.4.2-mod-19

* 加入了Android 12+的系统主题色同步功能
* 合并上游rules解决方案（2026.07.26）
