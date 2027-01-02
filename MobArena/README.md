# MobArena

Fight together against waves of monsters.

**[Download MobArena.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MobArena-v1.0/MobArena.jar)** · Category: Minigames & Events

## How it works

Stand on free, flat ground and use `/mobarena set`. Players join with `/mobarena`, and `/mobarena start` begins. Ten waves of monsters come, each bigger than the last. There is a small reward for every wave and a big one for the last.

## Installation

1. Put `MobArena.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mobarena` | Joins or leaves the next fight, or manages the arena | `/mobarena, /mobarena set, /mobarena start or /mobarena stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `mobarena.manage` | Set the arena, start and stop a fight | op |

## Configuration

After the first start the settings are in `plugins/MobArena/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Whoever goes further away from the middle is out
radius: 25
waves: 10
monsters:
  - ZOMBIE
  - SKELETON
  - SPIDER
# For everybody who survives a wave, and for surviving the last one
wave-reward: "EMERALD 1"
final-reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
