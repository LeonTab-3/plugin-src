# EventCalendar

A calendar for server events. Everybody gets a reminder before they start.

**[Download EventCalendar.jar](https://github.com/LeonTab-3/plugin-src/releases/download/EventCalendar-v1.0/EventCalendar.jar)** · Category: Staff & Server

## How it works

The team adds an event with `/events add 24.12.2027 18:30 Christmas party`. Everybody sees the next ones with `/events` and gets a reminder 60, 10 and 1 minute before.

## Installation

1. Put `EventCalendar.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/events` | Shows the next events | `/events [add <dd.MM.yyyy> <HH:mm> <name> \| remove <number>]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `eventcalendar.manage` | Add and remove events | op |

## Configuration

After the first start the settings are in `plugins/EventCalendar/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes before the start
reminders: [60, 10, 1]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
