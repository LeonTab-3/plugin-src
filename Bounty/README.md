# Bounty

Put a price in diamonds on another player's head.

**[Download Bounty.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Bounty-v1.0/Bounty.jar)** · Category: PvP & Combat

## How it works

`/bounty <player> <amount>` puts diamonds from your inventory on the head of a player. Whoever kills that player gets all of them. `/bounty list` shows the highest ones.

## Installation

1. Put `Bounty.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bounty` | Put a bounty on a player or list all bounties | `/bounty <player> <amount> or /bounty list` |

## Configuration

After the first start the settings are in `plugins/Bounty/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The item that bounties are paid with
currency: DIAMOND
# The smallest bounty a player can set
minimum: 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
