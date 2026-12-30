# MurderMystery

One player is the murderer, one has a bow, and all others have to survive.

**[Download MurderMystery.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MurderMystery-v1.0/MurderMystery.jar)** · Category: Minigames & Events

## How it works

Three players are needed. The murderer kills with one hit. The detective wins for all with an arrow into the right player. Whoever shoots an innocent player dies too. Everybody joins with /murder and needs an empty inventory. The team starts the round with /murder start. Without own places from /murder addspawn it begins where the starting player stands.

## Installation

1. Put `MurderMystery.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/murder` | Joins or leaves the next round, or manages the game | `/murder, or /murder <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `murder.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/MurderMystery/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Gold ingots appear, and ten of them give a bow with one arrow
gold-seconds: 4
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
