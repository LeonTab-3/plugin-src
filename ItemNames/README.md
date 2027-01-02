# ItemNames

Give your items a colored name and a description.

**[Download ItemNames.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ItemNames-v1.0/ItemNames.jar)** · Category: Abilities, Gems & Items

## How it works

Hold an item and use `/rename &bMy sword`. `/lore` writes a description below it, and `|` begins a new line. Each change costs one experience level.

## Installation

1. Put `ItemNames.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/rename` | Names the item in your hand | `/rename <name>. Without a name, the old one is removed.` |
| `/lore` | Writes a description on the item in your hand | `/lore <text>. Use \| for a new line. Without a text, the description is removed.` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `itemnames.color` | Use colors like &6 in names and descriptions | true |

## Configuration

After the first start the settings are in `plugins/ItemNames/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many experience levels a new name or description costs
levels: 1
max-length: 40
max-lines: 4
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
