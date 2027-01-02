# Bingo

Everyone looks for the same items. Three in a row wins.

**[Download Bingo.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Bingo-v1.0/Bingo.jar)** · Category: Minigames & Events

## How it works

`/bingo start` picks nine items, and `/bingo` shows them on a card. Whoever first has three in a row, a column or a diagonal in the inventory wins. Nobody has to give the items away.

## Installation

1. Put `Bingo.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bingo` | Shows the bingo card, or starts and stops a round | `/bingo, /bingo start or /bingo stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `bingo.manage` | Start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/Bingo/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# What the winner gets
reward: "DIAMOND 5"
# Nine of these items are picked for every round
items:
  - BREAD
  - BUCKET
  - COMPASS
  - CLOCK
  - BOOKSHELF
  - GOLDEN_CARROT
  - COOKED_SALMON
  - LANTERN
  - LEVER
  - PAINTING
  - PUMPKIN_PIE
  - SHEARS
  - SHIELD
  - TNT
  - BOW
  - CAKE
  - GLASS_PANE
  - FLOWER_POT
  - REPEATER
  - SMOKER
  - MINECART
  - LADDER
  - CAMPFIRE
  - BOOK
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
