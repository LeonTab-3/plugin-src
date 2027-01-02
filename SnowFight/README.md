# SnowFight

A snowball fight for the whole server. Every hit is a point.

**[Download SnowFight.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SnowFight-v1.0/SnowFight.jar)** · Category: Minigames & Events

## How it works

`/snowfight start` gives everybody on the server 16 snowballs. Every hit is a point and gives two new snowballs. After three minutes the player with the most points wins. Nobody gets hurt.

## Installation

1. Put `SnowFight.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/snowfight` | Starts or stops a snowball fight | `/snowfight <start\|stop>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `snowfight.manage` | Start and stop a snowball fight | op |

## Configuration

After the first start the settings are in `plugins/SnowFight/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 180
# Everybody gets this many snowballs at the start, and 2 for every hit
snowballs: 16
# How strong a hit pushes. 0 = not at all
push: 0.6
# The winner gets this
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
