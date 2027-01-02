# RandomDrops

A challenge where every block drops something else.

**[Download RandomDrops.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RandomDrops-v1.0/RandomDrops.jar)** · Category: Minigames & Events

## How it works

Use `/randomdrops on`. Every kind of block drops something else now, but always the same thing, so you can learn what is good. `/randomdrops shuffle` mixes everything again.

## Installation

1. Put `RandomDrops.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/randomdrops` | Turns the challenge on or off, or mixes the drops again | `/randomdrops, /randomdrops on, /randomdrops off or /randomdrops shuffle` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `randomdrops.manage` | Change the challenge | op |

## Configuration

After the first start the settings are in `plugins/RandomDrops/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Whether the challenge is on. Changed by /randomdrops on and off.
enabled: false
# Decides which block drops what. Changed by /randomdrops shuffle.
seed: 1
# These items never drop. Items from the creative mode and spawn eggs never drop either.
never:
  - NETHER_STAR
  - ELYTRA
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
