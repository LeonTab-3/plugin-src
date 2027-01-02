# LaserTag

Shoot others with a laser. Nobody gets hurt, but every hit is a point.

**[Download LaserTag.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LaserTag-v1.0/LaserTag.jar)** · Category: Minigames & Events

## How it works

Players join with `/lasertag`, and `/lasertag start` gives everybody a laser. Right-click to shoot. Who was hit has to wait three seconds. Nobody gets hurt, and the most hits win.

## Installation

1. Put `LaserTag.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lasertag` | Joins or leaves the next round, or manages the game | `/lasertag, /lasertag start or /lasertag stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lasertag.manage` | Start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/LaserTag/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 180
# How many blocks a laser reaches
range: 50
# Seconds between two shots
cooldown: 0.5
# Who was hit cannot shoot or be hit for this many seconds
pause: 3
# The winner gets this
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
