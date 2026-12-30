# SellHand

Sell your loot to the server for diamonds. The team sets all prices.

**[Download SellHand.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SellHand-v1.0/SellHand.jar)** · Category: Economy & Rewards

## How it works

The prices say how many items make one diamond. What is left over stays in your inventory. Items with a name, enchantments or damage are never sold.

## Installation

1. Put `SellHand.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/sell` | Sells what you hold or everything | `/sell <hand\|all>` |
| `/worth` | Shows what you get for the item in your hand | `/worth` |

## Configuration

After the first start the settings are in `plugins/SellHand/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many pieces you need for one diamond
prices:
  COBBLESTONE: 512
  WHEAT: 128
  CARROT: 160
  POTATO: 160
  PUMPKIN: 64
  MELON_SLICE: 256
  SUGAR_CANE: 192
  OAK_LOG: 128
  COAL: 64
  RAW_IRON: 32
  RAW_GOLD: 16
  REDSTONE: 96
  LAPIS_LAZULI: 48
  EMERALD: 2
  ROTTEN_FLESH: 128
  BONE: 96
  STRING: 96
  GUNPOWDER: 48
  ENDER_PEARL: 8
  BLAZE_ROD: 8
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
