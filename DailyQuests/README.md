# DailyQuests

Three small quests every day.

**[Download DailyQuests.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DailyQuests-v1.0/DailyQuests.jar)** · Category: Economy & Rewards

## How it works

`/quests` shows three tasks for today, such as killing 20 zombies. Just play, and the reward comes when a task is done. Everybody has the same tasks, and tomorrow there are new ones.

## Installation

1. Put `DailyQuests.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/quests` | Shows your quests for today | `/quests` |

## Configuration

After the first start the settings are in `plugins/DailyQuests/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many quests there are per day. They are the same for all players.
per-day: 3
# Every line is: MINE, KILL or FISH, then what, how many, the reward and its amount.
# For FISH, the second word is ANY or the item that has to be caught.
quests:
  - KILL ZOMBIE 20 DIAMOND 2
  - KILL SKELETON 20 DIAMOND 2
  - KILL CREEPER 8 GOLDEN_APPLE 2
  - KILL ENDERMAN 5 DIAMOND 3
  - MINE COAL_ORE 32 IRON_INGOT 16
  - MINE IRON_ORE 24 GOLD_INGOT 12
  - MINE STONE 256 EXPERIENCE_BOTTLE 16
  - MINE OAK_LOG 64 EMERALD 4
  - MINE DEEPSLATE_DIAMOND_ORE 4 NETHERITE_SCRAP 1
  - FISH ANY 10 EMERALD 6
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
