# Changelog

## 2026.12.4

- Fixed: on Forge 26.1.2, 26.2 and 26.3, the mod removed Minecraft's own outline around the block you look at.
- Fixed: on NeoForge and Fabric 1.21.1, 26.1.2, 26.2 and 26.3, a dedicated server crashed while loading the mod.
- Fixed: on Fabric, the mod logged a mixin configuration error at startup.
- Fixed: on Forge 1.21.1, the area preview around a torch was drawn in the wrong place when you looked around.
- Replaced calls that Minecraft 26.3 and the Fabric API have deprecated.
- Forge 26.2 servers need Forge 65.1.10 or newer; Forge 65.1.7 itself crashes on a dedicated server.

## 2026.12.3

- Fixed: on Forge 1.21.1, 26.1.2, 26.2 and 26.3, a dedicated server crashed while loading the mod.

## 2026.12.2

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.
- Fixed: on Minecraft 26.3, left click in the torch configuration screen stepped settings backwards and right click did nothing. Minecraft 26.3 numbers the mouse buttons 1 (left), 2 (middle) and 3 (right).

## 2026.12.1
- Initial release of **Torches Remastered** for Fabric, Forge, and NeoForge (Minecraft `1.21.1`, `26.1.2`, `26.2`, `26.3`).
- Added 4 colorized utility torches (standing + wall-mounted): **Mob Torch**, **Creature Torch**, **Sanctuary Torch**, and **Chrono Torch**.
- Added compact **Shift + Right-Click** Dark / Medium / Light themed configuration GUI with bounds wireframe preview, redstone modes, entity whitelist/blacklist filtering, and non-stacking tick acceleration.
