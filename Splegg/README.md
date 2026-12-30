# Splegg

Shoot eggs at the floor under the others until they fall down.

**[Download Splegg.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Splegg-v1.0/Splegg.jar)** · Category: Minigames & Events

## How it works

The arena is built in the air above the first place and disappears after the round. Everybody joins with /splegg and needs an empty inventory. The team starts the round with /splegg start. Without own places from /splegg addspawn it begins where the starting player stands.

## Installation

1. Put `Splegg.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/splegg` | Joins or leaves the next round, or manages the game | `/splegg, or /splegg <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `splegg.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Splegg/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks from the middle to the edge
radius: 12
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
