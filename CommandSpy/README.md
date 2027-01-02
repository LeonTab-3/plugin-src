# CommandSpy

Lets the team see which commands the players use.

**[Download CommandSpy.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CommandSpy-v1.0/CommandSpy.jar)** · Category: Staff & Server

## How it works

Use `/commandspy`, and you see every command that other players enter. Commands with passwords or private messages are never shown.

## Installation

1. Put `CommandSpy.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/commandspy` | Turns the messages on or off for you | `/commandspy` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `commandspy.use` | See the commands of other players | op |
| `commandspy.hidden` | Nobody sees your commands | false |

## Configuration

After the first start the settings are in `plugins/CommandSpy/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Nobody should read these, for example because of passwords
hidden-commands:
  - login
  - register
  - msg
  - tell
  - w
  - r
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
