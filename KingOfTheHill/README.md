# KingOfTheHill

Hold the hill long enough to win.

**[Download KingOfTheHill.jar](https://github.com/LeonTab-3/plugin-src/releases/download/KingOfTheHill-v1.0/KingOfTheHill.jar)** · Category: Minigames & Events

## How it works

Stand on the hill and use `/koth sethill`, then start with `/koth start`. Whoever stands on the hill alone collects time, and nobody does while two players are there. The first with 60 seconds wins. It can also start on its own, see the config.yml.

## Installation

1. Put `KingOfTheHill.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/koth` | Shows where the hill is, or controls the event | `/koth [sethill\|start\|stop]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `koth.admin` | Set the hill, start and stop the event | op |

## Configuration

After the first start the settings are in `plugins/KingOfTheHill/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Size of the hill in blocks around the place where /koth sethill was used
radius: 5
# Seconds a player has to hold the hill alone, in total
hold-seconds: 60
# The event ends without a winner after this many minutes
max-minutes: 10
# Minutes between two automatic events. 0 = only by command
interval-minutes: 60
# No automatic event while fewer players are online
min-players: 3
# What the winner gets
rewards:
  - DIAMOND 8
  - GOLDEN_APPLE 4
  - EXPERIENCE_BOTTLE 32
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
