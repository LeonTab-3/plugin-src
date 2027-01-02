# Meteor

Meteors full of ore fall from the sky.

**[Download Meteor.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Meteor-v1.0/Meteor.jar)** · Category: World & Survival

## How it works

Every hour a meteor lands not too far from a player, and the chat says where. It is made of magma with ore inside, so go and dig. It never destroys buildings. `/meteor` lets one fall at once.

## Installation

1. Put `Meteor.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/meteor` | Lets a meteor fall | `/meteor` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `meteor.start` | Let a meteor fall by command | op |

## Configuration

After the first start the settings are in `plugins/Meteor/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes between two meteors. 0 = only by command.
minutes: 60
# How far away from a player it lands, in blocks
min-distance: 40
max-distance: 100
# What the meteor is made of. The numbers are the chances compared to each other.
blocks:
  MAGMA_BLOCK: 40
  OBSIDIAN: 15
  IRON_ORE: 20
  GOLD_ORE: 12
  DIAMOND_ORE: 5
  EMERALD_ORE: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
