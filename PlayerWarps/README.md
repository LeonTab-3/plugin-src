# PlayerWarps

Players open their own public places, such as shops and farms, for some diamonds.

**[Download PlayerWarps.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PlayerWarps-v1.0/PlayerWarps.jar)** · Category: Teleport & Travel

## How it works

The list is sorted by visitors. If a place is not safe any more, because somebody has put lava there, nobody is teleported.

## Installation

1. Put `PlayerWarps.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/pwarp` | Shows all places, visits one or manages your own | `/pwarp, /pwarp <name>, /pwarp create <name> or /pwarp delete <name>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `playerwarps.delete` | Delete the places of all players | op |

## Configuration

After the first start the settings are in `plugins/PlayerWarps/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Diamonds for a new place
price: 5
# Places for every player
most: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
