# BerdinskiyBear's Armor HUD

Minecraft mod that adds a HUD widget that shows your current armor items.

This mod adds a minimalistic vanilla-like widget that shows your armor items and a warning if durability is low enough.
While other mods expect the player to look at numbers all over the screen, this mod allows to see your armor items
in a vanilla-style minimalistic widget without extra text or numbers. Position and other parameters of the widget
can be adjusted in a [configuration file](./config.md).

This mod is made for [Fabric Loader](https://fabricmc.net/use/ "Fabric").
If [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api "Fabric API") is installed,
one can reload the config same way as resource packs.
If [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu "Mod Menu")
and [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config "Cloth Config API") is installed,
then one can configure this mod using a config screen accessible through mods menu.

## Minecraft 1.19.4 Version

This branch contains a backported version for Minecraft 1.19.4.

### Working Features

- ✅ Armor HUD display
- ✅ Armor item rendering
- ✅ Low durability warning icons
- ✅ Armor breaking sound effect
- ✅ Boss bar push (prevents overlap with boss bars)

### Disabled Features (1.19.4 Compatibility Limitations)

Due to API differences between Minecraft versions, the following features are **not available** in 1.19.4:

- ⚠️ **Configuration Screen**: ukulib 0.6.1 uses a different API structure
- ⚠️ **Subtitle Push**: 1.19.4 lacks JOML library support (Matrix3x2fStack)
- ⚠️ **Empty Slot Icons**: TEXTURE_EMPTY_SLOTS field doesn't exist in 1.19.4's InventoryMenu
- ⚠️ **Bedrockify Compatibility**: Optional mod compatibility disabled
- ⚠️ **Keybinding Toggle**: Requires ukulib utilities not available in 1.19.4

### Technical Notes

This version uses:

- Fabric Loom 1.1-SNAPSHOT
- Gradle 8.3
- Java 17
- ukulib 0.6.1+1.19.4 (core functionality only)
- MixinExtras 0.2.0-beta.9

The core HUD functionality works perfectly, with configuration available through the config file at `.minecraft/config/ukus-armor-hud.json`.
