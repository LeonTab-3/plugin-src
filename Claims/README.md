# Claims

Players protect their land chunk by chunk.

**[Download Claims.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Claims-v1.0/Claims.jar)** · Category: Storage & Protection

## How it works

Stand on your land and use `/claim`. The whole chunk, 16 by 16 blocks from the bottom to the top, is yours, and nobody else can build or open anything there. Let friends build with `/claim trust <player>`. Everybody can protect nine chunks.

## Installation

1. Put `Claims.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/claim` | Protects the chunk you are standing in | `/claim, /claim info, /claim trust <player> or /claim untrust <player>` |
| `/unclaim` | Gives up the chunk you are standing in | `/unclaim` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `claims.admin` | Build everywhere and remove every claim | op |

## Configuration

After the first start the settings are in `plugins/Claims/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many chunks (16x16 blocks, from the bottom to the top) a player can protect
max-chunks: 9
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
