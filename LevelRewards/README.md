# LevelRewards

Reaching a new experience level for the first time gives a reward.

**[Download LevelRewards.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LevelRewards-v1.0/LevelRewards.jar)** · Category: Economy & Rewards

## How it works

Collect experience. When you reach level 5, 10, 20 and some more for the first time, you get an item. Every level counts only once for every player.

## Installation

1. Put `LevelRewards.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/LevelRewards/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Every time only for the first time a player reaches the level
rewards:
  5: "IRON_INGOT 5"
  10: "GOLD_INGOT 5"
  20: "DIAMOND 2"
  30: "DIAMOND 5"
  50: "NETHERITE_SCRAP 2"
  100: "NETHERITE_INGOT 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
