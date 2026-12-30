# PortableHole

Opens a tunnel through a wall for a few seconds. Then the wall is back.

**[Download PortableHole.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PortableHole-v1.0/PortableHole.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from ender pearls around black wool. Right-click a wall. Chests, bedrock and the land of others stay closed. Whoever is still inside when it closes gets pushed out upwards.

## Installation

1. Put `PortableHole.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/portablehole` | Gives you or another player a portable hole | `/portablehole [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `portablehole.give` | Get a portable hole by command | op |

## Configuration

After the first start the settings are in `plugins/PortableHole/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 5
# How thick the wall can be
depth: 6
cooldown: 15
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
