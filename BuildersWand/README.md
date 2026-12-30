# BuildersWand

Extends a wall or a floor by a whole row with one click.

**[Download BuildersWand.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BuildersWand-v1.0/BuildersWand.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from a diamond in the upper right corner and two sticks diagonally below. Right-click the side of a block: up to nine blocks of the same kind next to it get a new block in front. The blocks come from your inventory.

## Installation

1. Put `BuildersWand.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/builderswand` | Gives you or another player a builder's wand | `/builderswand [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `builderswand.give` | Get a builder's wand by command | op |

## Configuration

After the first start the settings are in `plugins/BuildersWand/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks for one click
max-blocks: 9
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
