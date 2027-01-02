# Lottery

Buy tickets with diamonds and win the whole pot.

**[Download Lottery.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Lottery-v1.0/Lottery.jar)** · Category: Economy & Rewards

## How it works

`/lottery buy 3` buys three tickets for a diamond each. Every hour one ticket is drawn, and its owner gets everything in the pot, also when they are offline. `/lottery` shows how much that is.

## Installation

1. Put `Lottery.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lottery` | Shows the pot or buys tickets | `/lottery or /lottery buy [amount]` |
| `/lotterydraw` | Draws the winner right now | `/lotterydraw` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lottery.draw` | Draw the winner by command | op |

## Configuration

After the first start the settings are in `plugins/Lottery/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The item that tickets are paid with. One ticket costs one of it.
currency: DIAMOND
# The most tickets a player can have in one round
max-tickets: 32
# Minutes between two draws
interval-minutes: 60
# With fewer different players the round goes on
min-participants: 2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
