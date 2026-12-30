# Shapes

Builds circles, balls, domes, pyramids and walls out of the block in your hand.

**[Download Shapes.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Shapes-v1.0/Shapes.jar)** · Category: World & Survival

## How it works

You stand in the middle. All shapes but the disc are hollow, and only air is filled, so nothing gets lost. "undo" takes the last shape away.

## Installation

1. Put `Shapes.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/shape` | Builds a shape around you | `/shape <circle\|disc\|ball\|dome\|pyramid\|cylinder> <radius> [height] \| /shape undo` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `shapes.use` | Build shapes | op |

## Configuration

After the first start the settings are in `plugins/Shapes/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
max-radius: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
