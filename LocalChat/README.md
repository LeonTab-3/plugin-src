# LocalChat

Only players nearby hear what you say. Shout to reach everybody.

**[Download LocalChat.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LocalChat-v1.0/LocalChat.jar)** · Category: Chat & Social

## How it works

Messages reach players within 100 blocks. `/shout <message>` reaches everybody, but makes you a bit hungry.

## Installation

1. Put `LocalChat.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/shout` | Writes to all players | `/shout <message>` |

## Configuration

After the first start the settings are in `plugins/LocalChat/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks
distance: 100
# Food points that a shout costs, 0 for none
shout-hunger: 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
