# Index Launcher

A native Android home screen for Android 8.0 and later. Version 1.28 uses a seven-column A–Z grid for one-handed access to favorite apps and contacts.

## Using the launcher

- Choose Index Launcher as the default Home app in Android settings.
- Swipe up on the home screen to reveal A–Z, # and the tab toggle. Swipe down on the grid to hide it. Search stays at the bottom.
- Tap a letter for favorites. Tap it again to clear the selection. Hold a letter to edit them. Stars appear only while editing. Changes save immediately.
- **#** works like a letter for names starting with numbers or symbols. Tap for favorites or hold to edit them. Hold the time and date row for Launcher Settings. The last key switches between Apps and Contacts and shows the active tab’s icon. The full-width Search button below the grid searches the active tab.
- Tap an app to launch it. Hold an app in favorites or search to show Rename, Play Store, App Info and Uninstall. Search keeps your scroll position while shortcuts open and close. Hold it again or press Back to dismiss the shortcuts. Android asks for confirmation before uninstalling.
- Rename changes the label, sorting and letter in Index Launcher only. Reset or save an empty name to restore the original. Favorites follow the new name.
- Open search for the full active list. Tap × to clear the query and keep searching in the same tab. The closest match sits at the bottom. Enter opens it and the globe sends the typed query to Google in your browser.
- Hold the wallpaper and drag the top or bottom grip. The bottom edge can extend to just above the letters. The clock, date and battery follow the top edge. The image fills the frame with its top edge visible. Changes save automatically. Tap Done or press Back to finish, or Reset to restore full height.
- Hold an empty home screen area to configure the status bar and wallpaper. Under Wallpaper, use Choose image or Change image to select a compatible gallery, file manager or cloud storage app. The launcher saves its own copy. The wallpaper disappears while results are visible.
- Swipe down above the grid for notifications. On devices that need it, the optional accessibility service opens the notification shade.

The app requests contact access when you choose Contacts. Favorites and the wallpaper stay in local app storage.

## Build

Use Bash on Linux or macOS with a full JDK 17 or 21, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. To use another SDK layout, set ANDROID_JAR and BUILD_TOOLS to the platform jar and build tools directory.

Run `bash build.sh` to run the checks and build `build/Index-Launcher-debug.apk`. To run only the Java checks, use `bash build.sh test`. No Gradle or external Java dependencies are required.

The script generates a local development key in the ignored build directory. It uses the same application ID as the original APK. Android requires the original signing key for in-place updates of that installation. Use an emulator or separate test device for development builds. Keep release keys and passwords out of Git.

## Project layout

- `app/src/main/java/com/jayflyhigh/indexlauncher/` contains the activity, notification service, search ranking, layout, wallpaper and gesture logic.
- `app/src/main/res/` contains icons, styles and service configuration.
- `tests/` contains standalone checks for layout, panel visibility, search, gestures and battery levels.
