# Index Launcher

A native Android home screen for Android 8.0 and later. Version 1.54 shows the time, date and battery level in a compact, rounded header with vertical dividers. A white battery outline switches to a white plug whenever external power is connected, including at full charge. The percentage stays visible. It groups the alphabet, # key and bottom search bar in a single rounded panel. It displays saved contact photos with initials as a fallback. It shows apps and contacts in rounded rectangles and uses a three-row, nine-column A–Z grid for one-handed access to favorite apps and contacts.

## Screen previews

| Home | App shortcuts | Contact shortcuts |
| :---: | :---: | :---: |
| ![Waterfall wallpaper above the three-row alphabet and Apps search bar](docs/screenshots/home.jpg) | ![Favorites under C with Camera shortcuts and the Alias Search icon beside Chrome](docs/screenshots/apps.jpg) | ![Favorites under M with Call, Message and WhatsApp for the selected contact](docs/screenshots/contacts.jpg) |

*Illustrated previews of Index Launcher 1.54 with a waterfall wallpaper and sample contacts.*

## Using the launcher

- Choose Index Launcher as the default Home app in Android settings. Press Home once to return to the unselected letter grid in your current Apps or Contacts tab. This also closes launcher dialogs, settings, search, shortcuts and favorite editing. Back steps out one level at a time.
- Tap the icon in the bottom search bar to switch between Apps (green grid) and Contacts (blue person). The launcher remembers the last mode. Tap the text area to type. Switching modes keeps your query and searches only the active list.
- Tap a letter for favorites. Tap it again to clear the selection. To open a favorite in one gesture, press a letter and slide up to a row. Release to launch an app or show Call, Message and WhatsApp for a contact. Slide sideways within the starting row to change letters. Moving up across other rows keeps the chosen letter. Release over empty space to cancel. To use long-press shortcuts, lift your finger first and hold the app or contact directly.
- Hold the Apps or Contacts toggle to edit favorites. Tap any letter or # to choose its favorites. Tap or hold the checkmark to finish, or press Back after closing any shortcuts. Stars appear only while editing. Changes save immediately.
- **#** works like a letter for names starting with numbers or symbols. Tap for favorites or glide up to a favorite. Hold the time and date row to open **Launcher Settings**. Under **Apps and Contacts icon position**, choose **Left** or **Right** (default). Both modes use the saved position.
- In **Launcher Settings → Alias Search**, filter the app list by name and choose an app. Saved aliases appear first. The list refreshes after new installs. For supported apps, the launcher checks suggested links against the installed app and fills in the first match. Review or edit it, then tap **Save**. Existing URLs take priority. Tap **Use default** to restore a suggestion. If there is no match, enter a search URL the app supports. Android can check link handling, but the app decides whether to show search results. For example, try `https://www.youtube.com/results?search_query={query}` for YouTube. Use `{query}` or `%s` for the encoded text. Without a placeholder, the launcher appends it. Select a configured app again to change or remove the URL.
- Tap the white magnifier in Apps search or letter favorites. In Apps search it appears on configured apps even without a favorite star, before and after filtering. The bar turns white and the current results stay visible. Type in **Search in [app name]** and tap the selected app’s icon in the bar or use keyboard Search. Only the chosen app receives the link. If the app cannot handle it, check its URL. After the keyboard closes, Back restores the original Apps filter or letter results.
- Hold a contact name in search, favorites or Choose favorites to open their details in your Contacts app.
- Tap an app to launch it. Hold an app in favorites, Choose favorites or search to show Rename, Play Store, App Info and Uninstall. While shortcuts are open, tap another app to move all four actions to it. This keeps your place without launching the app or changing its favorite status. In Choose favorites, stars dim and stay disabled while shortcuts are open. Press Back to resume choosing favorites. In search and regular favorites, tap the selected app again or press Back to dismiss just the shortcuts. Android asks for confirmation before uninstalling.
- Rename changes the label, sorting and letter in Index Launcher only. Reset or save an empty name to restore the original. Favorites follow the new name.
- Open search for the full active list. Tap × to clear the query and keep searching in the same tab. The closest match sits at the bottom. Enter opens it and the globe sends the typed query to Google in your browser.
- The home screen uses Android’s wallpaper. Hold an empty area or the clock and tap Change home wallpaper to open the system picker. Search and favorite editing use a solid background.
- Swipe down on the home screen, including the letters and Search bar, to open notifications. In search, swipe down on the input bar while the results remain scrollable. On devices that need it, the optional accessibility service opens the notification shade.

Allow contact access in Contacts mode to see contacts. Equivalent phone number formats share one result and favorite star. App and contact shortcut labels are white except for WhatsApp, which stays green. Favorites and custom app names stay in local app storage unless you export a backup.

## Backup and Restore

Hold the clock and open **Launcher Settings**. Under **Backup and Restore**, tap **Back up** and choose a private location for the `.indexbackup` file. It includes favorite apps and contact phone numbers, custom app names, Alias Search URLs, the active mode, icon position and status bar preference. The file is unencrypted.

To restore, tap **Restore**, select the file, review the counts and confirm. This replaces the existing launcher configuration. A missing app or contact will appear when its matching app component or phone number is available again. Android permissions, wallpaper, installed apps and the address book are separate from the backup.

## Build

Use Bash on Linux or macOS with a full JDK 17 or 21, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. To use another SDK layout, set ANDROID_JAR and BUILD_TOOLS to the platform jar and build tools directory.

Run `bash build.sh` to run the checks and build `build/Index-Launcher-debug.apk`. To run only the Java checks, use `bash build.sh test`. No Gradle or external Java dependencies are required.

The script generates a local development key in the ignored build directory. It uses the same application ID as the original APK. Android requires the original signing key for in-place updates of that installation. Use an emulator or separate test device for development builds. Keep release keys and passwords out of Git.

## Project layout

- `app/src/main/java/com/jayflyhigh/indexlauncher/` contains the activity, notification service, search ranking, layout, wallpaper and gesture logic.
- `app/src/main/res/` contains icons, styles and service configuration.
- `tests/` contains standalone checks for layout, panel visibility, search, gestures and battery levels.
