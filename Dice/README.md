# Dice

Roll one or more dice so that everybody near you sees the result.

**[Download Dice.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Dice-v1.0/Dice.jar)** · Category: Chat & Social

## How it works

`/dice` rolls one die, `/dice 3` rolls three and `/dice 2d20` rolls two with 20 sides. Everybody within 50 blocks sees the result.

## Installation

1. Put `Dice.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/dice` | Rolls dice | `/dice, /dice <amount> or /dice <amount>d<sides>, for example /dice 2d20` |

## Configuration

After the first start the settings are in `plugins/Dice/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Who is further away does not see it. 0 = everybody sees it
radius: 50
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
