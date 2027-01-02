# LavaWalker

Craftable boots that let you walk over lava.

**[Download LavaWalker.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LavaWalker-v1.0/LavaWalker.jar)** · Category: World & Survival

## How it works

Craft the boots from diamond boots with a magma cream below and obsidian on both sides, `/lavawalker` shows how. Step onto lava from the shore, and it gets solid under your feet. After three seconds it is lava again, so keep walking.

## Installation

1. Put `LavaWalker.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lavawalker` | Shows how to craft the boots | `/lavawalker` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lavawalker.use` | Lets the boots work | true |

## Configuration

After the first start the settings are in `plugins/LavaWalker/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many blocks around the player get solid
radius: 2
# After this many seconds they turn into lava again
seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
