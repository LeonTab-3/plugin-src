# Spleef

Dig the snow away under the other players.

**[Download Spleef.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Spleef-v1.0/Spleef.jar)** · Category: Minigames & Events

## How it works

Fly to a free place in the air and use `/spleef arena` to build the floor of snow. Players join with `/spleef`, and `/spleef start` begins. Hit the snow under the others to make them fall. The last one wins.

## Installation

1. Put `Spleef.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/spleef` | Joins or leaves the next round, or manages the arena | `/spleef, /spleef arena, /spleef start or /spleef stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `spleef.manage` | Set the arena, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/Spleef/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The size of the round floor: blocks from the middle to the edge
radius: 10
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
