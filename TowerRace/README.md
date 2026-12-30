# TowerRace

Build a tower as fast as you can. Who reaches the height first wins.

**[Download TowerRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TowerRace-v1.0/TowerRace.jar)** · Category: Minigames & Events

## How it works

Everybody has an own small platform in the air and may throw snowballs at the others. Everybody joins with /towerrace and needs an empty inventory. The team starts the round with /towerrace start. Without own places from /towerrace addspawn it begins where the starting player stands.

## Installation

1. Put `TowerRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/towerrace` | Joins or leaves the next round, or manages the game | `/towerrace, or /towerrace <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `towerrace.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/TowerRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks to climb
height: 30
# The longest time of a round
seconds: 180
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
