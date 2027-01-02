# Thirst

Players get thirsty and have to drink.

**[Download Thirst.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Thirst-v1.0/Thirst.jar)** · Category: World & Survival

## How it works

You have 20 drops of water and lose one every minute, twice as fast in deserts and in the Nether. Water, milk and soup fill them up. `/thirst` shows how many are left. When all are gone, it hurts.

## Installation

1. Put `Thirst.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/thirst` | Shows how thirsty you are | `/thirst` |

## Configuration

After the first start the settings are in `plugins/Thirst/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds until a player loses one of 20 drops. In deserts and in the Nether it only takes half as long.
seconds-per-drop: 60
# How many drops a drink gives
water: 8
milk: 6
soup: 4
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
