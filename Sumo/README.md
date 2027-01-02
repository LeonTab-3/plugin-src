# Sumo

Push the others off a round arena that gets smaller and smaller.

**[Download Sumo.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Sumo-v1.0/Sumo.jar)** · Category: Minigames & Events

## How it works

Fly to a free place in the air and use `/sumo arena` to build the floor. Players join with `/sumo`, and `/sumo start` begins. Hits do not hurt, they only push. Every 20 seconds the floor gets smaller. Who falls is out.

## Installation

1. Put `Sumo.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/sumo` | Joins or leaves the next round, or manages the arena | `/sumo, /sumo arena, /sumo start or /sumo stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `sumo.manage` | Set the arena, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/Sumo/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The size of the round floor: blocks from the middle to the edge
radius: 6
# It loses one block at the edge every few seconds, down to the smallest size
shrink-seconds: 20
smallest-radius: 2
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
