# TreasureHunt

A buried treasure that players find with hot and cold hints.

**[Download TreasureHunt.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TreasureHunt-v1.0/TreasureHunt.jar)** · Category: Minigames & Events

## How it works

Every hour a treasure is buried somewhere within 1000 blocks around the spawn. `/treasure` tells you how warm or cold you are. Walk around, ask again and dig when you are right above it.

## Installation

1. Put `TreasureHunt.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/treasure` | Tells you how close you are, or starts and stops a hunt | `/treasure, /treasure start or /treasure stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `treasurehunt.manage` | Start and stop a hunt | op |

## Configuration

After the first start the settings are in `plugins/TreasureHunt/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
world: world
# How far from the spawn the treasure can be, in blocks
radius: 1000
# Minutes between two treasures
interval-minutes: 60
# With fewer players online, no treasure is hidden
min-players: 2
# Seconds between two hints for a player
hint-seconds: 15
loot:
  - "DIAMOND 6"
  - "GOLDEN_APPLE 3"
  - "EXPERIENCE_BOTTLE 24"
  - "EMERALD 10"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
