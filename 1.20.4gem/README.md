# 1.20.4gem

Pick one of five gems. Each has special abilities, used with `/usegem`.

**[Download 1.20.4gem.jar](https://github.com/LeonTab-3/plugin-src/releases/download/1.20.4gem-v1.0/1.20.4gem.jar)** · Category: Abilities, Gems & Items

## How it works

Everybody picks one gem with `/gem` after joining for the first time: archer, blade, wind, freeze or lava. `/gems` shows your gem and its level, and `/usegem` uses the ability of that level. Higher levels have stronger abilities.

## Installation

1. Put `1.20.4gem.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/gems` | View your current gem and its level. | `/gems` |
| `/gem` | Choose your gem (first-time players only). | `/gem <gemName>` |
| `/usegem` | Use the ability of your gem. | `/usegem` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `gemplugin.gems` | Allows the player to view their gem. | true |
| `gemplugin.gem` | Allows the player to choose a gem. | true |
| `gemplugin.usegem` | Allows the player to use their gem ability. | true |

## Configuration

After the first start the settings are in `plugins/1.20.4gem/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds a player has to wait between two uses of /usegem
ability-cooldown-seconds: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
