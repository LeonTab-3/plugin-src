# HomingArrows

A bow whose arrows turn towards the closest monster while they fly.

**[Download HomingArrows.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HomingArrows-v1.0/HomingArrows.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from a bow, an ender eye and a compass. The arrows only follow monsters in front of them, never players or animals.

## Installation

1. Put `HomingArrows.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/homingbow` | Gives you or another player a homing bow | `/homingbow [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `homingarrows.give` | Get a homing bow by command | op |

## Configuration

After the first start the settings are in `plugins/HomingArrows/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
range: 10.0
# How sharp the arrows turn, from 0 to 1
turn: 0.3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
