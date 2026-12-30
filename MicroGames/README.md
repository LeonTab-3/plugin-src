# MicroGames

Small tasks, one after another: jump, sneak, look up. Do them quickly.

**[Download MicroGames.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MicroGames-v1.0/MicroGames.jar)** · Category: Minigames & Events

## How it works

"Do nothing" is a task too. Only who does the right thing in time gets the point. Everybody joins with /microgames and needs an empty inventory. The team starts the round with /microgames start. Without own places from /microgames addspawn it begins where the starting player stands.

## Installation

1. Put `MicroGames.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/microgames` | Joins or leaves the next round, or manages the game | `/microgames, or /microgames <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `microgames.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/MicroGames/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds for one task
task-seconds: 5
points-to-win: 10
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
