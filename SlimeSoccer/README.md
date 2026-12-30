# SlimeSoccer

Two teams, one slime. Kick it into the goal of the others.

**[Download SlimeSoccer.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SlimeSoccer-v1.0/SlimeSoccer.jar)** · Category: Minigames & Events

## How it works

The field is built in the air. The slime is the ball: hit it to kick it away. Red scores in the blue goal and the other way round. Everybody joins with /soccer and needs an empty inventory. The team starts the round with /soccer start. Without own places from /soccer addspawn it begins where the starting player stands.

## Installation

1. Put `SlimeSoccer.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/soccer` | Joins or leaves the next round, or manages the game | `/soccer, or /soccer <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `soccer.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/SlimeSoccer/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
goals-to-win: 3
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
