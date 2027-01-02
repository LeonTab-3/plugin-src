# Party

Play together in a group with an own chat and without hurting each other.

**[Download Party.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Party-v1.0/Party.jar)** · Category: Chat & Social

## How it works

`/party invite <player>` starts a group, and the others come in with `/party join <player>`. You cannot hurt each other, and `/pc <message>` writes only to your group. `/party` shows who is in it.

## Installation

1. Put `Party.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/party` | Creates a group, invites players, or shows who is in it | `/party, /party invite <player>, /party join <player> or /party leave` |
| `/pc` | Writes to your group | `/pc <message>` |

## Configuration

After the first start the settings are in `plugins/Party/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
max-players: 8
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
