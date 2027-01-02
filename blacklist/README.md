# blacklist

Blocks chat messages with blacklisted words and reports them to Discord.

**[Download blacklist.jar](https://github.com/LeonTab-3/plugin-src/releases/download/blacklist-v${version}/blacklist.jar)** · Category: Chat & Social

## How it works

Write the forbidden words into the config.yml. Messages with them are not sent. If you put the address of your own Discord webhook there, your Discord gets a message about it too.

## Installation

1. Put `blacklist.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.21 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/blacklist/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
blacklisted-words:
  - "badword1"
  - "badword2"
# Reports are only sent once you put your own webhook URL here
discord-webhook: "https://discord.com/api/webhooks/YOUR_WEBHOOK_URL"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
