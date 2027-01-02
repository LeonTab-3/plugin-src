# ChestLog

Remembers who took something out of a chest or put something in.

**[Download ChestLog.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ChestLog-v1.0/ChestLog.jar)** · Category: Storage & Protection

## How it works

Look at a chest and use `/chestlog` to see who took out or put in which items, and when. The last 30 changes of every chest are kept.

## Installation

1. Put `ChestLog.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/chestlog` | Shows the story of the chest you look at | `/chestlog` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `chestlog.use` | See who used a chest | op |

## Configuration

After the first start the settings are in `plugins/ChestLog/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Entries that are remembered for every chest
entries: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
