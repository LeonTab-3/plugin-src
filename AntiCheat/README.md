# AntiCheat

Notices flying, speeding, too long arms and auto clickers, and tells the team.

**[Download AntiCheat.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AntiCheat-v1.0/AntiCheat.jar)** · Category: Staff & Server

## How it works

The team gets a message in the chat when a player flies, runs too fast, hits from too far away or clicks too often. `/anticheat <player>` shows everything from the last five minutes. Nobody is banned automatically, because lag can look like cheating.

## Installation

1. Put `AntiCheat.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/anticheat` | Shows what a player was noticed for | `/anticheat <player>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `anticheat.alerts` | See alerts and use /anticheat | op |
| `anticheat.bypass` | Is never checked | op |

## Configuration

After the first start the settings are in `plugins/AntiCheat/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# A check that is false is turned off
checks:
  fly: true
  speed: true
  reach: true
  clicks: true
# Blocks per second. Normal players reach about 7 while they sprint and jump.
max-speed: 10.0
# Blocks between the eyes and the enemy. The game allows 3, but lag makes it look like more.
max-reach: 3.7
# Clicks per second
max-clicks: 18
# Players are kicked after this many alerts within five minutes. 0 = never
kick-at: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
