# PlaytimeRewards

The longer you play on a day, the better the presents get.

**[Download PlaytimeRewards.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PlaytimeRewards-v1.0/PlaytimeRewards.jar)** · Category: Economy & Rewards

## How it works

After 15 minutes on a day you get the first present, and better ones follow after 30, 60, 120 and 240 minutes. Tomorrow it begins again. `/rewards` shows what you already have.

## Installation

1. Put `PlaytimeRewards.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/rewards` | Shows which presents you already have today | `/rewards` |

## Configuration

After the first start the settings are in `plugins/PlaytimeRewards/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes of a day and the present
rewards:
  15: "BREAD 8"
  30: "IRON_INGOT 4"
  60: "GOLD_INGOT 4"
  120: "DIAMOND 2"
  240: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
