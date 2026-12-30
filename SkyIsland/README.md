# SkyIsland

Every player gets an own small island in the sky.

**[Download SkyIsland.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SkyIsland-v1.0/SkyIsland.jar)** · Category: World & Survival

## How it works

An island has a tree, some dirt and a chest with the most important things. Use /island visit to look at the islands of others.

## Installation

1. Put `SkyIsland.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/island` | Teleports you to your island and creates it the first time | `/island or /island visit <player>` |

## Configuration

After the first start the settings are in `plugins/SkyIsland/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
world: world
height: 200
# Blocks between two islands
distance: 200
# The first island is this far away from the middle of the world
start: 20000
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
