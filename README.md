# Merula

[![CI](https://img.shields.io/github/actions/workflow/status/cherifad/merula/ci.yml?branch=develop&label=CI&style=flat-square)](https://github.com/cherifad/merula/actions/workflows/ci.yml) [![Release](https://img.shields.io/github/v/release/cherifad/merula?style=flat-square&label=release&color=FF4F7B&sort=semver)](https://github.com/cherifad/merula/releases/latest) [![License](https://img.shields.io/github/license/cherifad/merula?style=flat-square&label=license&color=2EA44F)](LICENSE) [![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/about/versions/10)

An Android **Subsonic / OpenSubsonic** music client for **Jellyfin (with Subfin)** and
**Navidrome**, built on the GPL-3.0 [Myspoti](https://github.com/kota-zo/myspoti) interface with
a native Subsonic backend (Media3 / ExoPlayer) in place of the Spotify Web Player.

Merula is the app; your server is the source of truth. It speaks the Subsonic API (token auth),
so the same build works with Jellyfin/Subfin, Navidrome and other OpenSubsonic servers.

> **License: GPL-3.0.** See [`LICENSE`](LICENSE) and
> [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md). Myspoti, Spotui, BitChord and the other
> upstream projects are credited there. The original Myspoti notices are kept in
> [`docs/upstream/`](docs/upstream/).

## Screenshots

Two looks ship in the same app: **Immersive** (the default: artwork forward, colours taken
from the cover, glass bars) and **Classic** (dark player, round play button). Switch in
**Settings → Display and language → Look** (Classic: **Settings → Appearance**). A colour picked
in either look's **Accent colour** row applies to both.

**Immersive**

| Home | Library | Album | Player |
|:--:|:--:|:--:|:--:|
| [![Home](docs/screenshots/merula/immersive-home.png)](docs/screenshots/merula/immersive-home.png) | [![Library](docs/screenshots/merula/immersive-library.png)](docs/screenshots/merula/immersive-library.png) | [![Album](docs/screenshots/merula/immersive-album.png)](docs/screenshots/merula/immersive-album.png) | [![Player](docs/screenshots/merula/immersive-player.png)](docs/screenshots/merula/immersive-player.png) |

**Classic**

| Home | Library | Album | Player |
|:--:|:--:|:--:|:--:|
| [![Home](docs/screenshots/merula/classic-home.png)](docs/screenshots/merula/classic-home.png) | [![Library](docs/screenshots/merula/classic-library.png)](docs/screenshots/merula/classic-library.png) | [![Album](docs/screenshots/merula/classic-album.png)](docs/screenshots/merula/classic-album.png) | [![Player](docs/screenshots/merula/classic-player.png)](docs/screenshots/merula/classic-player.png) |

**Tablet** (from 840 dp the album and playlist pages split in two: cover and controls on the
left, the track list on the right)

| Home | Library | Album | Player |
|:--:|:--:|:--:|:--:|
| [![Home](docs/screenshots/merula/tablet-home.png)](docs/screenshots/merula/tablet-home.png) | [![Library](docs/screenshots/merula/tablet-library.png)](docs/screenshots/merula/tablet-library.png) | [![Album](docs/screenshots/merula/tablet-album.png)](docs/screenshots/merula/tablet-album.png) | [![Player](docs/screenshots/merula/tablet-player.png)](docs/screenshots/merula/tablet-player.png) |

**Wear OS** (a companion: the watch shows what the phone plays and drives it, the phone keeps the
audio)

| Now playing | Up next |
|:--:|:--:|
| [![Now playing](docs/screenshots/merula/wear-nowplaying.png)](docs/screenshots/merula/wear-nowplaying.png) | [![Up next](docs/screenshots/merula/wear-queue.png)](docs/screenshots/merula/wear-queue.png) |

Also: [Immersive search](docs/screenshots/merula/immersive-search.png) ·
[Classic search](docs/screenshots/merula/classic-search.png) ·
[Downloads and offline](docs/screenshots/merula/immersive-downloads.png).

## What it does

- **Home, Search, Library, Album, Artist, Now Playing, Queue**, in two looks (Immersive by
  default, Classic in Settings → Display and language → Look).
- **Playback** through Media3 `ExoPlayer`: gapless, seek, shuffle/repeat, background playback
  with a media notification, lock screen and headset/Bluetooth controls.
- **Your library's own data**: favourites (`star`), ratings (`setRating`), playlists (create,
  rename, add/remove, delete), recently played, genres, artist biographies when the server
  provides them, lyrics (OpenSubsonic `getLyricsBySongId`, then `getLyrics`).
- **Discovery**: similar-track radio where the server provides it (`getSimilarSongs2`), “For you”
  (`getRandomSongs`), “Recently played” and “More like this”.
- **Server extras**: bookmarks, share links (`getShares`), library scan and now playing (admin
  only), ratings and the account avatar, each shown only when the server supports it.
- **Honest controls**: a menu only offers what the server can actually do. On a plain
  Subsonic/OpenSubsonic server there is no Cast picker, song radio, Blend, playlist invitation,
  visibility or cover editing, so those rows are not shown instead of failing with a toast.
  Home's All/Music chips appear only when the account also has podcasts or audiobooks (otherwise
  both return the same feed), the Library's “By me” only when the account owns playlists, and a
  filter with no results says so.
- **Sound**: ReplayGain (track or album), equalizer, skip-silence and crossfade on streamed songs
  too, next-song pre-caching on Wi-Fi, and hardware audio offload when nothing is processing.
- **Server queue persistence** (`savePlayQueue` / `getPlayQueue`) and scrobbling
  (`nowPlaying`, then `submission=true` at half the song).
- **Platform**: Android Auto/Automotive, a home-screen widget with shuffle, and a Quick
  Settings play/pause tile.
- **Downloads and offline** — the server's own files (original or transcoded: MP3 128, ≤320 kbps,
  or untouched), kept encrypted on the phone; offline, only downloads play and the lists say so.
  A WorkManager job keeps downloads going in the background.
- **Local library upload (early)** — send the phone's own files to a companion ingest service
  in front of Navidrome/Jellyfin: automatic SHA-256/ISRC/MBID dedup, server verification, and
  delete-local only once the server confirms. See [`docs/INGEST.md`](docs/INGEST.md).
- **Android Auto**: the car browses Home / Library / Downloads through the app's media browser
  service, and plays. The app is installed on the **phone**; Android Auto projects it.
- **Android Automotive OS** (the car runs Android itself) is a separate, optional build —
  see [`docs/TESTING.md`](docs/TESTING.md).

## Install

Releases are published on the [releases page](https://github.com/cherifad/merula/releases).
Download the release's `merula_v<version>.apk` and install it on the phone (Android 10+).

On first launch, enter the server URL and credentials:

- Jellyfin + Subfin: `http://<host>:8096` (the Subsonic API is at the root; `/subfin/` is the
  plugin's device manager, where a client gets its app password)
- Navidrome: `http://<host>:4533/`
- Emulator to the host machine: `http://10.0.2.2:4533/`

The server can be changed later from **Settings → Server** (or the profile menu).

## Build

JDK 17 and the Android SDK (platform 37) are required.

```bash
printf 'sdk.dir=/path/to/android-sdk\n' > local.properties

./gradlew :app:assembleDebug             # both flavors
# Phone/Android Auto APK: app/build/outputs/apk/mobile/debug/app-mobile-debug.apk
# Debug package:          com.adlen.merula.dev

adb install -r app/build/outputs/apk/mobile/debug/app-mobile-debug.apk
```

Tests:

```bash
./gradlew :api-subsonic:testDebugUnitTest :app:testMobileDebugUnitTest   # JVM, no device
./gradlew :app:connectedMobileDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.package=com.adlen.merula.test.ui     # UI, on a device/emulator
```

## Branches and releases

- **`develop`** (default): all work; CI runs the JVM tests and builds the debug APKs.
- **`main`**: release-ready only, protected; a pull request from `develop`.
- A tag **`vX.Y.Z` on `main`** builds the signed APK and publishes a GitHub release.

See [`docs/RELEASING.md`](docs/RELEASING.md) for the secrets and the exact steps.

## Layout

```
app/            Compose UI (Myspoti fork)
api/            domain contract (MerulaApi, models)
api-subsonic/   Subsonic/OpenSubsonic backend + Media3 player
api-spotify/    upstream Spotify engine (kept for reference, never started)
host-android/   Android runtime (MerulaRuntime, playback service)
host-cdp/       upstream CDP tooling (reference)
docs/           testing, releasing, Navidrome compatibility, screenshots
tools/          emulator, AVD and device scripts
```

The `api-spotify` and `host-cdp` modules are still compiled because the upstream
UI references them; the app itself only starts the Subsonic backend.

## Docs

- [`ROADMAP.md`](ROADMAP.md) — milestones.
- [`PORTING.md`](PORTING.md) — what the Subsonic port covers.
- [`docs/TESTING.md`](docs/TESTING.md) — emulators (phone, tablet, Wear, car), Android Auto.
- [`docs/RELEASING.md`](docs/RELEASING.md) — branches, tags, secrets.
- [`docs/NAVIDROME-COMPAT.md`](docs/NAVIDROME-COMPAT.md) — the client against Navidrome's API docs.
- [`docs/INGEST.md`](docs/INGEST.md) — local library upload: companion ingest service, token
  exchange, dedup, security and known limits (early version).
- [`docs/UI-CONVENTIONS.md`](docs/UI-CONVENTIONS.md) — the rules both looks follow (components,
  gutters, the four states).
- [`docs/README.md`](docs/README.md) — which documents are current and which are archives.
- [`docs/reviews/2026-12-10/`](docs/reviews/2026-12-10/) — the archived interface review (point in
  time), kept as evidence.

## Licence

GPL-3.0. If you distribute a binary, publish the complete corresponding source under GPL-3.0
and keep the notices. Merula ships no Spotify assets and is not affiliated with Spotify,
Jellyfin or Navidrome.
