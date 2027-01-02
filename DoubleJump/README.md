# DoubleJump

Jump a second time in the air.

**[Download DoubleJump.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DoubleJump-v1.0/DoubleJump.jar)** · Category: Abilities, Gems & Items

## How it works

Use `/doublejump`, jump and press the jump key again in the air. You fly a bit forward, and the landing does not hurt. After three seconds you can do it again.

## Installation

1. Put `DoubleJump.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/doublejump` | Turns your double jump on or off | `/doublejump` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `doublejump.use` | Jump a second time in the air | true |

## Configuration

After the first start the settings are in `plugins/DoubleJump/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How far the second jump goes forward and up
forward: 0.8
up: 0.7
# How long a player has to wait until the next one, in seconds
cooldown-seconds: 3
# No damage from the first fall after a double jump
prevent-fall-damage: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
