# CakeRace

Eat your cakes faster than everybody else.

**[Download CakeRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CakeRace-v1.0/CakeRace.jar)** · Category: Minigames & Events

## How it works

Every player gets a table with cakes in the air. Right-click to eat one slice after another. Everybody joins with /cakerace and needs an empty inventory. The team starts the round with /cakerace start. Without own places from /cakerace addspawn it begins where the starting player stands.

## Installation

1. Put `CakeRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/cakerace` | Joins or leaves the next round, or manages the game | `/cakerace, or /cakerace <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `cakerace.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/CakeRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Every cake has seven slices
slices: 21
# The longest time of a round
seconds: 120
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
