# Tree Forge

Tree Forge is a client-side Fabric mod for Minecraft `26.1.2` that generates curated custom tree previews in-game. The first MVP targets one reliable preset: a custom oak with adjustable height, branch density, leaf density, canopy size, seed rerolling, ghost outlines, creative singleplayer placement, and JSON preset export.

## Current MVP

- `/treeforge` opens the generator screen
- `G` opens the same screen from a keybind
- Curated oak generator with trunk curve, branches, canopy clusters, roots, and simple quality rejection
- Ghost outline preview at the targeted block
- Reroll, rotate, save JSON, and integrated creative-world placement controls
- Optional Mod Menu config entry

Saved JSON presets are written to:

```text
config/treeforge/presets/
```

## Requirements

- Minecraft `26.1.2`
- Fabric Loader `0.19.3+`
- Fabric API `0.151.0+26.1.2`
- Java `25`

## Build

```bash
./gradlew build
```

On Windows:

```powershell
.\gradlew.bat build
```
