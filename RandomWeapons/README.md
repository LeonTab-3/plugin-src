# RandomWeapons

A free fight in which everybody gets a new random weapon every few seconds.

**[Download RandomWeapons.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RandomWeapons-v1.0/RandomWeapons.jar)** · Category: Minigames & Events

## How it works

Everybody joins with /randomweapons and needs an empty inventory. The team starts the round with /randomweapons start. Without own places from /randomweapons addspawn it begins where the starting player stands.

## Installation

1. Put `RandomWeapons.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/randomweapons` | Joins or leaves the next round, or manages the game | `/randomweapons, or /randomweapons <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `randomweapons.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/RandomWeapons/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
change-seconds: 20
kills-to-win: 10
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
