# ColorWar

Two teams paint the floor by walking over it. Who has more of it at the end wins.

**[Download ColorWar.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ColorWar-v1.0/ColorWar.jar)** · Category: Minigames & Events

## How it works

Fly to a free place in the air and use `/colorwar arena` to build the floor. Players join with `/colorwar`, and `/colorwar start` splits them into two teams. Everybody paints the blocks they walk over, also those of the other team. After 90 seconds the team with more blocks wins.

## Installation

1. Put `ColorWar.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/colorwar` | Joins or leaves the next round, or manages the arena | `/colorwar, /colorwar arena, /colorwar start or /colorwar stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `colorwar.manage` | Set the arena, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/ColorWar/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The size of the square floor: blocks from the middle to the edge
radius: 12
# How long a round takes
seconds: 90
# What every player of the winning team gets
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
