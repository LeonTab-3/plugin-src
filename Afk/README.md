# Afk

Shows who is away from the keyboard.

**[Download Afk.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Afk-v1.0/Afk.jar)** · Category: Chat & Social

## How it works

Players who do nothing for five minutes count as away, and everybody can read it in the chat. `/afk` does the same at once. Moving, clicking or writing ends it.

## Installation

1. Put `Afk.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/afk` | Tells the others that you are away | `/afk` |

## Configuration

After the first start the settings are in `plugins/Afk/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes without doing anything until a player counts as away. 0 = only with /afk
auto-minutes: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
