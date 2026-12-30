# LostAndFound

Items that would disappear on the ground wait in a menu for everybody.

**[Download LostAndFound.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LostAndFound-v1.0/LostAndFound.jar)** · Category: Storage & Protection

## How it works

When an item lies on the ground for too long, it goes into the box instead of disappearing. Everybody can take things out, but nobody can put something in. When the box is full, the oldest item makes room.

## Installation

1. Put `LostAndFound.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lostandfound` | Shows items that somebody has lost | `/lostandfound` |

## Configuration

After the first start the settings are in `plugins/LostAndFound/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Items that nobody needs
ignored: [COBBLESTONE, DIRT, GRAVEL, NETHERRACK, ROTTEN_FLESH, COBBLED_DEEPSLATE]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
