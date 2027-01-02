# PingKick

Warns players with a very slow connection and kicks them if it stays slow.

**[Download PingKick.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PingKick-v1.0/PingKick.jar)** · Category: Staff & Server

## How it works

The plugin looks at the connections every 15 seconds. Who is over 500 milliseconds gets a warning, and after four slow checks in a row the player is kicked. Both numbers are in the config.yml.

## Installation

1. Put `PingKick.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `pingkick.bypass` | Is never kicked | op |

## Configuration

After the first start the settings are in `plugins/PingKick/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Milliseconds
max-ping: 500
# This many slow checks in a row are too many. One check takes 15 seconds.
checks: 4
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
