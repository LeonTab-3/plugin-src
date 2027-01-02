# QuickEdit

Fill, replace and undo big areas with two corners and one command.

**[Download QuickEdit.jar](https://github.com/LeonTab-3/plugin-src/releases/download/QuickEdit-v1.0/QuickEdit.jar)** · Category: Staff & Server

## How it works

Stand in one corner and use `/quickedit 1`, then in the other one `/quickedit 2`. `/quickedit set stone` fills everything between them, and `/quickedit replace dirt grass_block` only changes one kind. `/quickedit undo` takes back your last ten changes, one after the other. Chests and other blocks with something inside are never touched.

## Installation

1. Put `QuickEdit.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/quickedit` | Chooses two corners, then fills or changes what is between them | `/quickedit 1, /quickedit 2, /quickedit set <block>, /quickedit replace <block> <block> or /quickedit undo` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `quickedit.use` | Change big areas | op |

## Configuration

After the first start the settings are in `plugins/QuickEdit/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The most blocks that one command can change
max-blocks: 50000
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
