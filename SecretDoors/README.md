# SecretDoors

Walls that open when somebody clicks the right block. Nobody can see where they are.

**[Download SecretDoors.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SecretDoors-v1.0/SecretDoors.jar)** · Category: World & Survival

## How it works

Right-click full blocks with the secret key to make them part of a door, and again to undo it. A right-click with anything else on one of them opens all parts that touch each other. Sneak to place a block against the door instead.

## Installation

1. Put `SecretDoors.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/secretkey` | Gives you or another player a secret key | `/secretkey [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `secretdoors.give` | Get a secret key by command | op |

## Configuration

After the first start the settings are in `plugins/SecretDoors/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long a door stays open
seconds: 3
# How many blocks can open together
max-blocks: 16
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
