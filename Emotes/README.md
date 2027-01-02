# Emotes

Hug, wave, dance and more.

**[Download Emotes.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Emotes-v1.0/Emotes.jar)** · Category: Chat & Social

## How it works

`/emote` shows all emotes. Use `/emote wave`, or `/emote hug <player>` for somebody close to you. Players within 50 blocks can read it. You can write your own emotes in the config.yml.

## Installation

1. Put `Emotes.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/emote` | Shows an emote to the players around you | `/emote <name> [player]. Without a name you see all of them.` |

## Configuration

After the first start the settings are in `plugins/Emotes/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Only players this close see it, in blocks
radius: 50
# Every emote can have a text for one player and a text with another player.
# Colors work with &
emotes:
  wave:
    alone: "&e%player% waves."
    together: "&e%player% waves at %target%."
  hug:
    together: "&d%player% hugs %target%."
  dance:
    alone: "&b%player% dances."
    together: "&b%player% dances with %target%."
  highfive:
    together: "&a%player% gives %target% a high five!"
  laugh:
    alone: "&e%player% laughs."
    together: "&e%player% laughs with %target%."
  cry:
    alone: "&9%player% cries."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
