# VoteKick

When no team member is there, players can vote to kick somebody who annoys them.

**[Download VoteKick.jar](https://github.com/LeonTab-3/plugin-src/releases/download/VoteKick-v1.0/VoteKick.jar)** · Category: Staff & Server

## How it works

When no team member is online, `/votekick <player> <reason>` starts a vote. Everybody answers with `/votekick yes` or `/votekick no`. With 70 percent yes the player is kicked. It needs at least four players.

## Installation

1. Put `VoteKick.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/votekick` | Begins a vote or votes | `/votekick <player> <reason> \| /votekick yes \| /votekick no` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `votekick.exempt` | Cannot be kicked by a vote, and stops votes while online | op |

## Configuration

After the first start the settings are in `plugins/VoteKick/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 45
# Percent of all votes that have to be yes
percent: 70
# With fewer players there is no vote
min-players: 4
# Minutes until the same player can begin another vote
pause-minutes: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
