# CoordsHud

Shows your coordinates, the direction and the time above the hotbar.

**[Download CoordsHud.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CoordsHud-v1.0/CoordsHud.jar)** · Category: World & Survival

## How it works

`/coords` shows your place, the direction, the biome and the time of the game above the hotbar. Use it again to hide the line. You can change the text in the config.yml.

## Installation

1. Put `CoordsHud.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/coords` | Turns the coordinates above the hotbar on or off | `/coords` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `coordshud.use` | Use /coords | true |

## Configuration

After the first start the settings are in `plugins/CoordsHud/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Turn it on for players who never used /coords
on-by-default: false
# You can use {x}, {y}, {z}, {direction}, {biome} and {time}
format: "&6XYZ &f{x} {y} {z}  &6{direction}  &f{biome}  &6{time}"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
