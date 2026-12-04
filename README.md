# Foldable Orientation for Defold

Keep your game's usual orientation on Android phones and let Android choose the orientation on a foldable's large display. The extension runs automatically with zero Lua calls and uses only Android framework APIs.

## Install

1. Add `https://github.com/tocaRepo/extension-foldable-orientation/archive/refs/tags/v1.zip` to **Project → Dependencies** in `game.project`.
2. With the stock Defold Android manifest, leave **Display → Dynamic Orientation** off for a portrait game. Projects with a custom manifest should set the game's original orientation there.
3. Fetch libraries and rebuild the Android app.

## Minimal example

For a portrait game using Defold's stock Android manifest, add these settings to your existing `game.project` sections. If the project already has dependencies, use the next dependency index.

```ini
[project]
dependencies#0 = https://github.com/tocaRepo/extension-foldable-orientation/archive/refs/tags/v1.zip

[display]
dynamic_orientation = 0
```

Run **Project → Fetch Libraries** and rebuild for Android. The extension starts automatically when the app launches.

## How it works

On Android 11 or later, the extension checks whether the device advertises a hinge-angle sensor. On qualifying devices it allows Android's `fullUser` orientation policy when the active display's shorter side is at least 600 dp. It checks the display size independently of the current game viewport, so portrait letterboxing does not affect the size check. The extension restores the game's original orientation request after returning to a compact display.

Display changes, configuration changes, and app focus refresh the check. Regular phones, Android 10 and below, and other platforms use their original orientation behavior.

The size threshold is a heuristic for a foldable's large display. Some foldables do not advertise the sensor or have a large display below the threshold. Android still controls the final rotation and can apply its own orientation and windowing policies. The extension leaves the game layout to Defold.

## Device check

- On a regular phone, rotate the device and check that a portrait game stays in portrait.
- Launch on a foldable's cover display and check its portrait behavior. Unfold in-game and check that the game's viewport expands. Fold again and check that it returns to portrait.
- Launch while unfolded and repeat with system auto-rotate on and off to check the device's rotation policy.

## License

MIT. The software is provided as is, without warranty or liability. See [LICENSE](LICENSE).
