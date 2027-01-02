# Announcer

Shows your messages in the chat again and again.

**[Download Announcer.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Announcer-v1.0/Announcer.jar)** · Category: Chat & Social

## How it works

Write your messages into the config.yml, and they appear one after the other every ten minutes. `/announce reload` loads changed messages without a restart, and `/announce <message>` shows one at once.

## Installation

1. Put `Announcer.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/announce` | Shows a message to everyone, or loads the config.yml again | `/announce <message> or /announce reload` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `announcer.use` | Send announcements | op |

## Configuration

After the first start the settings are in `plugins/Announcer/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes between two messages
interval-minutes: 10
prefix: "&6[Info] &f"
# Shown one after the other. Colors: &a green, &c red, &e yellow, &6 gold, &f white
messages:
  - "Welcome to the server! Be nice to each other."
  - "&eTip: &fAsk the staff when you need help."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
