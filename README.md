# ChessCheat (Android)

An Android arm64 prototype with a local Stockfish UCI engine and a floating move-arrow layer.

## Current functionality
- Paste a FEN position into the app.
- Run Stockfish at a selectable search depth.
- Display the returned UCI move as a floating arrow.
- Request Android's draw-over-other-apps permission when first enabling the arrow.

## Important limitations
This initial build does **not** automatically recognize chess pieces or read moves from chess.com. The FEN must be entered manually. The arrow currently assumes a centered square board occupying 82% of screen width, with White at the bottom. Board detection, theme-independent piece recognition, and automatic move tracking are not implemented yet.

## Build
The GitHub Actions workflow builds Stockfish for Android arm64, packages it into the APK, builds the debug APK, and uploads it as an Actions artifact. Open **Actions → Build Android APK → latest successful run → Artifacts** to download it.

## Requirements
- Android 8.0+ (API 26+)
- ARM64 Android device
- Permission to display over other apps

Stockfish is distributed under the GNU General Public License (GPL-3.0). See the upstream [Stockfish project](https://github.com/official-stockfish/Stockfish).
