# BuyOrders

Tell everybody what you need and pay for it. Others deliver when they have time.

**[Download BuyOrders.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BuyOrders-v1.0/BuyOrders.jar)** · Category: Economy & Rewards

## How it works

`/order create <item> <amount> <diamonds>` tells everybody what you need. Your diamonds are kept until somebody delivers it with `/order deliver <number>`. Get your things with `/order collect`, or cancel the order to get the diamonds back.

## Installation

1. Put `BuyOrders.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/order` | Shows all orders, creates one, delivers or gets your things | `/order, /order create <item> <amount> <diamonds>, /order deliver <number>, /order cancel <number> or /order collect` |

## Configuration

After the first start the settings are in `plugins/BuyOrders/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Open orders for every player
max-orders: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
