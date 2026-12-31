# Third-party material

Noctwade is licensed GPL-3.0 (see LICENSE). It includes or builds on:

| Component | Licence | Notes |
|---|---|---|
| [libsu 6.0.0](https://github.com/topjohnwu/libsu/tree/6.0.0) | [Apache-2.0](https://github.com/topjohnwu/libsu/blob/6.0.0/LICENSE) | core and service modules for optional Root mode |
| [ThroneForAndroid](https://github.com/throneproj/ThroneForAndroid) | GPL-3.0 | upstream of this fork |
| SagerNet / NekoBox for Android, sing-box, [throneproj/Throne](https://github.com/throneproj/Throne) core, `throneproj/sing-box`, `throneproj/sing` | GPL-3.0 (see their repositories) | native core, linked unmodified |
| [flag-icons](https://github.com/lipis/flag-icons) | MIT | country flags, `assets/noctwade-flags/` (licence text and commit in that folder) |
| [Lucide](https://lucide.dev) | ISC | UI icons, `assets/licenses/lucide.txt` |
| [Unbounded](https://github.com/googlefonts/unbounded) | SIL OFL 1.1 | wordmark font, `assets/licenses/unbounded-OFL.txt` |
| [MetaCubeX/meta-rules-dat](https://github.com/MetaCubeX/meta-rules-dat) | GPL-3.0 | `meta-*.srs` rule-set snapshots |
| [OISD](https://oisd.nl) "big" list, compiled via [legiz-ru/mihomo-rule-sets](https://github.com/legiz-ru/mihomo-rule-sets) | see the publishers | `oisd-big.srs` snapshot |
| [hydraponique/roscomvpn-geosite / -geoip / -routing](https://github.com/hydraponique) | MIT (geosite) | RoscomVPN rule-sets fetched at run time; `roscom-*.srs` snapshots |
| [throneproj/routeprofiles](https://github.com/throneproj/routeprofiles) | see repository | fetched at build/run time |

Rule-set snapshots are in `app/src/main/assets/noctwade-rule-sets/` with URLs and checksums in `sources.json`. Route templates and the router UI follow the layout of [v2rayNG](https://github.com/2dust/v2rayNG) as an inspiration; no v2rayNG code is included. Backgrounds are gradients and animations drawn in code; the app icons and built-in halo shaders were made for Noctwade (some artwork with the help of an AI image generator). Noctwade ships no theme packs: packs and the art in them come from their makers and are not part of Noctwade.

"Throne", "NekoBox", "SagerNet" and "sing-box" belong to their respective owners. Noctwade is unofficial.

## Documentation and build resources

The banner in `docs/images/noctwade.png` is an original geometric illustration for Noctwade. The wordmark uses [Unbounded](app/src/main/assets/licenses/unbounded-OFL.txt). The other images in `docs/images/` are screenshots supplied by the maintainer, captured on an Android phone with the built-in Amethyst theme. The status bar was cropped and server names and subscription details were replaced with examples. The interface includes [Lucide](app/src/main/assets/licenses/lucide.txt) icons and [flag-icons](app/src/main/assets/noctwade-flags/LICENSE.txt). No third-party character packs are shown or distributed.

The build also fetches [sing-box-dashboard](https://github.com/SagerNet/sing-box-dashboard) including Noto Color Emoji (SIL OFL; see the bundled dashboard's `licenses/` directory). The [built-in routing sets](buildScript/fetch_rulesets.sh) use the upstream [routeprofiles catalog](https://github.com/throneproj/routeprofiles/blob/rule-set/srslist.h). The respective project licences and notices apply.
