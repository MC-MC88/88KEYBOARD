<div align="center">

# KEYBOARD88

**Big, clear and private.** An Android keyboard you can reshape until it fits your hands and your eyes.

No ads · No internet permission · Everything stays on your phone

</div>

---

## Why it exists

Some people have big fingers. Some can't see small letters well. Some just aren't comfortable with technology.
KEYBOARD88 lets every user bend the keyboard to their own needs instead of the other way around.

## Features

- **Quick profiles** – Standard, Compact, Big hands, Low vision (one tap)
- **Live preview** – see key size, spacing, shape and colors change instantly
- **Move your keys** – tap two keys to swap them, long-press to hide one
- **Size controls** – key height, letter size and spacing, with big `−` / `+` buttons for easy adjusting
- **6 color themes** including a high-contrast one, plus your own background photo
- **4 typing languages** – Français, English, Español, العربية (with harakat)
- **Setup screen in 3 languages** – FR / EN / عربي (full RTL support)
- Layouts: Alphabet, AZERTY, QWERTY · optional separate accent keys
- Word suggestions that learn locally, clipboard button, sound and vibration options

## Install

1. Download the APK from the latest **Actions** run (artifact `KEYBOARD88`).
2. Install it, open **KEYBOARD88** and follow the two setup steps.

## Build

The project builds with GitHub Actions (Java 17, Gradle 8.7, AGP 8.5.2):

1. Upload `keyboard.zip` to the repository root.
2. Run **Actions → Unpack and Build**.
3. Download the `KEYBOARD88` artifact.

Local build: `gradle assembleDebug`

## Project layout

| Path | Purpose |
| --- | --- |
| `app/src/main/java/com/mc88/keyboard/Setup.java` | Setup screen (live preview, profiles, settings) |
| `app/src/main/java/com/mc88/keyboard/Keys.java` | The keyboard itself |
| `app/src/main/java/com/mc88/keyboard/Config.java` | Shared settings, layouts, themes |
| `app/src/main/res/drawable/logo_fg.xml` | Logo (adaptive icon foreground) |

---

Copyright (c) 2026 MC88. All rights reserved.
