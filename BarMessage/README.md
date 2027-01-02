# BarMessage

Shows a message in a bar at the top of the screen. The bar gets shorter until it is gone.

**[Download BarMessage.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BarMessage-v1.0/BarMessage.jar)** · Category: Chat & Social

## How it works

`/bar 60 The event begins soon!` shows a message to everybody for 60 seconds. The bar gets shorter all the time, so players see how long it stays. `/bar stop` removes it early.

## Installation

1. Put `BarMessage.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bar` | Shows a message to everybody | `/bar <seconds> <text> \| /bar stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `barmessage.use` | Show messages in a bar | op |

## Configuration

After the first start the settings are in `plugins/BarMessage/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# PINK, BLUE, RED, GREEN, YELLOW, PURPLE or WHITE
color: YELLOW
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
