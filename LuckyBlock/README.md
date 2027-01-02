# LuckyBlock

Blocks that contain luck or trouble.

**[Download LuckyBlock.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LuckyBlock-v1.0/LuckyBlock.jar)** · Category: Abilities, Gems & Items

## How it works

Craft one from eight gold ingots around a dropper, place it and break it. You get loot, good effects or a small disaster. The config.yml says what can happen and how often.

## Installation

1. Put `LuckyBlock.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/luckyblock` | Gives lucky blocks to a player | `/luckyblock <player> [amount]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `luckyblock.give` | Give lucky blocks to players | op |

## Configuration

After the first start the settings are in `plugins/LuckyBlock/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Players can craft a lucky block from 8 gold ingots around a dropper
craftable: true
# What can happen. A higher number happens more often, 0 never.
outcomes:
  LOOT: 55      # One line from the loot list below
  BLESSING: 15  # Good potion effects
  LAUNCH: 10    # Up into the air, but with a soft landing
  ZOMBIES: 12   # A few zombies
  TNT: 8        # Hurts, but destroys no blocks
loot:
  - DIAMOND 2
  - EMERALD 6
  - IRON_INGOT 16
  - GOLD_INGOT 12
  - GOLDEN_APPLE 1
  - ENDER_PEARL 4
  - EXPERIENCE_BOTTLE 12
  - COOKED_BEEF 16
  - NETHERITE_SCRAP 1
  - DIRT 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
