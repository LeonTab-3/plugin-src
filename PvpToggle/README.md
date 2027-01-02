# PvpToggle

Every player decides whether to take part in fights.

**[Download PvpToggle.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PvpToggle-v1.0/PvpToggle.jar)** · Category: PvP & Combat

## How it works

`/pvp` decides whether you take part in fights. When it is off, nobody can attack you, and you cannot attack either. You have to wait 30 seconds after a fight before you can turn it off.

## Installation

1. Put `PvpToggle.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/pvp` | Turns fights with other players on or off for you | `/pvp` |

## Configuration

After the first start the settings are in `plugins/PvpToggle/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Whether new players can be attacked
default: true
# Seconds after a fight until a player can turn PvP off
combat-seconds: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
