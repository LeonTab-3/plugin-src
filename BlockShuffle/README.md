# BlockShuffle

Everyone has to find and stand on a certain block in time.

**[Download BlockShuffle.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BlockShuffle-v1.0/BlockShuffle.jar)** · Category: Minigames & Events

## How it works

Players join with `/blockshuffle`, and `/blockshuffle start` begins. Everybody gets another block and has five minutes to stand on one. Who is too slow is out. If nobody makes it, all of them stay in the game.

## Installation

1. Put `BlockShuffle.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/blockshuffle` | Joins or leaves the next game, or starts and stops one | `/blockshuffle, /blockshuffle start or /blockshuffle stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `blockshuffle.manage` | Start and stop a game | op |

## Configuration

After the first start the settings are in `plugins/BlockShuffle/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long the players have to find their block
round-seconds: 300
# What the winner gets
reward: "DIAMOND 5"
blocks:
  - GRASS_BLOCK
  - SAND
  - GRAVEL
  - COBBLESTONE
  - OAK_LOG
  - OAK_PLANKS
  - BIRCH_LOG
  - SPRUCE_LOG
  - CRAFTING_TABLE
  - FURNACE
  - CHEST
  - COAL_ORE
  - IRON_ORE
  - COPPER_ORE
  - GLASS
  - STONE
  - DEEPSLATE
  - TUFF
  - CLAY
  - WHITE_WOOL
  - HAY_BLOCK
  - BOOKSHELF
  - PUMPKIN
  - OBSIDIAN
  - IRON_BLOCK
  - BRICKS
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
