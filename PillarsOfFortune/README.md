# PillarsOfFortune

Everybody stands on a tall pillar and gets a random item every few seconds.

**[Download PillarsOfFortune.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PillarsOfFortune-v1.0/PillarsOfFortune.jar)** · Category: Minigames & Events

## How it works

Use what luck gives you: build, shoot, push. The last one who has not fallen wins. Everybody joins with /pillars and needs an empty inventory. The team starts the round with /pillars start. Without own places from /pillars addspawn it begins where the starting player stands.

## Installation

1. Put `PillarsOfFortune.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/pillars` | Joins or leaves the next round, or manages the game | `/pillars, or /pillars <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `pillars.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/PillarsOfFortune/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
item-seconds: 5
# The longest time of a round
seconds: 600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
