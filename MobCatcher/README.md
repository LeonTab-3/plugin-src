# MobCatcher

Catch mobs in a ball and let them out somewhere else.

**[Download MobCatcher.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MobCatcher-v1.0/MobCatcher.jar)** · Category: Abilities, Gems & Items

## How it works

Craft a ball from an ender pearl with four iron ingots around it. Right-click a mob to catch it and right-click a block to let it out. The mob stays exactly as it was, and you can use the ball again. Pets of other players cannot be caught.

## Installation

1. Put `MobCatcher.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mobcatcher` | Shows how to craft and use a mob ball | `/mobcatcher` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `mobcatcher.use` | Lets the player catch mobs | true |

## Configuration

After the first start the settings are in `plugins/MobCatcher/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Mobs that nobody can catch
not-allowed:
  - ENDER_DRAGON
  - WITHER
  - WARDEN
  - ELDER_GUARDIAN
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
