# DropParty

It rains items for everybody.

**[Download DropParty.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DropParty-v1.0/DropParty.jar)** · Category: Minigames & Events

## How it works

Stand in the middle and use `/dropparty start`. Everybody reads where it is, and for 30 seconds items fall from above. What falls and how much is in the config.yml.

## Installation

1. Put `DropParty.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/dropparty` | Starts a drop party at your place, or stops it | `/dropparty start or /dropparty stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `dropparty.manage` | Start and stop a drop party | op |

## Configuration

After the first start the settings are in `plugins/DropParty/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 30
# How many items fall every second
items-per-second: 3
# How far from the middle they fall, in blocks
radius: 6
items:
  - "DIAMOND 1"
  - "EMERALD 1"
  - "GOLD_INGOT 3"
  - "IRON_INGOT 4"
  - "EXPERIENCE_BOTTLE 3"
  - "GOLDEN_APPLE 1"
  - "COOKED_BEEF 8"
  - "ENDER_PEARL 2"
  - "FIREWORK_ROCKET 5"
  - "CAKE 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
