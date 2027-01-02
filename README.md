# Index Launcher

**One letter, three shortcuts.** Tap **C** for your favorite apps, tap it again for contacts, or hold it to open Camera.

[**Download Index Launcher**](https://github.com/jayflyhigh/Index-Launcher/releases/latest) · [Release notes](https://github.com/jayflyhigh/Index-Launcher/releases) · Free for Android 8.0+

## See Index in action

<p align="center">
  <a href="docs/screenshots/apps.jpg"><img src="docs/screenshots/apps.jpg" width="32%" alt="One tap for favorite apps. Tap C for Calculator, Calendar, Camera and Clock."></a>
  <a href="docs/screenshots/contacts.jpg"><img src="docs/screenshots/contacts.jpg" width="32%" alt="Tap twice for contacts. Call Casey, send a message or open WhatsApp."></a>
  <a href="docs/screenshots/overview.jpg"><img src="docs/screenshots/overview.jpg" width="32%" alt="Hold a letter to launch an app. Hold A–Z to see the assigned icons and change shortcuts."></a>
  <br>
  <a href="docs/screenshots/actions.jpg"><img src="docs/screenshots/actions.jpg" width="32%" alt="Hold an app for Rename, Play Store, App Info and Uninstall."></a>
  <a href="docs/screenshots/lookup.jpg"><img src="docs/screenshots/lookup.jpg" width="32%" alt="Search your favorite sites using Lookup."></a>
  <a href="docs/screenshots/dashboard.jpg"><img src="docs/screenshots/dashboard.jpg" width="32%" alt="Swipe down for At a Glance, with your alarm, battery and notifications."></a>
</p>

<sub>Tap a preview to enlarge it. These Index 2.1 layouts use sample data, custom demo icons and illustrated contacts.</sub>

## Make the alphabet yours

**Set up favorites.** Choose a letter and tap **Edit Mode** to star apps or contacts. Hold **Lookup** to edit all favorites. In the default theme, green dots mark apps and blue dots mark contacts.

**Assign a shortcut.** With the letters visible, hold **A–Z** and tap a key. Choose any app, even if its name starts with another letter. Tap **✓** to finish. Now hold that key to launch the app. To clear the shortcut, tap the checked app in the picker.

## More from Home

- **Search** — Tap the search bar to find apps and contacts. Hold it to open Google inside Index. Tap **A–Z** to hide or show the letters.
- **Lookup** — Search inside an app or website using a saved shortcut. Hold a Lookup entry to edit it.
- **At a Glance** — See your next alarm, charging estimate and all active notifications Android shares with Index. New alerts appear automatically, including grouped and ongoing notifications. Swipe a card to dismiss it in Index and Android when allowed. Tap the bell for the system panel. Swipe up or tap empty space to close.
- **Appearance** — Hold an empty area of Home to open Launcher Settings. Choose a glass or retro theme, or match the default theme to your wallpaper.

## Install and back up

1. Download the APK from the [latest release](https://github.com/jayflyhigh/Index-Launcher/releases/latest) and install it.
2. Choose **Index Launcher** as your default Home app.
3. Grant contact or notification access only if you want those features.

Favorites and shortcuts are stored locally. At a Glance keeps no notification history. Website setup may contact external search and icon services. Use **Backup & Restore** to export your setup before switching phones. Keep the backup private because it is unencrypted.

## Build from source

Requires Bash, JDK 17 or 21, zip, and Android SDK Platform 35 with Build Tools 35.0.0. Set `ANDROID_HOME` to your SDK path.

```bash
bash build.sh       # Build build/Index-Launcher-debug.apk
bash build.sh test  # Run checks only
```

Development builds use a local debug signing key. Updating an installed release requires its original signing key.

[Report an issue or suggest a feature](https://github.com/jayflyhigh/Index-Launcher/issues)
