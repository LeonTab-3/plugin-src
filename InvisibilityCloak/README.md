# InvisibilityCloak

A cloak that hides you completely, with all your armor, as long as you sneak.

**[Download InvisibilityCloak.jar](https://github.com/LeonTab-3/plugin-src/releases/download/InvisibilityCloak-v1.0/InvisibilityCloak.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from phantom membranes around a leather chestplate. Wear it and sneak. Other players do not see you at all. Hitting somebody makes you visible for some seconds.

## Installation

1. Put `InvisibilityCloak.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/cloak` | Gives you or another player an invisibility cloak | `/cloak [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `invisibilitycloak.give` | Get an invisibility cloak by command | op |

## Configuration

After the first start the settings are in `plugins/InvisibilityCloak/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds that you are visible after a hit
visible-after-hit: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
