# Warns

Warnings for players. Too many of them lead to a kick or a ban for some time.

**[Download Warns.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Warns-v1.0/Warns.jar)** · Category: Staff & Server

## How it works

`/warn <player> <reason>` gives a warning, also to players who are offline. With three of them the player is kicked, and with five the player is banned for a day. `/unwarn` takes the last one back. Everybody can see their own with `/warns`.

## Installation

1. Put `Warns.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/warn` | Warns a player | `/warn <player> <reason>` |
| `/unwarn` | Takes the last warning of a player back | `/unwarn <player>` |
| `/warns` | Shows your warnings, or those of somebody else | `/warns or /warns <player>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `warns.manage` | Warn players and see their warnings | op |

## Configuration

After the first start the settings are in `plugins/Warns/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# With this many warnings a player is kicked
kick-at: 3
# With this many warnings, and for every further one, a player is banned for some time
ban-at: 5
ban-hours: 24
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
