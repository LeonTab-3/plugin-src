# Clans

Players found clans with their own chat and no friendly fire.

**[Download Clans.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Clans-v1.0/Clans.jar)** · Category: Chat & Social

## How it works

Found a clan with `/clan create <name>` and invite players with `/clan invite <player>`. They join with `/clan join <name>`. Members cannot hurt each other, and `/clanchat` writes only to them. The name of the clan stands in front of chat messages.

## Installation

1. Put `Clans.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/clan` | Everything about clans | `/clan create <name> - found a clan /clan invite <player> - invite somebody (leader) /clan join <name> - accept an invitation /clan kick <player> - remove a member (leader) /clan leave - leave your clan /clan disband - delete your clan (leader) /clan info [name] - show the members` |
| `/clanchat` | Writes a message that only your clan can see | `/clanchat <message>` |

## Configuration

After the first start the settings are in `plugins/Clans/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
max-members: 10
# Can members of a clan hurt each other?
friendly-fire: false
# Shows the name of the clan in front of chat messages
show-in-chat: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
