# Schemes Interceptor

English | [简体中文](README.md)

An Android application that intercepts multiple URL Schemes based on configuration. Each Scheme has an immediate transparent interception option and an app-name-plus-“Timer” option that opens a stopwatch page. Users can manage both options together by Scheme from the settings screen.

## Screenshots

<img src="./img/choice_en.png" alt="Scheme chooser (English)" height="480">

## Features

- Automatically generates URL Scheme `activity-alias` entries from `schemes.json`.
- Deduplicates identical Schemes and merges descriptions, for example `QQ / TIM`.
- Finishes the transparent interception Activity immediately after receiving an intent.
- Shows a millisecond stopwatch starting at zero in the app-name-plus-“Timer” option, pauses it while the app is in the background, and offers automatic return after 15, 30, 46 or 60 seconds. The selected option stays highlighted and can be canceled by tapping it again. A manual return button is also available.
- Displays all Scheme entries in a RecyclerView settings screen.
- Shows other installed applications that handle each Scheme, excluding this application.
- Sorts entries alphabetically by Scheme.
- Searches and filters by Scheme or description.
- Enables or disables an individual Scheme alias with `SwitchCompat`.
- Shows schemes with other available installed handlers by default; “Show all apps” reveals the full list.
- Provides a “Jump records” menu that automatically saves complete URIs received by this app, with search, raw/decoded display, original URI copy, delete and clear actions. Optional accessibility window switch observations do not establish caller relationships or reveal other apps’ original URIs.
- Includes basic internationalization: English is the default UI language and Simplified Chinese is provided; `desc` supports device-locale selection.
- Builds the APK automatically with GitHub Actions and uploads the build artifact.

## Scheme Configuration

The configuration file is:

`app/src/main/assets/schemes.json`

It contains a JSON array. Each entry requires `scheme` and `desc`, with an optional `example`. Add a separate entry for each application, even when multiple applications use the same Scheme:

```json
[
  {
    "scheme": "mqq",
    "desc": {
      "zh": "QQ",
      "en": "QQ"
    }
  },
  {
    "scheme": "mqq",
    "desc": {
      "zh": "TIM",
      "en": "TIM"
    }
  },
  {
    "scheme": "weixin",
    "desc": {"zh": "微信", "en": "WeChat"}
  }
]
```

### Localized `desc` Values

`desc` must be a language-to-description object. Keys are two lowercase letters such as `zh` and `en`, optionally followed by an uppercase region code such as `zh-CN`; `en` is required:

```json
"desc": {
  "zh-CN": "微信",
  "zh": "微信",
  "en": "WeChat"
}
```

The device language and region are checked first (for example, `zh-CN`), then the language (`zh`), and finally `en`. Literal strings and script tags are not supported.

### Debugging with `example`

```json
{
  "scheme": "market",
  "desc": {"zh": "Android 应用市场", "en": "Android App Market"},
  "example": "market://details?id=moe.shuvi.schemesinterceptor"
}
```

Long-press an entry to fill its example into the debug field, or its scheme if no example is configured. Debugging a bare scheme or an empty `scheme://` also uses the configured example when available, otherwise `scheme://`. Complete URIs remain unchanged.

Examples must use the entry’s scheme and URL-encode whitespace. Duplicate entries for a scheme may omit the example or share the same example; conflicting values are rejected during the build.

A Scheme must follow URL Scheme syntax: it starts with an ASCII letter and may be followed by letters, digits, `+`, `-`, or `.`. [Scheme matching in the Android framework is case-sensitive, unlike the RFC. As a result, always specify schemes using lowercase letters.](https://developer.android.com/guide/topics/manifest/data-element#scheme)

## Contributing Schemes

Contributions that add or correct Scheme entries in [`app/src/main/assets/schemes.json`](app/src/main/assets/schemes.json) are welcome through pull requests.

Before submitting, please follow these guidelines:

1. Add only URL Schemes that are registered by a real Android app and can be verified. State the associated app and verification source in the pull request.
2. Each object represents one `scheme` and the app it belongs to. Keep separate entries when several apps use the same Scheme so their descriptions can be merged in the UI.
3. Do not add duplicate `scheme`/`desc` combinations for an app. Prefer updating an existing entry when correcting an app.
4. Use lowercase Scheme names that satisfy the URL Scheme syntax above. `desc` must use two-letter language keys or language-region keys and short, recognizable app names, with an `en` fallback.
5. Keep the JSON valid and preserve the file's existing formatting. Place new entries near related apps to keep the list maintainable.
6. `example` may contain public debugging paths and parameters. Do not include account details, tokens or other sensitive data.

After modifying the file, run a build to confirm both JSON parsing and automatic Manifest generation succeed:

```bash
gradle build
```

In the pull request, summarize the added or changed Schemes, their associated apps, and the validation method or source.

## Building

### Requirements

- Android Studio or a Gradle installation
- JDK 17
- Android SDK 37
- Android Gradle Plugin 9.3.0

Use a compatible Gradle 9.7.1 installation:

```bash
gradle build
```

Build outputs are written to:

```text
app/build/outputs/apk/
```

Each build type produces ARMv7, ARMv8, x86, x86_64, and Universal APKs. File names include the architecture and build type, for example:

```text
app-ARMv7-release.apk
app-ARMv8-debug.apk
app-Universal-release-unsigned.apk
```

Debug APKs are signed with the committed `debug.keystore`. Release builds enable R8 code shrinking, optimization, and resource shrinking, but no release signing configuration is currently provided, so release APKs are unsigned.

To install the debug APK:

```bash
gradle installDebug
```

## Automatic Manifest Generation

[gradle/scheme-manifest.gradle](gradle/scheme-manifest.gradle) runs before the main Manifest is processed and replaces:

- `<!-- SCHEME_QUERIES -->` with the generated `<queries>` intents;
- `<!-- SCHEME_ALIASES -->` with the generated `<activity-alias>` entries.

The source template is:

`app/src/main/AndroidManifest.xml`

Each Scheme generates a transparent interception alias targeting `.BlankActivity` and an app-name-plus-“Timer” alias targeting `.TimedBrowseActivity`. Both options share the Scheme's enable switch.

## Project Structure

```text
.
├── app/
│   └── src/main/
│       ├── assets/schemes.json
│       ├── java/moe/shuvi/schemesinterceptor/
│       │   ├── BlankActivity.java
│       │   ├── SchemeAdapter.java
│       │   ├── SchemeManager.java
│       │   └── SettingsActivity.java
│       └── res/
├── gradle/
│   └── scheme-manifest.gradle
└── .github/workflows/build.yml
```

## GitHub Actions

The workflow at `.github/workflows/build.yml` runs on pushes, pull requests, and manual dispatches. It:

1. Checks out the source code;
2. Sets up JDK 17;
3. Sets up Gradle 9.7.1;
4. Runs `gradle assembleDebug assembleRelease`;
5. Discovers each APK dynamically and uploads it as an individual, unarchived artifact named after the APK, so a specific architecture and build type can be downloaded independently.

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE) (GPL-3.0).

You may use, study, copy, modify, and distribute this project under the terms of GPLv3. Distribution of this project or derivative works must comply with the applicable GPLv3 requirements, including retaining copyright and license notices and providing the corresponding source code or a way to obtain it.

This project is provided “as is”, without warranty of any kind. See [LICENSE](LICENSE) for the complete license terms.
