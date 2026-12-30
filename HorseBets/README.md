# HorseBets

Five horses, one race. Bet your diamonds on the horse that you like most.

**[Download HorseBets.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HorseBets-v1.0/HorseBets.jar)** · Category: Economy & Rewards

## How it works

The first bet starts the clock. All horses are equally fast on average, and a right bet pays back four times as much. If the server stops during a race, everybody gets the bet back.

## Installation

1. Put `HorseBets.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/horsebet` | Bets on a horse with "/horsebet <1-5> <diamonds>" | `/horsebet <player> or /horsebet accept` |

## Configuration

After the first start the settings are in `plugins/HorseBets/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds between the first bet and the start
wait-seconds: 30
max-bet: 32
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
