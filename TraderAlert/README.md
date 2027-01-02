# TraderAlert

Tells you when a wandering trader has come and where to find it.

**[Download TraderAlert.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TraderAlert-v1.0/TraderAlert.jar)** · Category: World & Survival

## How it works

When a wandering trader comes, everybody near it reads where it is, and it glows for 30 seconds. `/trader` shows the closest one later.

## Installation

1. Put `TraderAlert.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/trader` | Shows where the closest wandering trader is | `/trader` |

## Configuration

After the first start the settings are in `plugins/TraderAlert/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Players in this distance hear about it
radius: 150
# The trader glows for so many seconds
glow: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
