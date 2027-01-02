# Collections

Collect as much as possible of every item. Every step gives diamonds.

**[Download Collections.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Collections-v1.0/Collections.jar)** · Category: Economy & Rewards

## How it works

Mine, harvest and hunt as usual, and the plugin counts every item. At 50, 250, 1000, 5000 and 20000 pieces you get diamonds. Blocks that players placed do not count. `/collections` shows your numbers.

## Installation

1. Put `Collections.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/collections` | Shows your collections | `/collections` |

## Configuration

After the first start the settings are in `plugins/Collections/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Pieces for every step
steps: [50, 250, 1000, 5000, 20000]
# Diamonds for the steps
rewards: [1, 2, 4, 8, 16]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
