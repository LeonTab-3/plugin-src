# CommandBlocker

Hides and blocks commands that players should not know, such as /plugins.

**[Download CommandBlocker.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CommandBlocker-v1.0/CommandBlocker.jar)** · Category: Staff & Server

## How it works

The commands from the config.yml answer as if they did not exist, and they are missing in the list that appears after the slash. Forms such as `/bukkit:plugins` are blocked too.

## Installation

1. Put `CommandBlocker.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `commandblocker.bypass` | Use all commands | op |

## Configuration

After the first start the settings are in `plugins/CommandBlocker/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Without the /. Commands with a plugin in front, like /bukkit:plugins, are blocked too.
commands:
  - plugins
  - pl
  - version
  - ver
  - about
  - icanhasbukkit
message: "&cThis command does not exist."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
