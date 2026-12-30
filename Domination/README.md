# Domination

Two teams fight for three places. Every place that you hold gives points.

**[Download Domination.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Domination-v1.0/Domination.jar)** · Category: Minigames & Events

## How it works

Stand on a place without an enemy to take it. The block in the middle shows who holds it. Everybody joins with /domination and needs an empty inventory. The team starts the round with /domination start. Without own places from /domination addspawn it begins where the starting player stands.

## Installation

1. Put `Domination.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/domination` | Joins or leaves the next round, or manages the game | `/domination, or /domination <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `domination.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Domination/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
points-to-win: 200
# The longest time of a round
seconds: 480
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
