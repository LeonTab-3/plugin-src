# NewbieProtection

New players cannot be attacked by other players at first.

**[Download NewbieProtection.jar](https://github.com/LeonTab-3/plugin-src/releases/download/NewbieProtection-v1.0/NewbieProtection.jar)** · Category: PvP & Combat

## How it works

For their first 30 minutes on the server, new players cannot be hurt by others, and they cannot attack anybody either. Whoever wants to fight earlier uses `/protection end`.

## Installation

1. Put `NewbieProtection.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/protection` | Shows how long you are protected, or ends it | `/protection or /protection end` |

## Configuration

After the first start the settings are in `plugins/NewbieProtection/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many minutes new players are protected. Only time on the server counts.
minutes: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
