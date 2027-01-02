# FirstWords

Players choose their own join and quit messages.

**[Download FirstWords.jar](https://github.com/LeonTab-3/plugin-src/releases/download/FirstWords-v1.0/FirstWords.jar)** · Category: Chat & Social

## How it works

`/joinmessage join {name} is here, hide your cookies!` changes what all see when you join, and `quit` instead of `join` what they see when you leave. `{name}` stands for your name. Write `reset` to get the normal text back.

## Installation

1. Put `FirstWords.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/joinmessage` | Chooses the text that all see when you come or go | `/joinmessage <join\|quit> <text with {name}\|reset>` |

## Configuration

After the first start the settings are in `plugins/FirstWords/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Letters
max-length: 80
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
