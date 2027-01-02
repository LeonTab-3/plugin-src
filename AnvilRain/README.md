# AnvilRain

Anvils fall from the sky. The last player who is not hit wins.

**[Download AnvilRain.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AnvilRain-v1.0/AnvilRain.jar)** · Category: Minigames & Events

## How it works

Fly to a free place high in the air and use `/anvilrain arena` to build the round floor. Players join with `/anvilrain`, and `/anvilrain start` begins. Anvils fall twice a second, and there are more of them the longer it takes.

## Installation

1. Put `AnvilRain.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/anvilrain` | Joins or leaves the next round, or manages the arena | `/anvilrain, /anvilrain arena, /anvilrain start or /anvilrain stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `anvilrain.manage` | Set the arena, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/AnvilRain/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The size of the round floor: blocks from the middle to the edge
radius: 7
# Two times a second anvils fall. After this many seconds it is one more each time.
more-every: 5
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
