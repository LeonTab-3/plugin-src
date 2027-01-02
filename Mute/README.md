# Mute

Silences single players for some time, or the whole chat.

**[Download Mute.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Mute-v1.0/Mute.jar)** · Category: Staff & Server

## How it works

`/mute <player> 10m` takes the chat away from a player for ten minutes, also the private messages. `/unmute` ends it early. `/mutechat` closes the chat for everybody but the team until you use it again.

## Installation

1. Put `Mute.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mute` | A player cannot write for some time | `/mute <player> <time, for example 10m>` |
| `/unmute` | A player can write again | `/unmute <player>` |
| `/mutechat` | Only the team can write, until you use it again | `/mutechat` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `mute.use` | Silence players and the chat | op |
| `mute.exempt` | Can always write | op |

## Configuration

After the first start the settings are in `plugins/Mute/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Muted players cannot use these commands either
blocked-commands:
  - msg
  - tell
  - w
  - r
  - me
  - say
  - mail
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
