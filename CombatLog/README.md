# CombatLog

Punishes players who log out during a fight.

**[Download CombatLog.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CombatLog-v1.0/CombatLog.jar)** · Category: PvP & Combat

## How it works

A hit between two players starts a fight that lasts for 15 seconds after the last hit. Whoever logs out during that time dies, and commands such as `/home` do not work. A kick by the server does not count.

## Installation

1. Put `CombatLog.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `combatlog.bypass` | Use blocked commands during a fight | false |

## Configuration

After the first start the settings are in `plugins/CombatLog/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds a fight lasts after the last hit
combat-seconds: 15
# Commands nobody can use to run away from a fight
blocked-commands:
  - spawn
  - home
  - tpa
  - tpaccept
  - tpahere
  - warp
  - back
  - rtp
  - wild
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
