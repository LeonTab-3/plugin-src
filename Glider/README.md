# Glider

A craftable glider that carries falling players through the air.

**[Download Glider.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Glider-v1.0/Glider.jar)** · Category: Teleport & Travel

## How it works

Craft it from three leather above a stick, a feather and another stick. Jump from somewhere high with the glider in your hand, and you fly forward and sink slowly. `/glider` shows the recipe.

## Installation

1. Put `Glider.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/glider` | Shows how to craft and use a glider | `/glider` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `glider.use` | Lets the player glide | true |

## Configuration

After the first start the settings are in `plugins/Glider/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How fast the glider flies forward, in blocks per tick (at most 2)
speed: 0.6

# How fast it sinks, in blocks per tick (at least 0.05)
sink: 0.2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
