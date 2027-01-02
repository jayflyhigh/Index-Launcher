# Index Launcher

**Fast Favorites. No folders.**

A free Android launcher that puts your favorite apps, contacts and searches one letter away.

[**Download latest APK**](https://github.com/jayflyhigh/Index-Launcher/releases/latest) · [Release notes](https://github.com/jayflyhigh/Index-Launcher/releases)  
Android 8.0+

## Watch the demo

https://github.com/user-attachments/assets/9e61f38b-bb77-4742-b18c-2fb94e900687

[Download video](https://github.com/jayflyhigh/Index-Launcher/raw/refs/heads/main/docs/launch-film/Index-Launcher-YouTube-Short-Corrected-Dots.mp4)

## Preview

<p align="center">
  <img src="docs/launch-film/04-Favorite-Apps.jpg" width="30%" alt="Favorite apps">
  <img src="docs/launch-film/05-Favorite-Contacts.jpg" width="30%" alt="Favorite contacts">
  <br>
  <img src="docs/launch-film/07-Instant-Search.jpg" width="30%" alt="Instant search">
  <img src="docs/launch-film/09-Lookup-Mode.jpg" width="30%" alt="Lookup">
  <img src="docs/launch-film/13-At-a-Glance.jpg" width="30%" alt="At a glance">
</p>

*Illustrated previews from the launch film.* [View all previews](docs/launch-film)

## Features

- **A–Z Favorites** — Tap a letter for apps, tap it again for contacts. In Default, green and blue dots mark your favorites.
- **Hold a letter** — With the alphabet open, hold **A–Z** to see assigned app icons with their letters in the corner. Tap any key and choose an app. Tap the checked app to clear it. Tap the checkmark in the search bar, then hold the letter to launch its app.
- **Alphabet keyboard** — Tap **A–Z** on the left of the search bar to hide or show the letters. The arrow points down to hide them and up to show them.
- **Smart Search** — Find apps or contacts, switch categories and search the web from the bottom bar.
- **Google browser** — Hold the home search bar to slide Google up over the alphabet and open the system keyboard. Search or enter a website without leaving Index.
- **Lookup** — Search directly within your favorite apps and websites using custom search shortcuts. Hold a Lookup entry to edit it.
- **Quick actions** — Hold an app to rename or manage it. Tap a contact to call, message or open WhatsApp.
- **At a glance** — Swipe down anywhere on Home to see the next alarm, year, charging estimate and notifications under the clock. The newest notification sits just above the Notifications footer, with older cards stacked above it. Swipe up or tap empty space to close the dashboard. Tap the bell beside Notifications to open the system panel. Swipe a card or tap Dismiss to clear it from Index and Android’s notification panel. Protected alerts may remain in Android.
- **Themes** — Choose Default, Ink, Neo Brutalism or Pocket PDA, with visual previews.
- **Backup & Restore** — Save and restore favorites, custom names, Lookup shortcuts and settings.

## Getting started

1. Install the APK and choose Index Launcher as your default Home app.
2. Hold Lookup to edit all favorites, or select a letter and tap Edit Mode.
3. Hold an empty area, clock, date or battery to expand Launcher Settings. Tap or swipe down on the handle to collapse it. Themes are under Appearance.

Contact and notification access are optional. Favorites are stored locally; website setup may contact external icon and search services. At a glance keeps no notification history, and Android may retain protected notifications in its system shade. Exported backups are unencrypted; store them privately.

## Build from source

Requires Bash, JDK 17 or 21, zip, and Android SDK Platform 35 with Build Tools 35.0.0. Set `ANDROID_HOME` to your SDK path.

```bash
bash build.sh       # Build build/Index-Launcher-debug.apk
bash build.sh test  # Run checks only
```

Development builds use a local debug signing key. Updating an installed release requires its original signing key.

[Report an issue or suggest a feature](https://github.com/jayflyhigh/Index-Launcher/issues)
