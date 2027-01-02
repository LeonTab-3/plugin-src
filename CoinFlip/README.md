# CoinFlip

Bet items against another player. A coin decides who gets everything.

**[Download CoinFlip.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CoinFlip-v1.0/CoinFlip.jar)** · Category: Economy & Rewards

## How it works

`/coinflip <amount>` offers a bet with your diamonds. Another player takes it with `/coinflip accept <player>`, and a coin decides who gets everything. `/coinflip cancel` gives your diamonds back.

## Installation

1. Put `CoinFlip.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/coinflip` | Lists the bets, offers one, takes one or takes your own back | `/coinflip or /coinflip <amount> or /coinflip accept <player> or /coinflip cancel` |

## Configuration

After the first start the settings are in `plugins/CoinFlip/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# What players bet
currency: DIAMOND
# The highest bet
max-bet: 64
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
