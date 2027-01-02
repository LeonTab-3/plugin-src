# Earthquake

The ground shakes, loose blocks fall and everybody stumbles.

**[Download Earthquake.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Earthquake-v1.0/Earthquake.jar)** · Category: World & Survival

## How it works

`/earthquake` shakes the ground around you for ten seconds. Sand, gravel and similar blocks fall down, but buildings stay whole. It can also happen on its own, with a chance of 10 percent every hour.

## Installation

1. Put `Earthquake.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/earthquake` | Starts an earthquake around you or another player | `/earthquake [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `earthquake.use` | Start earthquakes | op |

## Configuration

After the first start the settings are in `plugins/Earthquake/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 10
radius: 25
# Percent chance for an earthquake somewhere every hour
chance-per-hour: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
