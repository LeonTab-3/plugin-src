# Wands

Three magic wands to craft: blink, frost and healing.

**[Download Wands.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Wands-v1.0/Wands.jar)** · Category: Abilities, Gems & Items

## How it works

Each wand is made from two blaze rods with something special above them, `/wands` shows what. Right-click to use one: the first takes you some blocks forward, the second shoots snow that hurts and slows, and the third heals you.

## Installation

1. Put `Wands.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/wands` | Explains the wands and how to craft them | `/wands` |

## Configuration

After the first start the settings are in `plugins/Wands/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds until a wand works again
cooldowns:
  blink: 10
  frost: 3
  healing: 60
# How many blocks the blink wand takes you forward
blink-distance: 8
frost-damage: 4
# In half hearts
healing-amount: 6
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
