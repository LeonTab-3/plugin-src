# MineRace

Everybody gets the same big cube of stone. Who digs out the most valuable ores?

**[Download MineRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MineRace-v1.0/MineRace.jar)** · Category: Minigames & Events

## How it works

Coal is 1 point, iron 2, gold 3, emerald 5 and diamond 8. The ores are at the same places for everybody. Everybody joins with /minerace and needs an empty inventory. The team starts the round with /minerace start. Without own places from /minerace addspawn it begins where the starting player stands.

## Installation

1. Put `MineRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/minerace` | Joins or leaves the next round, or manages the game | `/minerace, or /minerace <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `minerace.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/MineRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The length of one side
size: 9
# The longest time of a round
seconds: 180
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
