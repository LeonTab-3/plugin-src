# HealingTotem

A totem for the ground that heals you and your friends around it for a while.

**[Download HealingTotem.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HealingTotem-v1.0/HealingTotem.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from gold and a ghast tear on a fence. Right-click the ground to put it up. It heals every player near it, burns out after 30 seconds and never comes back.

## Installation

1. Put `HealingTotem.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/healingtotem` | Gives you or another player a healing totem | `/healingtotem [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `healingtotem.give` | Get a healing totem by command | op |

## Configuration

After the first start the settings are in `plugins/HealingTotem/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 30
radius: 6.0
# Half hearts every second
heals: 1.0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
