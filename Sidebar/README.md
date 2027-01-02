# Sidebar

Shows kills, deaths and playtime on the right side of the screen.

**[Download Sidebar.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Sidebar-v1.0/Sidebar.jar)** · Category: Staff & Server

## How it works

Everybody sees kills, deaths, playtime and more on the right side of the screen. Each player can hide it with `/sidebar`. Change the title and the lines in the config.yml.

## Installation

1. Put `Sidebar.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/sidebar` | Hides or shows the sidebar | `/sidebar` |

## Configuration

After the first start the settings are in `plugins/Sidebar/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Colors: &a green, &c red, &e yellow, &6 gold, &f white, &l bold
title: "&6&lMy server"
# From top to bottom, at most 15 lines. These words are replaced:
# {online} {kills} {deaths} {hours} {x} {y} {z}
lines:
  - ""
  - "&eOnline: &f{online}"
  - "&eKills: &f{kills}"
  - "&eDeaths: &f{deaths}"
  - "&ePlaytime: &f{hours}h"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
