# Mailbox

Send letters and items to players, even when they are offline.

**[Download Mailbox.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Mailbox-v1.0/Mailbox.jar)** · Category: Chat & Social

## How it works

`/mail send <player> <text>` writes a letter, and `/mail item <player>` sends the item in your hand. `/mail` opens your own mail. It also works when the other player is offline.

## Installation

1. Put `Mailbox.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mail` | Opens your mail, or sends a letter or the item in your hand | `/mail, /mail send <player> <text> or /mail item <player>` |

## Configuration

After the first start the settings are in `plugins/Mailbox/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many letters and items fit into the mailbox of a player
max-mails: 20
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
