# Pregenerator

Creates the land around the spawn before the first player walks there.

**[Download Pregenerator.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Pregenerator-v1.0/Pregenerator.jar)** · Category: Staff & Server

## How it works

`/pregen 2000` creates all land up to 2000 blocks around the spawn. Your server does not lag later when players explore it. It takes a while, so do it before you open. `/pregen stop` ends it.

## Installation

1. Put `Pregenerator.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/pregen` | Creates the land up to a distance, or stops it | `/pregen <blocks\|stop>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `pregenerator.use` | Create land in advance | op |

## Configuration

After the first start the settings are in `plugins/Pregenerator/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# More is faster, but the server lags more
chunks-per-tick: 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
