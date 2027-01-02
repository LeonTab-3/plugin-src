# Jail

Puts players into a jail for some minutes.

**[Download Jail.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Jail-v1.0/Jail.jar)** · Category: Staff & Server

## How it works

Stand in your jail and use `/jail set`. `/jail <player> 10m` puts somebody in for ten minutes. They cannot walk away, build or use commands. Only the time that they are online counts. `/unjail <player>` lets them out early.

## Installation

1. Put `Jail.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/jail` | Jails a player, or sets the place of the jail | `/jail <player> <time, for example 10m> or /jail set` |
| `/unjail` | Lets a player out of the jail | `/unjail <player>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `jail.manage` | Put players into the jail | op |
| `jail.exempt` | Cannot be jailed | op |

## Configuration

After the first start the settings are in `plugins/Jail/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How far players can walk inside the jail, in blocks
radius: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
