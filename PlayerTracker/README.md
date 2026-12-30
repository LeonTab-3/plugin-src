# PlayerTracker

A compass that points to the closest other player.

**[Download PlayerTracker.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PlayerTracker-v1.0/PlayerTracker.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from a compass with an ender eye above, below, left and right. It shows the way and the distance while you hold it. Sneaking players cannot be found.

## Installation

1. Put `PlayerTracker.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/playertracker` | Gives you or another player a player tracker | `/playertracker [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `playertracker.give` | Get a player tracker by command | op |

## Configuration

After the first start the settings are in `plugins/PlayerTracker/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Players further away are not found
range: 1000
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
