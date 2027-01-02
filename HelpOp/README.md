# HelpOp

Players can ask the team a question that nobody else sees.

**[Download HelpOp.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HelpOp-v1.0/HelpOp.jar)** · Category: Staff & Server

## How it works

`/helpop <question>` sends a question that only the team sees. They reply with `/answer <player> <text>`. Questions that nobody has answered wait, and the team sees them when it joins.

## Installation

1. Put `HelpOp.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/helpop` | Asks the team, or shows open questions | `/helpop <question> or /helpop` |
| `/answer` | Answers the question of a player | `/answer <player> <text>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `helpop.ask` | Ask the team | true |
| `helpop.answer` | See and answer questions | op |

## Configuration

After the first start the settings are in `plugins/HelpOp/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds before a player can ask again
wait-seconds: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
