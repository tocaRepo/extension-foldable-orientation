# Foldable Orientation for Defold

Keep portrait gameplay on Android phones and foldable covers. Allow rotation on larger foldable displays and tablets. The extension runs automatically with zero Lua calls and uses only Android framework APIs.

## Install

1. Add `https://github.com/tocaRepo/extension-foldable-orientation/archive/refs/tags/v1.1.zip` to **Project → Dependencies** in `game.project`.
2. Set `dynamic_orientation = 1` in the `[display]` section. The extension adds `android:resizeableActivity="true"` to Defold's launcher activity. Projects with a custom Android activity should verify that their merged manifest allows rotation and resizing.
3. Fetch libraries and rebuild the Android app.

## Minimal example

Add these settings to the existing sections in `game.project`. If the project already has dependencies, use the next dependency index.

```ini
[project]
dependencies#0 = https://github.com/tocaRepo/extension-foldable-orientation/archive/refs/tags/v1.1.zip

[display]
dynamic_orientation = 1
```

Run **Project → Fetch Libraries** and rebuild for Android. The extension starts automatically when the app launches.

## How it works

The extension uses the shorter side of the active display's maximum window bounds in density-independent pixels (dp). It requests `userPortrait` below **600 dp** or when the display size is unknown, and `fullUser` at **600 dp** or above. Android 10 and earlier use real display metrics. Split-screen keeps the policy of the full display.

It checks at startup and refreshes on display changes, configuration changes, and app focus. Android applies its own rotation and windowing policies, including the user's auto-rotate preference on large displays.

Use the current Defold window size when laying out your game. Check that the artwork, touch targets, and any active gameplay survive window resizing.

## Device check

- Cold-launch on a compact phone held sideways and check that the game opens in portrait.
- Launch on a foldable's cover display and check its portrait behavior. Unfold in-game and check that the game's viewport expands. Fold again and check that it returns to portrait.
- Rotate an unfolded foldable or tablet with auto-rotate enabled. Resize in split-screen and check that the display's orientation policy stays the same.

## License

MIT. The software is provided as is, without warranty or liability. See [LICENSE](LICENSE).
