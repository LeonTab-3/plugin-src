# Zipline

Ropes between two fences that players slide down.

**[Download Zipline.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Zipline-v1.0/Zipline.jar)** · Category: Teleport & Travel

## How it works

`/zipline` shows how to craft the rope. Right-click two fences with it to connect them, and right-click the rope or the fence to slide down. One end has to be higher than the other.

## Installation

1. Put `Zipline.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/zipline` | Shows how to build a zipline | `/zipline` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `zipline.use` | Lets the player ride ziplines | true |

## Configuration

After the first start the settings are in `plugins/Zipline/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The longest zipline in blocks (up to 200)
max-length: 80

# How many blocks a player slides in a second (2 to 30)
speed: 14
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
