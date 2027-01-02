# Mines

Mines that fill themselves with new ore again and again.

**[Download Mines.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Mines-v1.0/Mines.jar)** · Category: World & Survival

## How it works

Stand in the middle and use `/mine create <name> <radius> <depth>`. The hole below you fills with stone and ore, and it fills again every 15 minutes or when it is nearly empty. Nobody gets stuck inside. `/mine list` shows all mines.

## Installation

1. Put `Mines.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mine` | Creates, fills and deletes mines | `/mine create <name> <radius> <depth>, /mine reset <name>, /mine delete <name> or /mine list` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `mines.manage` | Create, fill and delete mines | op |

## Configuration

After the first start the settings are in `plugins/Mines/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Every mine is filled again after this many minutes. 0 = only when it is nearly empty
reset-minutes: 15
# And when less than this many percent of its blocks are left. 0 = only after the time
reset-percent: 30
# What the mines are made of. Twice the number = twice as often
blocks:
  STONE: 70
  COAL_ORE: 12
  IRON_ORE: 9
  GOLD_ORE: 4
  LAPIS_ORE: 3
  DIAMOND_ORE: 2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
