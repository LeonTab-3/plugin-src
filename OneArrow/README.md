# OneArrow

Everybody has a bow and one deadly arrow. Every kill gives you a new one.

**[Download OneArrow.jar](https://github.com/LeonTab-3/plugin-src/releases/download/OneArrow-v1.0/OneArrow.jar)** · Category: Minigames & Events

## How it works

Use `/onearrow addspawn` at some places. Players put their items away, join with `/onearrow`, and `/onearrow start` begins. Every arrow kills at once, and you only get a new one for a kill. The first with ten kills wins.

## Installation

1. Put `OneArrow.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/onearrow` | Joins or leaves the next round, or manages the game | `/onearrow, /onearrow start, /onearrow stop or /onearrow addspawn` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `onearrow.manage` | Set the spawns, start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/OneArrow/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Who has this many kills first wins
points-to-win: 10
# The winner gets this
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
