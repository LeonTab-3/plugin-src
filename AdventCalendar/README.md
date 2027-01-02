# AdventCalendar

Open a door every day in December and find a present behind it.

**[Download AdventCalendar.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AdventCalendar-v1.0/AdventCalendar.jar)** · Category: Economy & Rewards

## How it works

Players open `/advent` in December and click the door of the day. Every door opens once, and doors of later days stay closed. Choose the present for each day in the config.yml.

## Installation

1. Put `AdventCalendar.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/advent` | Opens the calendar | `/advent` |

## Configuration

After the first start the settings are in `plugins/AdventCalendar/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The present for each day. Days without a present use the first one.
presents:
  1: "COOKIE 8"
  5: "GOLD_INGOT 6"
  6: "DIAMOND 2"
  10: "GOLDEN_CARROT 16"
  12: "EMERALD 8"
  15: "EXPERIENCE_BOTTLE 16"
  18: "GOLDEN_APPLE 3"
  20: "DIAMOND 4"
  22: "ENDER_PEARL 16"
  23: "NAME_TAG 2"
  24: "NETHERITE_INGOT 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
