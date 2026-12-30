# DimensionLock

Keeps the Nether or the End closed until you open it.

**[Download DimensionLock.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DimensionLock-v1.0/DimensionLock.jar)** · Category: Staff & Server

## Installation

1. Put `DimensionLock.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/dimension` | Opens or closes the Nether or the End | `/dimension <open\|close> <nether\|end>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `dimensionlock.manage` | Open and close dimensions | op |
| `dimensionlock.bypass` | Enter closed dimensions | op |

## Configuration

After the first start the settings are in `plugins/DimensionLock/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The command changes these
nether-closed: false
end-closed: false
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
