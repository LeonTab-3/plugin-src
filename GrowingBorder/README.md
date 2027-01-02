# GrowingBorder

The world border grows a little every day, so everybody discovers the world together.

**[Download GrowingBorder.jar](https://github.com/LeonTab-3/plugin-src/releases/download/GrowingBorder-v1.0/GrowingBorder.jar)** · Category: Staff & Server

## How it works

Turn it on with `enabled: true` in the config.yml. The world begins with a width of 1000 blocks and gets 100 blocks wider every day. `/growborder` shows how big it is.

## Installation

1. Put `GrowingBorder.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/growborder` | Shows the size of the world and when it grows | `/growborder` |

## Configuration

After the first start the settings are in `plugins/GrowingBorder/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Nothing happens until this is true
enabled: false
world: world
# Blocks from one side to the other
start-size: 1000
blocks-per-day: 100
max-size: 10000
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
