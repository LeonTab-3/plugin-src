# BlockLog

Remembers who placed and broke blocks. Click one to see its story.

**[Download BlockLog.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BlockLog-v1.0/BlockLog.jar)** · Category: Storage & Protection

## How it works

Turn the lookup on with `/blocklog`. A left-click shows who changed a block, and a right-click shows the place next to it, for example where a block is missing. The changes are saved inside the world, so you need no database.

## Installation

1. Put `BlockLog.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/blocklog` | Turns the lookup on or off. Then click a block. | `/blocklog` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `blocklog.use` | See who changed blocks | op |

## Configuration

After the first start the settings are in `plugins/BlockLog/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Changes that are remembered for every chunk. The oldest are forgotten first.
changes-per-chunk: 400
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
