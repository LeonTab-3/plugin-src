# DailyDeals

A small shop with new offers every day.

**[Download DailyDeals.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DailyDeals-v1.0/DailyDeals.jar)** · Category: Economy & Rewards

## How it works

`/deals` shows five offers that change every day and are the same for everybody. Click one to pay with diamonds. Every offer can only be bought a few times a day.

## Installation

1. Put `DailyDeals.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/deals` | Opens the shop of the day | `/deals` |

## Configuration

After the first start the settings are in `plugins/DailyDeals/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# "item amount = diamonds". Five of them are chosen every day.
offers:
  - "OAK_LOG 64 = 2"
  - "COOKED_BEEF 32 = 2"
  - "GOLDEN_CARROT 32 = 5"
  - "EXPERIENCE_BOTTLE 32 = 6"
  - "ENDER_PEARL 16 = 6"
  - "SLIME_BALL 32 = 5"
  - "GLOWSTONE 32 = 3"
  - "QUARTZ_BLOCK 32 = 5"
  - "SHULKER_SHELL 2 = 18"
  - "NAME_TAG 1 = 4"
  - "SADDLE 1 = 5"
  - "ELYTRA 1 = 60"
  - "TOTEM_OF_UNDYING 1 = 25"
  - "GOLDEN_APPLE 5 = 12"
# How often every player can buy one offer a day
uses: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
