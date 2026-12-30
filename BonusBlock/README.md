# BonusBlock

Every hour another block is worth a bonus. Dig it and find diamonds.

**[Download BonusBlock.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BonusBlock-v1.0/BonusBlock.jar)** · Category: Economy & Rewards

## How it works

Blocks that players have placed on the same day do not count.

## Installation

1. Put `BonusBlock.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bonusblock` | Shows which block gives a bonus now | `/bonusblock` |

## Configuration

After the first start the settings are in `plugins/BonusBlock/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
minutes: 60
# Percent of all bonus blocks with a diamond
chance: 5
blocks: [STONE, DEEPSLATE, NETHERRACK, SAND, GRAVEL, CLAY, OAK_LOG, SPRUCE_LOG, BIRCH_LOG, GRANITE, DIORITE, ANDESITE, TUFF, DRIPSTONE_BLOCK, SOUL_SAND, BASALT, BLACKSTONE, END_STONE]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
