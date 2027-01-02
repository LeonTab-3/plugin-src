# CommandCooldowns

Players have to wait before they can use certain commands again.

**[Download CommandCooldowns.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CommandCooldowns-v1.0/CommandCooldowns.jar)** · Category: Staff & Server

## How it works

Write commands and seconds into the config.yml. Players have to wait that long before they use the command again. Other names of the same command count too.

## Installation

1. Put `CommandCooldowns.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `commandcooldowns.bypass` | Use commands without waiting | op |

## Configuration

After the first start the settings are in `plugins/CommandCooldowns/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds
commands:
  rtp: 60
  home: 10
  spawn: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
