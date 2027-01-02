# ExtraRecipes

Craft things that have no recipe, such as saddles and name tags.

**[Download ExtraRecipes.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ExtraRecipes-v1.0/ExtraRecipes.jar)** · Category: World & Survival

## How it works

`/recipes` shows everything that you can craft in addition, such as saddles and name tags. The items can lie anywhere on the crafting table. Add your own recipes to the config.yml.

## Installation

1. Put `ExtraRecipes.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/recipes` | Shows all extra recipes | `/recipes` |

## Configuration

After the first start the settings are in `plugins/ExtraRecipes/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The items can lie anywhere on the crafting table. Nine at most.
recipes:
  - result: "SADDLE 1"
    from: ["LEATHER 5", "IRON_INGOT 2", "STRING 1"]
  - result: "NAME_TAG 1"
    from: ["PAPER 1", "STRING 1", "IRON_NUGGET 1"]
  - result: "COBWEB 1"
    from: ["STRING 9"]
  - result: "BELL 1"
    from: ["GOLD_INGOT 7", "STICK 1"]
  - result: "IRON_HORSE_ARMOR 1"
    from: ["IRON_INGOT 7", "LEATHER 1"]
  - result: "GOLDEN_HORSE_ARMOR 1"
    from: ["GOLD_INGOT 7", "LEATHER 1"]
  - result: "DIAMOND_HORSE_ARMOR 1"
    from: ["DIAMOND 7", "LEATHER 1"]
  - result: "EXPERIENCE_BOTTLE 4"
    from: ["GLASS_BOTTLE 4", "LAPIS_LAZULI 4", "GLOWSTONE_DUST 1"]
  - result: "LEATHER 1"
    from: ["ROTTEN_FLESH 9"]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
