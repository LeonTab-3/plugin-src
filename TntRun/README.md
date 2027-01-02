# TntRun

The floor falls away behind you. The last one on it wins.

**[Download TntRun.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TntRun-v1.0/TntRun.jar)** · Category: Minigames & Events

## How it works

Fly to a free place in the air and use `/tntrun arena`. Three floors appear below each other. Players join with `/tntrun`, and `/tntrun start` begins. Every block falls away after somebody stood on it, so keep running. The last one wins.

## Installation

1. Put `TntRun.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/tntrun` | Joins or leaves the next round, or manages the arena | `/tntrun, /tntrun arena, /tntrun start or /tntrun stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `tntrun.manage` | Set the arena, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/TntRun/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The size of the round floors: blocks from the middle to the edge
radius: 10
# Ticks until a block falls away after somebody stood on it (20 ticks = 1 second)
fall-delay: 8
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
