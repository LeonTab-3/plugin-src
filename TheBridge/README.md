# TheBridge

Two islands, one bridge. Jump into the hole of the others to score.

**[Download TheBridge.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TheBridge-v1.0/TheBridge.jar)** · Category: Minigames & Events

## How it works

Everybody joins with /thebridge and needs an empty inventory. The team starts the round with /thebridge start. Without own places from /thebridge addspawn it begins where the starting player stands.

## Installation

1. Put `TheBridge.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/thebridge` | Joins or leaves the next round, or manages the game | `/thebridge, or /thebridge <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `thebridge.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/TheBridge/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
goals-to-win: 5
# The longest time of a round
seconds: 600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
