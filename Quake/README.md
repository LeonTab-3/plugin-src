# Quake

Everybody has a railgun that kills with one shot. Who has the most kills?

**[Download Quake.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Quake-v1.0/Quake.jar)** · Category: Minigames & Events

## How it works

Everybody joins with /quake and needs an empty inventory. The team starts the round with /quake start. Without own places from /quake addspawn it begins where the starting player stands.

## Installation

1. Put `Quake.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/quake` | Joins or leaves the next round, or manages the game | `/quake, or /quake <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `quake.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Quake/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
kills-to-win: 15
# Seconds between two shots
reload: 1.2
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
