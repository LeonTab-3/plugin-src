# RareDrops

Every monster has a rare thing that it only drops once in a long time.

**[Download RareDrops.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RareDrops-v1.0/RareDrops.jar)** · Category: World & Survival

## How it works

Looting makes a rare drop more likely, by a quarter for every level. The whole server hears about it.

## Installation

1. Put `RareDrops.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/raredrops` | Shows what the monsters can drop | `/raredrops` |

## Configuration

After the first start the settings are in `plugins/RareDrops/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Percent and the item
drops:
  ZOMBIE: "0.5 GOLDEN_CARROT 8"
  SKELETON: "0.5 SPECTRAL_ARROW 16"
  CREEPER: "0.5 TNT 4"
  SPIDER: "0.5 COBWEB 8"
  ENDERMAN: "0.5 ENDER_EYE 4"
  WITCH: "2 GOLDEN_APPLE 2"
  BLAZE: "1 ANCIENT_DEBRIS"
  WITHER_SKELETON: "1 NETHERITE_SCRAP"
  DROWNED: "1 HEART_OF_THE_SEA"
  PHANTOM: "2 ELYTRA"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
