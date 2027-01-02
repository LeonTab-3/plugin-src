# CommandPlanner

Runs commands at fixed times or again and again.

**[Download CommandPlanner.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CommandPlanner-v1.0/CommandPlanner.jar)** · Category: Staff & Server

## How it works

Write lines into the config.yml. `18:00 say Good evening` runs every day at that time, and `30m save-all` runs every 30 minutes. The console runs them, so they may do everything.

## Installation

1. Put `CommandPlanner.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/CommandPlanner/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# "HH:mm command" runs every day, "30m command" every 30 minutes.
commands:
  - "18:00 say It is evening. Have fun!"
  - "120m say Do not forget to take a break."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
