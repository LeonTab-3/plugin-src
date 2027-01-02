# Achievements

Own goals next to the ones of the game, with levels, titles in a menu and diamonds.

**[Download Achievements.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Achievements-v1.0/Achievements.jar)** · Category: Economy & Rewards

## How it works

Every goal counts on its own while you play: mining, building, hunting, eating, fishing, crafting and finding diamonds. Each goal has three levels, and every level pays diamonds. `/achievements` shows how far you are.

## Installation

1. Put `Achievements.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/achievements` | Shows your achievements | `/achievements` |

## Configuration

After the first start the settings are in `plugins/Achievements/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Every goal has three levels. The diamonds are for each of them.
goals:
  mined: [100, 1000, 10000]
  placed: [100, 1000, 10000]
  monsters: [10, 100, 1000]
  eaten: [10, 100, 500]
  fish: [5, 50, 250]
  crafted: [50, 500, 5000]
diamonds: [1, 5, 20]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
