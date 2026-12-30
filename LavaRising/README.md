# LavaRising

The lava rises. Build yourself up, because the last one alive wins.

**[Download LavaRising.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LavaRising-v1.0/LavaRising.jar)** · Category: Minigames & Events

## How it works

The arena is built in the air. Everybody gets blocks and a new stack from time to time. Everybody joins with /lavarising and needs an empty inventory. The team starts the round with /lavarising start. Without own places from /lavarising addspawn it begins where the starting player stands.

## Installation

1. Put `LavaRising.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lavarising` | Joins or leaves the next round, or manages the game | `/lavarising, or /lavarising <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lavarising.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/LavaRising/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
radius: 10
# Seconds until the lava rises by one block
rise: 6
# The longest time of a round
seconds: 600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
