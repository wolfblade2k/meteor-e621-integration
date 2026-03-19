# E621 HUD (Fabric 1.21.10 fork)

A GitHub-ready fork of the original Meteor e621 HUD addon, updated for **Minecraft 1.21.10**, **Fabric**, **Java 21**, and modern Meteor builds.

## What changed

- Ported from the older 1.19-era project layout to a 1.21.10 Fabric setup.
- Fixed Yarn mappings for 1.21.10.
- Updated texture creation for modern Minecraft/Fabric APIs.
- Replaced the old Meteor `GL` render path with `HudRenderer.texture(...)`.
- Added safer image loading state handling.
- Added `blacklist` and `manual-refresh` settings.
- Added aspect-ratio-aware `Fit` rendering mode.

## Requirements

- Java 21
- Minecraft 1.21.10
- Fabric Loader
- A compatible Meteor client build for 1.21.10

## Build

### Windows

```bat
gradlew.bat build
```

### Linux / macOS

```bash
./gradlew build
```

Built jars will be in:

```text
build/libs
```

Use the jar that does **not** end with `-sources.jar`.

## Development notes

- Main addon entrypoint: `anticope.esixtwoone.E621Hud`
- HUD element: `anticope.esixtwoone.ImageHUD`
- Mod id: `e621-hud`

## Meteor usage

This addon registers a **HUD element**, not a normal Meteor module.

To use it:

1. Open Meteor
2. Open the HUD editor
3. Add `e621-image`
4. Configure tags / blacklist / refresh settings

## Settings added in this fork

- `blacklist`: excludes tags by prepending `-tag`
- `manual-refresh`: refreshes immediately when toggled
- `scale-mode`: `Stretch` or `Fit`
- `show-status-text`: shows loading/error status

## Project status

This fork is prepared for publishing to GitHub as source.

Before making it public, review the code and the content sources it fetches to make sure they match your intended use and platform rules.
