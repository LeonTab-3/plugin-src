# RedLight

Run on green, stand still on red. Who moves goes back to the start.

**[Download RedLight.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RedLight-v1.0/RedLight.jar)** · Category: Minigames & Events

## How it works

Stand at the start and use `/redlight setstart`, then at the end `/redlight setfinish`. Players join with `/redlight`, and `/redlight start` begins. Run while it is green and stand still when it is red, or you go back to the start. The first at the finish wins.

## Installation

1. Put `RedLight.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/redlight` | Joins or leaves the next round, or manages the game | `/redlight, /redlight start, /redlight stop, /redlight setstart or /redlight setfinish` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `redlight.manage` | Set the places, start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/RedLight/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long the lights last, in seconds
green-min: 2
green-max: 6
red: 3
# The round ends after this time, also when nobody reached the finish
max-seconds: 300
# The winner gets this
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
