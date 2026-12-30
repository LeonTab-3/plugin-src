# SheepWars

Shoot flying sheep at the island of the others until they have no ground left.

**[Download SheepWars.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SheepWars-v1.0/SheepWars.jar)** · Category: Minigames & Events

## How it works

Right-click with the sheep in your hand to shoot it where you look. It explodes when it lands. Who falls down is out. Everybody joins with /sheepwars and needs an empty inventory. The team starts the round with /sheepwars start. Without own places from /sheepwars addspawn it begins where the starting player stands.

## Installation

1. Put `SheepWars.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/sheepwars` | Joins or leaves the next round, or manages the game | `/sheepwars, or /sheepwars <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `sheepwars.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/SheepWars/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks around the sheep that disappear
radius: 2.5
# Seconds until everybody gets the next sheep
seconds-per-sheep: 4
# The longest time of a round
seconds: 420
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
