# RedstoneLimit

Finds redstone clocks that never stop, and switches them off.

**[Download RedstoneLimit.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RedstoneLimit-v1.0/RedstoneLimit.jar)** · Category: Staff & Server

## How it works

A block that changes more than 120 times within ten seconds is a clock that makes the server slow. The plugin switches it off and tells the team where it is. Usual machines are not affected.

## Installation

1. Put `RedstoneLimit.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `redstonelimit.alerts` | Is told about stopped clocks | op |

## Configuration

After the first start the settings are in `plugins/RedstoneLimit/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# A block that changes more often than this within ten seconds is a clock that is too fast
changes: 120
# Tells the team
alerts: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
