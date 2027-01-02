# Index Launcher

**One letter, three shortcuts.** Tap **C** for your favorite apps, tap it again for contacts, or hold it to open Camera.

[**Download Index Launcher**](https://github.com/jayflyhigh/Index-Launcher/releases/latest) · [Release notes](https://github.com/jayflyhigh/Index-Launcher/releases) · Free for Android 8.0+

## Start with a letter

| Tap C for apps | Tap C again for contacts | Hold A–Z to see shortcuts |
| :---: | :---: | :---: |
| [![Calculator, Calendar, Camera, Clock and Compass outlined in green](docs/screenshots/apps.png)](docs/screenshots/apps.png) | [![Casey selected with Call, Message and WhatsApp actions](docs/screenshots/contacts.png)](docs/screenshots/contacts.png) | [![App icons on assigned keys with small letter badges](docs/screenshots/overview.png)](docs/screenshots/overview.png) |

**Set up favorites.** Choose a letter and tap **Edit Mode** to star apps or contacts. Hold **Lookup** to edit all favorites. In the default theme, green dots mark apps and blue dots mark contacts.

**Assign a shortcut.** With the letters visible, hold **A–Z** and tap a key. Choose any app, even if its name starts with another letter. Tap **✓** to finish. Now hold that key to launch the app. To clear the shortcut, tap the checked app in the picker.

## More from Home

| Hold an app | Tap Lookup | Swipe down |
| :---: | :---: | :---: |
| [![Camera shortcuts for Rename, Play Store, App Info and Uninstall](docs/screenshots/actions.png)](docs/screenshots/actions.png) | [![Lookup showing website shortcuts and purple letter indicators](docs/screenshots/lookup.png)](docs/screenshots/lookup.png) | [![At a Glance dashboard with alarm, battery and stacked notifications](docs/screenshots/dashboard.png)](docs/screenshots/dashboard.png) |

- **Search** — Tap the search bar to find apps and contacts. Hold it to open Google inside Index. Tap **A–Z** to hide or show the letters.
- **Lookup** — Search inside an app or website using a saved shortcut. Hold a Lookup entry to edit it.
- **At a Glance** — Check your next alarm, charging estimate and notifications. Swipe a card to dismiss it in Index and Android when allowed. Tap the bell for the system panel. Swipe up or tap empty space to close.
- **Appearance** — Hold an empty area of Home to open Launcher Settings. Choose a glass or retro theme, or match the default theme to your wallpaper.

<sub>Index 2.1 previews rendered from the Android layouts with sample data and [Material Design Icons](https://pictogrammers.com/library/mdi/) by Pictogrammers ([license](docs/screenshots/LICENSE-icons.txt)). Select any screenshot to enlarge it.</sub>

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
