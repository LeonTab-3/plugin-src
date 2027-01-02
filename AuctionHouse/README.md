# AuctionHouse

Sell items to all players in one big menu.

**[Download AuctionHouse.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AuctionHouse-v1.0/AuctionHouse.jar)** · Category: Economy & Rewards

## How it works

Hold an item and use `/ah sell <price>` to offer it. Everybody sees the offers in `/ah` and buys with one click. You get the diamonds even if you were offline when somebody bought it, and a click on your own offer takes it back.

## Installation

1. Put `AuctionHouse.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/ah` | Opens the auction house or sells the item in your hand | `/ah or /ah sell <price>` |

## Configuration

After the first start the settings are in `plugins/AuctionHouse/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The item that everything is paid with
currency: DIAMOND
# How many offers a player can have at the same time
max-offers: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
