# SoundBoard

A menu full of funny sounds that everybody around you can hear.

**[Download SoundBoard.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SoundBoard-v1.0/SoundBoard.jar)** · Category: Chat & Social

## How it works

Open the menu with /soundboard and click a sound. At first only operators can use it. Give soundboard.use to other players if you want.

## Installation

1. Put `SoundBoard.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/soundboard` | Opens the sounds | `/soundboard` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `soundboard.use` | Play sounds for others | op |

## Configuration

After the first start the settings are in `plugins/SoundBoard/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many blocks away the sounds can be heard
radius: 32
# The time between two sounds in seconds
cooldown: 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
