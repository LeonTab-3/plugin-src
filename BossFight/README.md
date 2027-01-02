# BossFight

Spawns a boss that players have to beat together.

**[Download BossFight.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BossFight-v1.0/BossFight.jar)** · Category: World & Survival

## How it works

Stand where the boss should appear and use `/boss spawn`. It calls servants when it has lost a third of its health, and again later. Everybody who helped enough gets a reward, and it leaves after 15 minutes if nobody beats it.

## Installation

1. Put `BossFight.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/boss` | Spawns or removes the boss | `/boss <spawn\|stop>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `bossfight.control` | Spawn and remove the boss | op |

## Configuration

After the first start the settings are in `plugins/BossFight/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
name: "&4&lSkeleton King"
# 20 health are 10 hearts. The server allows 1024 at most.
health: 300
# Damage of one hit, before armor
damage: 9
# Servants that appear when the boss has two thirds and one third of its health left
minions: 4
# The boss leaves after this many minutes
max-minutes: 15
rewards:
  # Everyone who dealt at least this much of the damage, in percent, gets a reward
  min-damage-percent: 5
  everyone:
    - DIAMOND 4
    - EXPERIENCE_BOTTLE 16
  # Extra for the player with the most damage
  best:
    - NETHERITE_INGOT 1
    - ENCHANTED_GOLDEN_APPLE 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
