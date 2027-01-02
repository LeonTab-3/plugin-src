# Warps

Public places that everyone can teleport to.

**[Download Warps.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Warps-v1.0/Warps.jar)** · Category: Teleport & Travel

## How it works

Stand at the place and use `/setwarp <name>`. Everybody sees all places with `/warp` and gets there with `/warp <name>` after standing still for three seconds.

## Installation

1. Put `Warps.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/warp` | Shows all warps or teleports you to one | `/warp or /warp <name>` |
| `/setwarp` | Makes a warp where you are standing | `/setwarp <name>` |
| `/delwarp` | Deletes a warp | `/delwarp <name>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `warps.manage` | Make and delete warps | op |

## Configuration

After the first start the settings are in `plugins/Warps/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long players have to stand still before the teleport
wait-seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
