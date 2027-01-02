# LoginStreak

The more days in a row you come back, the better the reward.

**[Download LoginStreak.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LoginStreak-v1.0/LoginStreak.jar)** · Category: Economy & Rewards

## How it works

Join every day. On some days of the row you get a reward, and it gets better and better. Whoever misses a day begins again. `/streak` shows your row.

## Installation

1. Put `LoginStreak.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/streak` | Shows how many days in a row you were here | `/streak` |

## Configuration

After the first start the settings are in `plugins/LoginStreak/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The number is the day. After the last one the last reward repeats.
rewards:
  1: "BREAD 5"
  2: "IRON_INGOT 5"
  3: "GOLD_INGOT 5"
  5: "DIAMOND 1"
  7: "DIAMOND 3"
  14: "GOLDEN_APPLE 3"
  30: "NETHERITE_SCRAP 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
