# Waypoints

Save places and let an arrow show you the way.

**[Download Waypoints.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Waypoints-v1.0/Waypoints.jar)** · Category: Teleport & Travel

## How it works

`/waypoint add home` saves where you are. Later `/waypoint go home` shows an arrow and the distance above your hotbar, and you walk there yourself. `/waypoint stop` hides it.

## Installation

1. Put `Waypoints.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/waypoint` | Saves places and shows the way to them | `/waypoint, /waypoint add <name>, /waypoint go <name>, /waypoint stop or /waypoint delete <name>` |

## Configuration

After the first start the settings are in `plugins/Waypoints/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many places a player can save
max-waypoints: 20
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
