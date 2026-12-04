# Mog Virtual Keyboard (MVK) – Experimental 1.0

Android IME prototype for Roman input → Burmese/Arakanese Unicode output.

## Current status
- Android Input Method Service (IME) scaffold.
- QWERTY key layout.
- Automatic transliteration mode.
- Suggestion mode with a user-editable dictionary.
- Separate mapping and dictionary JSON assets.
- No guessed Mog spellings are included.

## Important: add your verified Romanization rules
Edit `app/src/main/assets/roman_map.json`:

```json
{
  "mappings": {
    "YOUR_ROMAN_SEQUENCE": "YOUR_VERIFIED_UNICODE_OUTPUT"
  }
}
```

Replace the placeholders with your actual rules. Longer sequences are matched before shorter sequences.

Add verified word suggestions to `dictionary.json`:

```json
{
  "words": [
    {"roman": "your_verified_roman_word", "script": "your_verified_mog_script_word"}
  ]
}
```

These are schema examples, not actual Mog vocabulary.

## Build
1. Open this folder in Android Studio.
2. Allow Gradle sync and install Android SDK Platform 35 (or adjust compileSdk to your installed SDK).
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the debug APK on your Android phone.
5. Android Settings > General management > Keyboard list and default (wording may vary) > enable Mog Virtual Keyboard.
6. Choose it from the input-method picker in any text field.

## Known prototype limitations
- The first prototype uses a basic longest-match transliteration engine.
- It does not yet implement context-sensitive vowel signs, reordering, tone rules, conjunct composition, or a full Mog spell-checker.
- Suggestion mode requires a verified dictionary.
- Romanization rules must be supplied and tested before the keyboard can be considered accurate.
- Android SDK/Gradle build has not been run in this environment; this is a source project, not a compiled APK.

## Next input required
Provide your Romanization chart or a table of at least 20 verified Roman → Mog Unicode examples, including vowels, consonants, vowel signs and special combinations. This will be used to implement and test the real transliteration engine.


## Provisional Mog Romanization mapping (user-reviewed draft)
The mapping asset now includes:
- Proposed consonants: k/kh/g/gh/ng, c/ch/j/jh/ny, retroflex ṭ-series, dental t-series, p-series, y/r/l/w/s/h/ḷ.
- Independent vowels and dependent vowel signs.
- Contextual medials y/r/w/h after a consonant.
- Sample stacked-consonant sequences based on the user's supplied examples.

Important unresolved points:
- `o` and `ō` are provisional; confirm which one should produce `ော` and which should produce `ို`.
- Roman input keys for asat `်`, creaky tone `့`, high tone `း`, and anusvara `ံ` have not been assigned.
- `c/ch`, `w`, `s`, `ny` require validation against the user's spoken Mog pronunciation.
- This is an initial rule engine, not yet a complete syllable parser. Complex stacked consonants, reordering, coda parsing, and tone rules need additional testing.


## Confirmed mapping decisions (user-approved)
- `ch` → `စ`
- `chh` → `ဆ`
- `o` → `ော` (dependent vowel sign)
- `ō` → `ို` (dependent vowel sign)
- `ny` → `ည`

## Provisional special-mark shortcuts
- `;` → `်` (asat)
- `^` → `့` (creaky tone mark)
- `:` → `း` (high tone mark)
- `~` → `ံ` (anusvara)

These punctuation shortcuts are a proposed convention to make the marks accessible. They can be reassigned. The transliteration engine now processes them after a syllable as well as when typed alone.

## Build APK from Android phone using GitHub Actions (cloud build)
1. Create a GitHub account and sign in using Chrome on your Android phone.
2. Create a new repository named `MogVirtualKeyboard` (Public or Private).
3. Upload the **contents of this project folder** to the repository root (the `.github` folder must also be uploaded).
4. Open the repository's **Actions** tab and select **Build Mog Virtual Keyboard APK**.
5. Tap **Run workflow** if it has not started automatically after upload.
6. When the workflow finishes successfully, open that run and download the artifact named `MogVirtualKeyboard-debug-APK`.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Tap it to install; allow installation from that source if Android asks.

This workflow builds a **debug/testing APK**, not a signed Play Store release. The app remains an experimental prototype; transliteration accuracy is limited by the current provisional rules and dictionary.
