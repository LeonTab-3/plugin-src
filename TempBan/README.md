# TempBan

Bans players for some hours or days.

**[Download TempBan.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TempBan-v1.0/TempBan.jar)** · Category: Staff & Server

## How it works

`/tempban <player> 2d Cheating` keeps somebody away for two days. It also works when the player is offline. The server's own commands `/pardon` and `/banlist` know these bans too.

## Installation

1. Put `TempBan.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/tempban` | Bans a player for some time | `/tempban <player> <time, for example 2d> [reason]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `tempban.use` | Ban players for some time | op |
| `tempban.exempt` | Cannot be banned with /tempban while online | op |

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
