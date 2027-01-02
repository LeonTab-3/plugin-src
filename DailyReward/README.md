# DailyReward

A reward for every day a player comes back.

**[Download DailyReward.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DailyReward-v1.0/DailyReward.jar)** · Category: Economy & Rewards

## How it works

Open `/daily` once a day and click your reward. They get better for seven days in a row and then begin again. Whoever misses a day starts at day 1.

## Installation

1. Put `DailyReward.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/daily` | Opens the daily rewards | `/daily` |

## Configuration

After the first start the settings are in `plugins/DailyReward/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# One line per day, seven lines in total. After day 7 it starts again at day 1.
# Missing a day also starts again at day 1. A new day begins at midnight, server time.
rewards:
  - IRON_INGOT 8
  - GOLD_INGOT 8
  - EXPERIENCE_BOTTLE 16
  - ENDER_PEARL 4
  - GOLDEN_APPLE 2
  - DIAMOND 4
  - NETHERITE_INGOT 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
