# SkyWars

Everybody begins on an own island in the sky. Loot the chests and be the last one.

**[Download SkyWars.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SkyWars-v1.0/SkyWars.jar)** · Category: Minigames & Events

## How it works

The islands are built in the air and disappear after the round. In the middle there is a bigger island with better things. Everybody joins with /skywars and needs an empty inventory. The team starts the round with /skywars start. Without own places from /skywars addspawn it begins where the starting player stands.

## Installation

1. Put `SkyWars.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/skywars` | Joins or leaves the next round, or manages the game | `/skywars, or /skywars <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `skywars.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/SkyWars/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The longest time of a round
seconds: 900
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
