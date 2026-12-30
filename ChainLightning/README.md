# ChainLightning

A sword whose hits jump over to more enemies nearby, weaker every time.

**[Download ChainLightning.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ChainLightning-v1.0/ChainLightning.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from two lightning rods above a stick with a prismarine crystal. The lightning only jumps to monsters, never to players or animals.

## Installation

1. Put `ChainLightning.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/chainlightning` | Gives you or another player a lightning sword | `/chainlightning [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `chainlightning.give` | Get a lightning sword by command | op |

## Configuration

After the first start the settings are in `plugins/ChainLightning/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Percent of all hits
chance: 40
jumps: 3
range: 5.0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
