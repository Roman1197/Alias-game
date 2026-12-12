# תסביר! (Explain!)

An original Hebrew word-explaining party game for Android, built with Kotlin Multiplatform and Compose Multiplatform.

## How to play

1. Split into 2 to 6 teams and set the turn length and the score needed to win.
2. On your team's turn, one player takes the phone and explains the word on screen without saying it.
3. Tap **✓ נכון** when your team guesses it, or **✗ דלג** to skip.
4. When time runs out, the last word can still be guessed. Then review the turn and fix any mis-taps.
5. Turn score = correct answers minus skips (you can switch off the skip penalty).
6. After every team has played the same number of turns, the team with the most points wins once it reaches the target. A tie at the top means another round.

Tap the word card to pause. The app has about 1,470 words in 14 categories, and you can choose which categories to play with.

## Install on your phone

Every push to `main` builds a signed APK in GitHub Actions.

- **Easiest:** open the repo's **Releases** page on your phone, open the newest `build-N` release, and tap the `.apk` file under *Assets*.
- **Or:** open the **Actions** tab, pick the latest green "Build APK" run, and download the `alias-game-apk-N` artifact (a zip containing the APK; you must be signed in to GitHub).

Android will ask you to allow installing apps from your browser or files app the first time. New builds install over the old one.

## Adding words

Words live in `words/*.txt` (first line: `# Category name|emoji`, then one word or phrase per line). After editing, regenerate the Kotlin files:

```
python3 scripts/generate_words.py words composeApp/src/commonMain/kotlin/com/aliasgame/hebrew/words
```

The script drops duplicates and prints the count per category.

## Optional: your own signing key

By default CI creates a signing key once and keeps it in the Actions cache. GitHub clears caches that go unused for 7 days, and then the next build gets a new key, so you would need to uninstall the old app once. To avoid that, add these repository secrets: `SIGNING_KEYSTORE_BASE64` (base64 of a .jks file), `SIGNING_KEYSTORE_PASSWORD` and `SIGNING_KEY_ALIAS`.

## Build locally

```
./gradlew :composeApp:assembleDebug
```

Needs JDK 17+ and the Android SDK.
