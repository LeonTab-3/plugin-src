# RolePlay

Commands for playing a role: describe what you do, try something or whisper.

**[Download RolePlay.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RolePlay-v1.0/RolePlay.jar)** · Category: Chat & Social

## How it works

Everything is only seen by players near you. For attempt, luck decides.

## Installation

1. Put `RolePlay.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/act` | Describes what you are doing | `/act <text>` |
| `/describe` | Describes what the others see | `/describe <text>` |
| `/attempt` | Tries something that can fail | `/attempt <text>` |
| `/whisperto` | Only players next to you can hear it | `/whisperto <text>` |

## Configuration

After the first start the settings are in `plugins/RolePlay/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks in which others can read it
radius: 30.0
whisper-radius: 4.0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
