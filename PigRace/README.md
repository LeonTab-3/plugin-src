# PigRace

Ride a pig with a carrot on a stick to the finish line.

**[Download PigRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PigRace-v1.0/PigRace.jar)** · Category: Minigames & Events

## How it works

The track is built in the air and every player has an own lane. Everybody joins with /pigrace and needs an empty inventory. The team starts the round with /pigrace start. Without own places from /pigrace addspawn it begins where the starting player stands.

## Installation

1. Put `PigRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/pigrace` | Joins or leaves the next round, or manages the game | `/pigrace, or /pigrace <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `pigrace.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/PigRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
length: 50
# The longest time of a round
seconds: 240
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
