# AntiBot

Stops attacks where many new accounts join at the same time.

**[Download AntiBot.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AntiBot-v1.0/AntiBot.jar)** · Category: Staff & Server

## How it works

When many new accounts join within a few seconds, the server closes for new players for two minutes. Everybody who was there before can still join. `/antibot open` ends the lock early.

## Installation

1. Put `AntiBot.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/antibot` | Shows the state, or lets new players in again | `/antibot or /antibot open` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `antibot.manage` | See the state and end the protection | op |

## Configuration

After the first start the settings are in `plugins/AntiBot/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# When more new accounts than this join within the seconds, new accounts have to wait
joins: 6
seconds: 10
# How long nobody new can join then. Players who were here before always can.
closed-seconds: 120
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
