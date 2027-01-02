# Countdown

A countdown for everybody, for example until an event starts.

**[Download Countdown.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Countdown-v1.0/Countdown.jar)** · Category: Staff & Server

## How it works

`/countdown 10m The event begins` shows a bar at the top of the screen for everybody, also for players who join later. `/countdown stop` ends it early.

## Installation

1. Put `Countdown.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/countdown` | Starts or stops a countdown | `/countdown <time, such as 90s, 10m or 1h30m> [title] or /countdown stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `countdown.manage` | Start and stop a countdown | op |

## Configuration

After the first start the settings are in `plugins/Countdown/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The title if none is given
title: "Countdown"
# RED, GREEN, BLUE, YELLOW, PURPLE, PINK or WHITE
color: YELLOW
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
