# ItemBan

Forbids items that nobody should craft or use.

**[Download ItemBan.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ItemBan-v1.0/ItemBan.jar)** · Category: Staff & Server

## How it works

Hold an item and use `/itemban add`, or write its name. Nobody can craft, place or use it any more. `/itemban remove` allows it again, and `/itemban list` shows all forbidden items.

## Installation

1. Put `ItemBan.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/itemban` | Forbids or allows an item. Without a name it is the one in your hand. | `/itemban add [item], /itemban remove [item] or /itemban list` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `itemban.manage` | Choose the forbidden items | op |
| `itemban.bypass` | Use forbidden items | op |

## Configuration

After the first start the settings are in `plugins/ItemBan/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The command changes this list
items: []
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
