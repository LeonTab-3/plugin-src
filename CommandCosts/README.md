# CommandCosts

Commands that cost diamonds, such as the random teleport.

**[Download CommandCosts.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CommandCosts-v1.0/CommandCosts.jar)** · Category: Staff & Server

## How it works

The first use shows the price. The same command again within 10 seconds pays it.

## Installation

1. Put `CommandCosts.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `commandcosts.free` | Use all commands for free | op |

## Configuration

After the first start the settings are in `plugins/CommandCosts/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Diamonds
commands:
  rtp: 1
  tpa: 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
