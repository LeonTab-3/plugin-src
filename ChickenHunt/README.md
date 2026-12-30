# ChickenHunt

Shoot the chickens that fly over the field. Golden ones count five times.

**[Download ChickenHunt.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ChickenHunt-v1.0/ChickenHunt.jar)** · Category: Minigames & Events

## How it works

Everybody joins with /chickenhunt and needs an empty inventory. The team starts the round with /chickenhunt start. Without own places from /chickenhunt addspawn it begins where the starting player stands.

## Installation

1. Put `ChickenHunt.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/chickenhunt` | Joins or leaves the next round, or manages the game | `/chickenhunt, or /chickenhunt <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `chickenhunt.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/ChickenHunt/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
radius: 12
# The longest time of a round
seconds: 120
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
