# Infection

One zombie infects all the others.

**[Download Infection.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Infection-v1.0/Infection.jar)** · Category: Minigames & Events

## How it works

Players join with `/infection`, and `/infection start` makes one of them a zombie. Every human whom a zombie hits becomes one too. The humans win if somebody survives five minutes.

## Installation

1. Put `Infection.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/infection` | Joins or leaves the next round, or manages the game | `/infection, /infection start or /infection stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `infection.manage` | Start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/Infection/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The humans win when at least one of them survives this long
round-seconds: 300
# What every winner gets
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
