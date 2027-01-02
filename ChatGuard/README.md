# ChatGuard

Stops shouting, repeated messages and advertising in the chat.

**[Download ChatGuard.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ChatGuard-v1.0/ChatGuard.jar)** · Category: Chat & Social

## How it works

Messages that are mostly capital letters become small, the same message cannot be sent twice in a row, and links are blocked. Every part has its own setting.

## Installation

1. Put `ChatGuard.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `chatguard.bypass` | Write whatever you want | op |

## Configuration

After the first start the settings are in `plugins/ChatGuard/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Messages with more capital letters than this become small, in percent. 100 = off
max-capitals: 60
# The same message is not sent twice within these seconds. 0 = off
repeat-seconds: 30
# Links and addresses of other servers
block-links: true
# These are allowed anyway
allowed-links:
  - "youtube.com"
  - "discord.gg"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
