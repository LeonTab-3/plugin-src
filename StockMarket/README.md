# StockMarket

Buy and sell shares. The prices change all the time.

**[Download StockMarket.jar](https://github.com/LeonTab-3/plugin-src/releases/download/StockMarket-v1.0/StockMarket.jar)** · Category: Economy & Rewards

## How it works

`/stocks` shows four companies and their prices. Buy with `/stocks buy CreeperCorp 5` and sell later for more, or for less. The prices change every ten minutes and come back to their usual height in the long run.

## Installation

1. Put `StockMarket.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/stocks` | Shows the prices, buys or sells shares | `/stocks, /stocks buy <company> <amount> or /stocks sell <company> <amount>` |

## Configuration

After the first start the settings are in `plugins/StockMarket/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes between two changes of the prices
minutes: 10
# The names and the usual price in diamonds
companies:
  CreeperCorp: 10
  PickaxeInc: 25
  RedstoneLabs: 40
  EnderTravel: 80
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
