# SlimeFinder

A map of the chunks around you where slimes can spawn.

**[Download SlimeFinder.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SlimeFinder-v1.0/SlimeFinder.jar)** · Category: World & Survival

## How it works

`/slimechunk` shows a small map with you in the middle. Green chunks are slime chunks, where slimes appear deep below the ground. Build your slime farm there.

## Installation

1. Put `SlimeFinder.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/slimechunk` | Shows a map of the slime chunks around you | `/slimechunk` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `slimefinder.use` | Use /slimechunk | true |

## Configuration

After the first start the settings are in `plugins/SlimeFinder/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many chunks around you the map shows, up to 8
radius: 4
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
