# StickyBomb

A bomb that sticks to walls and mobs and explodes after three seconds.

**[Download StickyBomb.jar](https://github.com/LeonTab-3/plugin-src/releases/download/StickyBomb-v1.0/StickyBomb.jar)** · Category: Abilities, Gems & Items

## How it works

Craft two from slime balls around TNT. Throw it with a right-click. Blocks stay whole unless you change it in the config.yml.

## Installation

1. Put `StickyBomb.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/stickybomb` | Gives you or another player a sticky bomb | `/stickybomb [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `stickybomb.give` | Get a sticky bomb by command | op |

## Configuration

After the first start the settings are in `plugins/StickyBomb/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
power: 3.0
break-blocks: false
seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
