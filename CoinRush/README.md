# CoinRush

Coins appear everywhere. Who collects the most before the time is over?

**[Download CoinRush.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CoinRush-v1.0/CoinRush.jar)** · Category: Minigames & Events

## How it works

Gold nuggets give one point, gold ingots three and diamonds ten. Everybody joins with /coinrush and needs an empty inventory. The team starts the round with /coinrush start. Without own places from /coinrush addspawn it begins where the starting player stands.

## Installation

1. Put `CoinRush.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/coinrush` | Joins or leaves the next round, or manages the game | `/coinrush, or /coinrush <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `coinrush.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/CoinRush/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks around the first place
radius: 16
coins-per-second: 2
# The longest time of a round
seconds: 90
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
