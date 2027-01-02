# OreAlert

Tells the staff when somebody finds suspiciously many ores.

**[Download OreAlert.jar](https://github.com/LeonTab-3/plugin-src/releases/download/OreAlert-v1.0/OreAlert.jar)** · Category: Staff & Server

## How it works

When a player finds many diamonds or emeralds within a few minutes, the team gets a message with the place. Nobody is punished, because it can also be luck. Have a look and decide yourself.

## Installation

1. Put `OreAlert.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `orealert.notify` | Get a message when somebody finds suspiciously many ores | op |
| `orealert.ignore` | Never cause a message | false |

## Configuration

After the first start the settings are in `plugins/OreAlert/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The staff gets a message when a player finds this many veins within so many minutes.
# A vein is counted once, no matter how many blocks it has.
minutes: 10
veins:
  DIAMOND_ORE: 6
  DEEPSLATE_DIAMOND_ORE: 6
  EMERALD_ORE: 8
  DEEPSLATE_EMERALD_ORE: 8
  ANCIENT_DEBRIS: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
