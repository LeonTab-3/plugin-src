# SpeedBuilders

Remember a pattern and build it again as exactly as you can.

**[Download SpeedBuilders.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SpeedBuilders-v1.0/SpeedBuilders.jar)** · Category: Minigames & Events

## How it works

After every round of building the player with the most mistakes is out. The patterns get bigger. Everybody joins with /speedbuilders and needs an empty inventory. The team starts the round with /speedbuilders start. Without own places from /speedbuilders addspawn it begins where the starting player stands.

## Installation

1. Put `SpeedBuilders.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/speedbuilders` | Joins or leaves the next round, or manages the game | `/speedbuilders, or /speedbuilders <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `speedbuilders.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/SpeedBuilders/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds to look and to build
look: 6
build: 25
# The longest time of a round
seconds: 600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
