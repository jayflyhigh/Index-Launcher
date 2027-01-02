# Gesture typing vocabulary

The packaged English word list is a **modified version** of the locally installed SCOWL/Hunspell en_US dictionary, generated with `tools/build_swipe_dictionary.py`. It normalizes to the alphabet keyboard, excludes NOSUGGEST and compound-only entries, and expands eligible affix rules. Full upstream copyright and license notices are included in `app/src/main/res/raw/swipe_dictionary_license.txt` and in the APK.

The launcher also indexes the user's app, contact and Lookup names offline. A deliberate pause-and-swipe mode and a path-corner fallback permit novel spellings beyond the dictionary.
