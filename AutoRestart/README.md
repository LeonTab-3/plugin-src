# AutoRestart

Restarts the server every day and warns the players before.

**[Download AutoRestart.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AutoRestart-v1.0/AutoRestart.jar)** · Category: Staff & Server

## How it works

The server restarts every day at the times from the config.yml, and players are warned 30, 10, 5 and 1 minutes before. `/autorestart 10` restarts in ten minutes, and `/autorestart cancel` leaves the next restart out.

## Installation

1. Put `AutoRestart.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/autorestart` | Shows the next restart, restarts in some minutes or leaves out the next one | `/autorestart or /autorestart <minutes> or /autorestart cancel` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `autorestart.manage` | Change the next restart | op |

## Configuration

After the first start the settings are in `plugins/AutoRestart/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# When the server restarts every day. Empty = never by itself: times: []
times:
  - "04:00"
# For example Europe/Berlin. Empty = the time of the server computer
time-zone: ""
# How many minutes before the players are warned. The last 5 seconds are counted too.
warnings: [30, 10, 5, 1]
# true: starts the server again with the restart-script from the spigot.yml.
# false: only stops it, for hosts that start it again by themselves.
use-restart-script: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
