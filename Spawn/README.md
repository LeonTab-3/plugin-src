# Spawn

One place where everybody starts, with /spawn to come back.

**[Download Spawn.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Spawn-v1.0/Spawn.jar)** · Category: Teleport & Travel

## How it works

Stand at the right place and use `/setspawn`. New players start there, players without a bed come back to life there, and `/spawn` takes you there after three seconds.

## Installation

1. Put `Spawn.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/spawn` | Takes you to the spawn | `/spawn` |
| `/setspawn` | Makes this place the spawn | `/setspawn` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `spawn.set` | Set the spawn | op |

## Configuration

After the first start the settings are in `plugins/Spawn/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Players must not move for so many seconds before the teleport
wait-seconds: 3
# New players start at the spawn
first-join: true
# Players without a bed come back to life at the spawn
respawn: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
