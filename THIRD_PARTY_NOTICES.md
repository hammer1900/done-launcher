# Third-party notices

Still is licensed under GPL-3.0-or-later (see `LICENSE`). Its application code
uses the following runtime libraries, each under its own licence:

- AndroidX / Jetpack (Core KTX, Activity Compose, Lifecycle, DataStore,
  Compose UI/Foundation/Material3) — Apache License 2.0.
- Kotlin standard library and kotlinx.coroutines — Apache License 2.0.

## Bundled fonts

- **Poppins** (`app/src/main/res/font/poppins_regular.ttf`, unmodified
  Regular weight from Google Fonts `ofl/poppins`) — Copyright 2020 The Poppins
  Project Authors (https://github.com/itfoundry/Poppins), licensed under the
  SIL Open Font License, Version 1.1. The full licence text ships in the app at
  `app/src/main/assets/licenses/Poppins-OFL.txt` and is shown in Still's
  Privacy & credits via “Read font licence”. The font file remains under the
  OFL and is not relicensed under GPL.

## Bundled icons

- **Phosphor Icons** (Light weight: `camera`, `gear-six`, `phone`,
  `squares-four` for shortcut glyphs; `arrow-counter-clockwise` and the 16
  picker glyphs `camera`, `phone`, `chats-circle`, `globe`, `music-note`,
  `image`, `video-camera`, `game-controller`, `calendar-blank`, `clock`,
  `cloud-sun`, `map-pin`, `envelope`, `note`, `folder`, `gear-six`; converted
  from SVG to Android vector drawables in
  `app/src/main/res/drawable/ic_shortcut_*.xml` and
  `app/src/main/res/drawable/ic_icon_*.xml`, source
  https://github.com/phosphor-icons/core commit
  `2b75f3ad12b420c9504ef05df8d2564a28f8500e`) — Copyright 2023 Phosphor
  Icons (https://phosphoricons.com), licensed under the MIT License. The full
  licence text ships in the app at
  `app/src/main/assets/licenses/Phosphor-MIT.txt`.

No third-party launcher code or assets are included, other than the licensed
Phosphor shortcut icons and Poppins font above. Weather images, brand marks
and competitor copy are never bundled.
