# ChunkLoader

A block that keeps its surroundings running, so that farms work while you are away.

**[Download ChunkLoader.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ChunkLoader-v1.0/ChunkLoader.jar)** · Category: World & Survival

## How it works

Craft it from a beacon-like core: an ender eye in the middle, obsidian in the corners and diamonds on the four sides. It keeps its own chunk loaded. Everybody can place a few.

## Installation

1. Put `ChunkLoader.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/chunkloader` | Gives you or another player a chunk loader | `/chunkloader [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `chunkloader.give` | Get a chunk loader by command | op |

## Configuration

After the first start the settings are in `plugins/ChunkLoader/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# For every player
max-loaders: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
