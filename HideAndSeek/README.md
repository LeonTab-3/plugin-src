# HideAndSeek

Hide before the seeker finds you.

**[Download HideAndSeek.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HideAndSeek-v1.0/HideAndSeek.jar)** · Category: Minigames & Events

## How it works

Players join with `/hideandseek`, and `/hideandseek start` chooses a seeker. The others have 30 seconds to hide. The seeker finds somebody by hitting them. Who is not found after five minutes wins.

## Installation

1. Put `HideAndSeek.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/hideandseek` | Joins or leaves the next round, or starts and stops one | `/hideandseek, /hideandseek start or /hideandseek stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `hideandseek.manage` | Start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/HideAndSeek/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long the seeker has to wait
hide-seconds: 30
# How long the seeker can search
seek-seconds: 300
# What every hider gets who was not found. The seeker gets it for finding everybody.
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
