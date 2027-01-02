# SafeZones

Zones without fights, monsters or building, for example around the spawn.

**[Download SafeZones.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SafeZones-v1.0/SafeZones.jar)** · Category: Storage & Protection

## How it works

Stand in the middle and use `/safezone create spawn 50`. Nobody can fight, build or be attacked by monsters within 50 blocks. Allow single things again with `/safezone toggle spawn pvp`, or `build` and `monsters`.

## Installation

1. Put `SafeZones.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/safezone` | Creates a round zone around you, or changes one | `/safezone create <zone> <radius>, /safezone delete <zone>, /safezone toggle <zone> <pvp\|build\|monsters> or /safezone list` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `safezones.manage` | Manage the zones | op |
| `safezones.build` | Build inside all zones | op |

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
