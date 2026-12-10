<div align="center">
  <img src="src/main/resources/assets/pocket-shulkers/icon.png" alt="Pocket Shulkers Icon" width="96" height="96" />

  # Pocket Shulkers

  **Open Shulker Boxes directly from your inventory and upgrade them at a Smithing Table with Vanilla+ Vacuum, Filtered Vacuum, and Dispenser trims.**

  [![Minecraft 26.4](https://img.shields.io/badge/Minecraft-26.4-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://modrinth.com/mod/pocket-shulkers)
  [![Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=for-the-badge)](https://fabricmc.net/)
  [![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)
</div>

---

## Features

- **Right-Click Shulker Boxes in Your Inventory:** Open any Shulker Box (all 17 colors) directly from your inventory by right-clicking it with an empty cursor — no need to place it on the ground. The open Shulker Box slot is safely locked while open to prevent accidental moves or dupes.
- **3 Vanilla+ End City Smithing Templates:** Found in **End City Treasure** chests and duplicatable in a Crafting Table using the standard **7 Diamonds + Base Material + Template** recipe.
- **3D Edge Trims on All 17 Shulker Box Colors:** Upgraded Shulker Boxes display crisp 3D edge trims using Minecraft's real **Obsidian**, **Crying Obsidian**, and **Dispenser** textures — both in your inventory/hand and when placed in the world, while preserving all contents and color.
- **Compatible with [Stack Control](https://modrinth.com/mod/stack-control):** All vacuum and dispenser operations respect custom `maxStackSize` values.
- **Bilingual (EN / ES):** Full `en_us`, `es_es`, and `es_mx` translations.

---

## Smithing Upgrades

### 1. Vacuum Shulker Box (Obsidian Trim)
- **Found in:** End City chests
- **Duplicate:** `1x Vacuum Template` + `1x Obsidian` + `7x Diamonds`
- **Smithing Table:** `Vacuum Template` + `Any Shulker Box` + `Obsidian`
- **Behavior:** Acts as a seamless extension of your inventory in **strict slot order**. Empty inventory slots before the Shulker Box fill first; once the Shulker Box's slot is reached, picked-up items automatically flow into the Shulker Box until full.

### 2. Filtered Vacuum Shulker Box (Crying Obsidian Trim)
- **Found in:** End City chests
- **Duplicate:** `1x Filtered Vacuum Template` + `1x Crying Obsidian` + `7x Diamonds`
- **Smithing Table:** `Filtered Vacuum Template` + `Any Shulker Box` + `Crying Obsidian`
- **Behavior:** Acts as an automatic content filter. Whenever you pick up an item whose type is **already stored inside** this Shulker Box, it goes straight into the Shulker Box until full (even if earlier inventory slots are empty).

### 3. Dispenser Shulker Box (Dispenser Trim)
- **Found in:** End City chests
- **Duplicate:** `1x Dispenser Template` + `1x Dispenser` + `7x Diamonds`
- **Smithing Table:** `Dispenser Template` + `Any Shulker Box` + `Dispenser`
- **Behavior:** While building, when you place the last block in your hand, it automatically refills your hand with up to a full stack (or whatever remains) of that exact block from the Dispenser Shulker Box.

---

## Configuration (`config/pocket-shulkers.json`)

Configurable directly in-game via **Mod Menu** (zero extra dependencies) or on a dedicated server via `config/pocket-shulkers.json` (run `/reload` to apply loot changes live):

```json
{
  "allowRightClickOpen": true,
  "enableVacuumUpgrade": true,
  "enableFilteredVacuumUpgrade": true,
  "enableDispenserUpgrade": true,
  "endCityTemplateChance": 0.22,
  "vacuumWeight": 1,
  "filteredVacuumWeight": 1,
  "dispenserWeight": 1
}
```

## Requirements

- **Minecraft:** `26.4`
- **Mod Loader:** Fabric Loader `>= 0.20.1`
- **Required:** [Fabric API](https://modrinth.com/mod/fabric-api)
- **Optional:** [Mod Menu](https://modrinth.com/mod/modmenu) (for in-game configuration)

## License

MIT License — Created by Miguel Dubois ([MiguelDP4](https://github.com/MiguelDP4)).
