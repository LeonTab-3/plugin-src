# LagCleaner

Removes items from the ground from time to time, after a warning.

**[Download LagCleaner.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LagCleaner-v1.0/LagCleaner.jar)** · Category: Staff & Server

## How it works

Every 15 minutes, items that lie on the ground disappear after a warning, but only if there are many. Valuable items, items with a name and things of players who just died stay. `/lagcleaner` does it at once.

## Installation

1. Put `LagCleaner.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lagcleaner` | Removes the items now | `/lagcleaner` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lagcleaner.use` | Remove the items by command | op |

## Configuration

After the first start the settings are in `plugins/LagCleaner/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
minutes: 15
# Nothing happens while there are fewer items than this
minimum: 150
# These are never removed
keep:
  - NETHERITE_INGOT
  - NETHERITE_SCRAP
  - DIAMOND
  - ELYTRA
  - TOTEM_OF_UNDYING
  - NETHER_STAR
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
