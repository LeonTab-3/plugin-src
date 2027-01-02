# JoinTitles

A big title on the screen for everybody who joins, with another one for new players.

**[Download JoinTitles.jar](https://github.com/LeonTab-3/plugin-src/releases/download/JoinTitles-v1.0/JoinTitles.jar)** · Category: Staff & Server

## How it works

Everybody who joins sees a big text on the screen. Players who are here for the first time see another one. Change both texts, the colors and the time in the config.yml.

## Installation

1. Put `JoinTitles.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/JoinTitles/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# {player}, {online} and {max} are filled in. Colors work with "&"
title: "&6Welcome back!"
subtitle: "&e{player}, {online} of {max} players are here"
new-title: "&aHello {player}!"
new-subtitle: "&7Nice that you are here for the first time"
seconds: 4
# A sound for the player, or "" for none
sound: ENTITY_PLAYER_LEVELUP
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
