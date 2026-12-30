# InventoryRestore

Saves what players carry when they die, so the team can give it back after a bug.

**[Download InventoryRestore.jar](https://github.com/LeonTab-3/plugin-src/releases/download/InventoryRestore-v1.0/InventoryRestore.jar)** · Category: Staff & Server

## How it works

The last five deaths of everybody are kept. Every death can only be given back once, so nobody can copy items. The items go to the player, who has to be online.

## Installation

1. Put `InventoryRestore.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/restoreinv` | Shows or gives back the items of the last deaths | `/restoreinv <player> [number]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `inventoryrestore.use` | Give back lost items | op |

## Configuration

After the first start the settings are in `plugins/InventoryRestore/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
deaths: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
