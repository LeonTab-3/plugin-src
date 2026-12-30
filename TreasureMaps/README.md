# TreasureMaps

Fish or find old maps and dig for the treasure that they show.

**[Download TreasureMaps.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TreasureMaps-v1.0/TreasureMaps.jar)** · Category: World & Survival

## How it works

A map in your hand shows the direction and the distance when you right-click. Dig up the ground at the right place to find the treasure.

## Installation

1. Put `TreasureMaps.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/treasuremap` | Gives you or another player a treasure map | `/treasuremap [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `treasuremaps.give` | Get a treasure map by command | op |

## Configuration

After the first start the settings are in `plugins/TreasureMaps/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Percent of all caught fish and of all killed zombies with a map
fishing: 4
zombies: 1
# How far away the treasure is
nearest: 100
farthest: 400
loot:
  - "DIAMOND 3"
  - "EMERALD 6"
  - "GOLD_INGOT 12"
  - "GOLDEN_APPLE 2"
  - "EXPERIENCE_BOTTLE 16"
  - "ENDER_PEARL 6"
  - "NAME_TAG"
# How many of them are in one treasure
pieces: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
