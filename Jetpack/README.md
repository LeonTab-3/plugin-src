# Jetpack

A chestplate that lets you fly upwards. It burns coal.

**[Download Jetpack.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Jetpack-v1.0/Jetpack.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from an iron chestplate in the middle, a blaze powder on both sides below it, redstone in the lower middle and iron ingots around. Wear it, hold the sneak key in the air to rise, and keep coal or charcoal in your inventory.

## Installation

1. Put `Jetpack.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/jetpack` | Gives you or another player a jetpack | `/jetpack [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `jetpack.give` | Get a jetpack by command | op |

## Configuration

After the first start the settings are in `plugins/Jetpack/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds of flight for one piece of coal
seconds-per-coal: 8
# Blocks per tick upwards. 0.4 is about as fast as a jump.
power: 0.4
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
