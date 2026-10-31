# Viora

**Find your next feeling.**

Viora is a local-first music discovery and listening app. It combines a taste-shaped home, search, playlists, queue, personal charts, offline files, and a retrieval-grounded music assistant. The Windows app runs its Python service on your PC; personal library data stays in a local SQLite database.

![Viora home screen](docs/images/viora-home.png)

## Platform status

| Platform | Current state | What to use |
| --- | --- | --- |
| Windows desktop | Packaged desktop build available as a ZIP release asset. Uses the local Python engine, MPV and yt-dlp. | `Viora-Windows-desktop-alpha.zip` |
| Windows browser | Supported for development and troubleshooting. | Run the local app and open `http://127.0.0.1:8888`. |
| Mobile browser | Responsive UI can be checked from a phone on the same Wi-Fi as the PC. In this setup the PC still runs Viora and stores its data. | Follow **Check the mobile layout** below. |
| Android native | Early Kotlin/Compose source alpha for local audio playback. It is not feature-complete and no installable APK is included yet. | `android/` source project; Android Studio and Android SDK required. |

The native Android alpha is a separate app implementation. It does not connect to the Windows database, so PC-to-phone sync and migration are not available.

## Features

- **Taste onboarding:** choose artists, genres, languages, moods, and a familiar-to-explorer preference. Change the profile later in Settings.
- **Discovery home:** personalized mixes, artist and creator picks, community discoveries, similar tracks, Continue Listening, and downloaded music.
- **Search and playback:** search local downloads and online music results; queue tracks, play next, skip, and manage the active queue. Online playback uses MPV and yt-dlp.
- **Source ordering:** artist/label/creator-looking results are shown before community uploads based on local metadata signals. This is a heuristic, not a verification of ownership or rights.
- **Charts:** Apple Music regional Top 50 and Top 100 feeds; links to official YouTube Music weekly/daily charts and Spotify Charts; personal most-played and favorites charts from this device; and clearly labeled Viora discovery mixes. Pick 3–12 cards. Apple chart snapshots are saved locally after a successful fetch and can be shown if the feed later goes offline.
- **Playlists:** create, rename, reorder, shuffle, play, and delete playlists; add or remove tracks; save the queue; build a playlist from CSV, M3U/M3U8, JSON, or pasted song names.
- **External playlist links:** save, rename, edit, and delete links or iframe embed codes from Spotify, Apple Music, YouTube Music, Amazon Music, Tidal, Deezer, and SoundCloud. Supported embeds open in Viora; other providers open their own app or site. Viora cannot read private provider libraries or extract cross-origin embed track lists.
- **Offline library:** browse downloaded or local files, detect missing files, choose storage, and set Auto, Online, or Offline playback.
- **Personal data:** local SQLite stores history, favorites, playlists, taste, search history, settings, assistant conversation, and library metadata. Use Settings to back up or restore the database. Audio files are separate and need their own copy.
- **Viora Agent:** local intent handling and retrieval grounded in your library and listening context. It does not use a hosted generative AI service and does not invent playable tracks.
- **Appearance and controls:** dark/light themes, color choices, optional animated audio-reactive background, reduced motion, fullscreen Now Playing, keyboard shortcuts, and Viora/Spotify-inspired/YouTube Music-inspired/Apple Music-inspired layouts.

## Download Viora for Windows

Get **`Viora-Windows-desktop-v15.10.0-alpha.1.zip`** from the project's GitHub **Releases** page when it is published. Extract the ZIP to a normal folder and start `Viora.exe`. The desktop bundle includes the application and its MPV/yt-dlp runtime files; keep the `runtime` folder beside `Viora.exe`. WebView2 Runtime is used for the native window. If it cannot start, Viora can fall back to the browser.

Do not commit `mpv.exe` or the complete app ZIP into the Git repository. GitHub rejects individual repository files over 100 MiB, while each GitHub Release asset can be up to 2 GiB. Put the Windows ZIP (and, when ready, an Android APK) on the Releases page. Telegram can mirror the same release package if you choose. See [GitHub's repository limits](https://docs.github.com/en/repositories/creating-and-managing-repositories/repository-limits) and [release asset limits](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases).

The project source ZIP from GitHub is for developers and does not contain MPV, yt-dlp, databases, downloads, or other runtime data. It is not the ready-to-run Windows app bundle.

## Run from source on Windows

### Requirements

- Windows 10 or 11
- Python 3.10 or newer
- MPV and yt-dlp for online streaming and downloads
- Internet connection for online search, chart refresh, artist images, and provider embeds

### Setup

1. Download and extract the project source ZIP, or clone the repository.
2. Install Python dependencies: `python -m pip install -r requirements.txt`.
3. Install MPV and yt-dlp, or place them under `C:\mpv\`. If they are elsewhere, set `MPV_PATH` and `YTDLP_PATH` in `.env` to their full executable paths. Copy `.env.example` to `.env` first if you need custom settings.
4. Start with `START_VIORA.bat` (or `START_VIORA.vbs`).
5. Open `http://127.0.0.1:8888` in a browser.

Viora does not require Ollama. Do not share `.env` or your local database; the release package excludes both.

### Build the Windows desktop app

Install dependencies from `requirements-build.txt`, then run `build_windows.ps1` in PowerShell. PyInstaller writes the app folder to `dist/Viora`. MPV and yt-dlp are bundled from the project `mpv/` folder, `C:\mpv\`, or the configured executable paths when present on the build computer. Create a clean source archive with `package_release.ps1`; publish the packaged Windows ZIP separately as a GitHub Release asset.

The Windows build is a portable app folder/ZIP, not a signed installer. Keep MPV's applicable license and notices with any redistributed runtime bundle.

## Check the mobile layout from your phone

This checks the responsive web interface while Viora continues running on your PC; it does not install the native Android app or move playback and data onto the phone.

1. Connect the PC and phone to the same trusted Wi-Fi network.
2. In PowerShell, from Viora's project folder, run `$env:HOST = '0.0.0.0'; python app.py`.
3. On Windows, allow Python/Viora through the firewall for **Private networks only** if Windows asks.
4. Run `ipconfig` on the PC and note the IPv4 address for the active Wi-Fi adapter (often `192.168.x.x`).
5. On the phone, open `http://PC-IP:8888` in Chrome or Safari, replacing `PC-IP` with that address. For example: `http://192.168.1.20:8888`.
6. Check Home, Search, Charts, Playlists, Queue, and the Now Playing controls in portrait and landscape.
7. Stop the server with Ctrl+C. When done testing, return to the default loopback setting (`HOST=127.0.0.1`) for normal use.

The phone is accessing the PC over the local network in this check. Use a trusted private Wi-Fi only, do not port-forward Viora to the public internet, and do not enter secrets into an exposed local service. A browser generally requires HTTPS to install a PWA from a network IP; the plain-HTTP LAN check is for responsive testing.

## Android native alpha

The Android source in `android/` is an early, on-device music-player foundation. It includes Compose screens, local audio discovery through MediaStore, a SQLite catalog schema, and background playback through Android Media3. It does not yet include the Windows app's charts, online search, Viora Agent, provider playlist import, backup/restore, or complete interface-style switcher.

There is **no APK to download in this project package yet**. To build the source, install JDK 17, Gradle 8.13, Android SDK Platform 36, and Build Tools. The source archive does not currently include Gradle wrapper scripts/JAR, so configure Android Studio to use local Gradle 8.13 or run `android/build-apk.ps1` after Gradle is available on `PATH`. Install the generated debug APK on an Android 8+ device for evaluation. That debug build is for testing and is not a signed public release. Publish an APK as a GitHub Release asset only after it has been built and tested on a device.

## Charts and feed behavior

Apple Music's public regional most-played feed powers Viora Top 50/100 and refreshes from Apple when online. The first successful fetch is cached in the local database so Viora can show that last snapshot during a temporary outage. YouTube Music weekly/daily and Spotify charts open their official chart pages; Viora does not scrape their private or account-specific data. “Your most played” and “Your favorites” are calculated from this device only. Genre and mood cards are search-based mixes, not measured platform rankings. Chart data is not bundled into a new installation.

## Data, privacy, and troubleshooting

- By default Viora saves its database and downloads under `%LOCALAPPDATA%\Viora` on Windows. Browser, source, and packaged desktop runs on that PC use the same data location.
- Online search and streaming, Apple chart refresh, artist image lookup, and provider embeds contact their respective services when used. Local listening history and taste are not uploaded by Viora.
- If a chart feed is unavailable, use the page's refresh control later, open the linked official chart, or view a locally built Viora chart. Network-based charts need internet.
- If charts appear stale after updating, close Viora fully and restart it. The updated service worker refreshes shell assets; a browser may need one reload after the app update.
- If MPV does not start, make sure `runtime/mpv.exe` is beside `Viora.exe` in the desktop package, or set `MPV_PATH` for a source run. Online YouTube playback also needs yt-dlp.
- Use Settings to back up the SQLite database before moving to another PC. Copy downloaded audio separately; the database backup does not include music files.
- Only download music when you have the rights and permission to do so, and follow each provider's terms.

### Keyboard shortcuts

| Key | Action |
| --- | --- |
| Space | Play or pause |
| Left Arrow | Previous track |
| Right Arrow | Next track |

Shortcuts pause while a text field, button, or other interactive control has focus.

## Project files

- `README.md` — setup, platform status, privacy, and release guide
- `ROADMAP.md` — implemented work and remaining platform tasks
- `RELEASE_NOTES.md` — version notes
- `SECURITY.md` — local service security notes
- `LICENSE` — MIT License for Viora project code
- `android/` — native Android alpha source

Viora is an independent project and is not affiliated with Spotify, Apple Music, YouTube, Amazon Music, or MPV. Provider names are used only to identify supported services and interface-inspired layouts.
