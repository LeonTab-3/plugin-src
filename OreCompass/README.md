# OreCompass

A compass that points to the nearest ore of the kind you want.

**[Download OreCompass.jar](https://github.com/LeonTab-3/plugin-src/releases/download/OreCompass-v1.0/OreCompass.jar)** · Category: World & Survival

## How it works

Craft it from a compass with a diamond above and raw iron on both sides. Sneak and right-click to choose the ore, right-click to search it. The deepslate kinds are found too.

## Installation

1. Put `OreCompass.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/orecompass` | Gives you the compass | `/orecompass [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `orecompass.give` | Get the compass without crafting | op |

## Configuration

After the first start the settings are in `plugins/OreCompass/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks around you, up to 16
radius: 10
ores: [COAL_ORE, IRON_ORE, GOLD_ORE, REDSTONE_ORE, LAPIS_ORE, DIAMOND_ORE, EMERALD_ORE]
cooldown: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
