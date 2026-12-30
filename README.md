# Index Launcher

**Fast Favorites** for Android 8.0 and up. Tap a letter to see your favorite apps or contacts, or slide from the letter to open a favorite in one gesture.

[Download Index Launcher 1.66](https://github.com/jayflyhigh/Index-Launcher/releases/download/v1.66/Index-Launcher-1.66.apk) · [Release notes](https://github.com/jayflyhigh/Index-Launcher/releases/tag/v1.66)

## Fast Favorites in action

https://github.com/user-attachments/assets/e45f5323-2f40-4d70-9eda-16c507767264

<table>
<tr>
<td width="33%"><img src="docs/screenshots/01-of-14-favorites.jpg" alt="Forget folders. Tap a letter. Green dots show apps and blue dots show contacts."></td>
<td width="33%"><img src="docs/screenshots/02-of-14-notifications.jpg" alt="Swipe down. See your alerts. Swipe down on the letters or search bar to open notifications."></td>
<td width="33%"><img src="docs/screenshots/03-of-14-edit.jpg" alt="Your letters. Your favorites. Hold the search bar to edit favorites. Choose a letter and tap a star. Tap the bar or the selected letter to switch between Apps and Contacts."></td>
</tr>
<tr>
<td width="33%"><img src="docs/screenshots/04-of-14-glide.jpg" alt="Glide up. Open Camera. Slide from C to Camera and release."></td>
<td width="33%"><img src="docs/screenshots/05-of-14-app-shortcuts.jpg" alt="One hold. Four actions. Hold an app for Rename, Play Store, App Info and Uninstall. Tap another app to move the shortcuts to it."></td>
<td width="33%"><img src="docs/screenshots/06-of-14-rename.jpg" alt="Your apps. Your names. Hold Camera, tap Rename and save it as Lens. Index moves the favorite from C to L."></td>
</tr>
<tr>
<td width="33%"><img src="docs/screenshots/07-of-14-contacts.jpg" alt="Same letter. Your people. Tap M again to switch to contacts. Browse other letters without leaving Contacts."></td>
<td width="33%"><img src="docs/screenshots/08-of-14-contact-shortcuts.jpg" alt="One tap. Three options. Tap a contact for Call, Message and WhatsApp shortcuts. Hold the name to open contact details."></td>
<td width="33%"><img src="docs/screenshots/09-of-14-bottom-search.jpg" alt="One bar. Three searches. Tap the bottom bar for apps, tap again for contacts, or use the globe to search the web. The × clears your text."></td>
</tr>
<tr>
<td width="33%"><img src="docs/screenshots/10-of-14-typo.jpg" alt="Misspelled? Still a match. Typing myaa suggests Maya."></td>
<td width="33%"><img src="docs/screenshots/11-of-14-alias-setup.jpg" alt="Your apps. Your aliases. In Alias Search, choose an app and use its default alias when available, or enter a custom search URL and tap Save."></td>
<td width="33%"><img src="docs/screenshots/12-of-14-alias-search.jpg" alt="Apps and sites. One search list. Tap the bottom magnifier to see saved app and website aliases. Purple dots mark letters with aliases."></td>
</tr>
</table>

<p align="center"><img width="32%" src="docs/screenshots/13-of-14-alias.jpg" alt="Search inside your apps. Use the magnifier beside YouTube to search from Index.">
<img width="32%" src="docs/screenshots/14-of-14-coming-soon.jpg" alt="More Features Coming Soon. Mystery app tiles rise from a glowing gift box."></p>

*Illustrated previews of Index Launcher 1.66 and the combined Alias Search view in 1.68. Tap any image for a closer look.*

## At a glance in 1.79

Hold the clock, date or battery, then choose **Launcher Settings → At a glance → Enable**. Allow notification access for **Index Launcher At a glance** in Android. You can revoke access from the same setting.

At a glance stacks individual notifications above the letters with the newest on top. The count excludes group summaries. If an app combines messages into a single notification, they share a card. The stack disappears when empty.

Swipe up on the stack or tap **Expand** to scroll through the full list. Tap **Collapse** or swipe down on the heading to return to the stack. Tap a card to see its details and available actions. Back closes details first, then collapses the list. The bell opens Android’s notification shade using the same setup as swipe down. Selecting a letter, editing favorites or searching hides the cards until you return home.

Swiping a card away or tapping **Dismiss** also dismisses the Android notification. **Clear all** asks for confirmation. Ongoing and non-dismissible notifications stay in place. Index hides preview text for secret alerts and profiles it cannot verify are unlocked. It keeps no notification history and includes no notification content in backups.

## Lookup in 1.74

<table>
<tr>
<td width="42%"><img src="docs/screenshots/alias-search-1.68.jpg" alt="Alias Search preview with Wikipedia labeled Website and YouTube labeled App. Purple dots under W and Y mark the available searches."></td>
<td width="58%">
<h3>Apps and sites. One search list.</h3>
<p>Tap the four-square <strong>Lookup</strong> button in the bottom bar to see every saved app and website search, including ones you haven’t marked as favorites. Each name has an <strong>App</strong> or <strong>Website</strong> label.</p>
<p><strong>Find a search</strong> by tapping a letter with a purple dot. Tap it again to see all searches, or type a name in the bar.</p>
<p><strong>Run a search</strong> by tapping a row or its <strong>Lookup</strong> button. Enter your query, then tap the icon in the bar or press Search on the keyboard.</p>
<p>The Lookup button turns lavender while active. Tap it again to leave the list.</p>
</td>
</tr>
</table>

- **Launcher Settings → Lookup Apps** manages searches that open inside installed apps. Existing saved searches carry over.
- **Launcher Settings → Lookup Websites → Add Website** accepts a domain or full website address. Tap **Continue**, review the name and suggested search URL, then save. If there’s no suggestion, enter a search URL such as `https://example.com/search?q={query}`. Use **Upload icon** for a picture from the Android file picker. Select an existing website to edit or remove it.
- Index uses internet access during website setup to check the site over HTTPS for a search form, OpenSearch description and icon. Known sites also have built-in suggestions. Some sites require a manual URL or image. Website queries open in the browser. The globe still runs a general web search.

## What’s new in 1.66

**Press Back once to hide the keyboard.** Your search stays open with the same query, so you can scroll through more results. Press **Back** again to return home. If the keyboard is already closed, one press takes you home. Open shortcuts close first.

## Quick gestures

| To do this | Try this |
| --- | --- |
| Switch between Apps and Contacts | Tap the selected letter again. The category stays selected as you move to other letters. |
| Switch while searching | Tap the active search field, or press Space when it’s empty. |
| Set favorites | Tap a letter, lift your finger, then hold the same letter to edit its favorites. Tap it again to switch between Apps and Contacts. You can also hold the home search bar or tap an empty letter’s favorites message. Green dots mark apps and blue dots mark contacts. |
| Open contact details | Hold a contact’s name. |
| Search inside an app | Tap **Lookup** beside the app, type a query, then tap the app icon in the bar. Set up links in **Launcher Settings → Lookup Apps**. |

## Using the launcher

On first launch after installation or upgrading from a version before 1.61, choose whether to allow contacts, enable the optional swipe-down accessibility service or set Index as the default home app. Tap **Done** to skip any choices. Hold the clock and choose **Permissions and setup** to return.

Find **Index Launcher** in Apps search or favorite it under **I**. Opening it returns you to the neutral home screen.

- Choose Index Launcher as the default Home app. Home resets the launcher. Back dismisses open shortcuts first. In search, press Back to hide the keyboard and keep your query and results visible. With the keyboard hidden, press Back to return home.
- Green dots mark favorite apps and blue dots mark favorite contacts. A letter can show both. Tap an empty favorites message to edit that letter in the current category.
- Tap the time for alarms, the date for your calendar or the battery for power settings. Hold any of the three for Launcher Settings.
- If a name search of four or more letters has no direct matches, **Did you mean?** shows suggestions for single-letter mistakes and adjacent swaps. Phone numbers stay literal.
- Tap the charcoal search bar to search apps. From a letter, search starts in the current category. Tap the active field to switch between Apps (green) and Contacts (blue) with the same query. Press Space in an empty search field to switch categories. Spaces work normally inside queries and in Lookup. Hold text for Android selection and clipboard controls.
- From home, tap a letter for favorite apps. Tap the selected letter to alternate between apps and contacts. Tapping or gliding from a different letter keeps the current category. Tap empty wallpaper, press Back after dismissing shortcuts, or press Home to reset to apps. To open a favorite in one gesture, press a letter and slide up to a row. Release to launch an app or show Call, Message and WhatsApp for a contact. Slide sideways within the starting row to change letters. Moving up across other rows keeps the chosen letter. Release over empty space to cancel. To use long-press shortcuts, lift your finger first and hold the app or contact directly.
- Hold the home search bar to edit favorites. Tap the bar to switch between apps and contacts before or after choosing a letter. Tapping the selected letter also switches categories. Choosing a different letter keeps the current category. Tap a row or star to save immediately. The checkmark or Back returns to the original letter and category.
- **#** works like a letter for names starting with numbers or symbols. Tap for favorites or glide up to a favorite. Hold the time and date row to open **Launcher Settings**.
- In **Launcher Settings → Lookup Apps**, filter the app list by name and choose an app. Saved aliases appear first. The list refreshes after new installs. For supported apps, the launcher checks suggested links against the installed app and fills in the first match. Review or edit it, then tap **Save**. Existing URLs take priority. Tap **Use default** to restore a suggestion. If there is no match, enter a search URL the app supports. Android can check link handling, but the app decides whether to show search results. For example, try `https://www.youtube.com/results?search_query={query}` for YouTube. Use `{query}` or `%s` for the encoded text. Without a placeholder, the launcher appends it. Select a configured app again to change or remove the URL.
- Tap **Lookup** next to an app in Apps search or letter favorites. In Apps search it appears on configured apps even without a favorite star, before and after filtering. The bar turns white and the current results stay visible. Type in **Search in [app name]** and tap the selected app’s icon in the bar or use keyboard Search. Only the chosen app receives the link. If the app cannot handle it, check its URL. After the keyboard closes, Back restores the original Apps filter or letter results.
- Hold a contact name in search, favorites or Edit Favorites to open their details in your Contacts app.
- Tap an app to launch it. Hold an app in favorites, Edit Favorites or search to show Rename, Play Store, App Info and Uninstall. While shortcuts are open, tap another app to move all four actions to it. This keeps your place without launching the app or changing its favorite status. In Edit Favorites, stars dim and stay disabled while shortcuts are open. Press Back to resume choosing favorites. In search and regular favorites, tap the selected app again or press Back to dismiss just the shortcuts. Android asks for confirmation before uninstalling.
- Rename changes the label, sorting and letter in Index Launcher only. Reset or save an empty name to restore the original. Favorites follow the new name.
- Open search for the full active list. Tap × to clear the query and keep searching in the same category. The closest match sits at the bottom. Enter opens it and the globe sends the typed query to Google in your browser.
- The home screen uses Android’s wallpaper. Hold an empty area or the clock and tap Change home wallpaper to open the system picker. Search and favorite editing use a solid background.
- Swipe down on the home screen, including the letters and Search bar, to open notifications. In search, swipe down on the input bar while the results remain scrollable. On devices that need it, the optional accessibility service opens the notification shade.

Allow contact access in Contacts mode to see contacts. Equivalent phone number formats share one result and favorite star. App and contact shortcut labels are white except for WhatsApp, which stays green. Favorites and custom app names stay in local app storage unless you export a backup.

## Backup and Restore

Hold the clock and open **Launcher Settings**. Under **Backup and Restore**, tap **Back up** and choose a private location for the `.indexbackup` file. It includes favorite apps and contact phone numbers, custom app names, app aliases, website aliases and icons, and the status bar preference. The file is unencrypted. Older backups still work. Index ignores the old category and icon position.

To restore, tap **Restore**, select the file, review the counts and confirm. This replaces the existing launcher configuration. A missing app or contact will appear when its matching app component or phone number is available again. Android permissions, wallpaper, installed apps and the address book are separate from the backup.

## Build

Use Bash on Linux or macOS with a full JDK 17 or 21, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. To use another SDK layout, set ANDROID_JAR and BUILD_TOOLS to the platform jar and build tools directory.

Run `bash build.sh` to run the checks and build `build/Index-Launcher-debug.apk`. To run only the Java checks, use `bash build.sh test`. No Gradle or external Java dependencies are required.

The script generates a local development key in the ignored build directory. It uses the same application ID as the original APK. Android requires the original signing key for in-place updates of that installation. Use an emulator or separate test device for development builds. Keep release keys and passwords out of Git.

## Project layout

- `app/src/main/java/com/jayflyhigh/indexlauncher/` contains the activity, notification service, search ranking, layout, wallpaper and gesture logic.
- `app/src/main/res/` contains icons, styles and service configuration.
- `tests/` contains standalone checks for layout, panel visibility, search, gestures and battery levels.
