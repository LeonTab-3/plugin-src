# DeathSwap

Players swap places again and again. Set traps and survive.

**[Download DeathSwap.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DeathSwap-v1.0/DeathSwap.jar)** · Category: Minigames & Events

## How it works

Players join with `/deathswap`, and `/deathswap start` begins. Every five minutes the players change places. Build a trap where you stand, and get away before the next swap. The last one alive wins.

## Installation

1. Put `DeathSwap.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/deathswap` | Joins or leaves the next game, or starts and stops one | `/deathswap, /deathswap start or /deathswap stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `deathswap.manage` | Start and stop a game | op |

## Configuration

After the first start the settings are in `plugins/DeathSwap/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds between two swaps
swap-seconds: 300
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
