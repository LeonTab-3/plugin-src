# BlockParty

Run to the right color before the rest of the floor disappears.

**[Download BlockParty.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BlockParty-v1.0/BlockParty.jar)** · Category: Minigames & Events

## How it works

Fly to a free place in the air and use `/blockparty arena` to build the colorful floor. Players join with `/blockparty`, and `/blockparty start` begins. Everybody has to run to the color that is named, and the time gets shorter every round.

## Installation

1. Put `BlockParty.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/blockparty` | Joins or leaves the next round, or manages the arena | `/blockparty, /blockparty arena, /blockparty start or /blockparty stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `blockparty.manage` | Set the arena, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/BlockParty/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The size of the round floor: blocks from the middle to the edge
radius: 12
# Seconds to find the right color. Every round it is half a second less, down to the shortest time.
first-round: 6
shortest-round: 1.5
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
