# NumberGuess

Everybody guesses a number in the chat. The server says higher or lower.

**[Download NumberGuess.jar](https://github.com/LeonTab-3/plugin-src/releases/download/NumberGuess-v1.0/NumberGuess.jar)** · Category: Minigames & Events

## How it works

`/guessnumber` starts a round. Write numbers from 1 to 500 into the chat, and the server answers if its number is higher or lower. Whoever finds it first gets a diamond.

## Installation

1. Put `NumberGuess.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/guessnumber` | Starts a round | `/guessnumber` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `numberguess.start` | Start a round | op |

## Configuration

After the first start the settings are in `plugins/NumberGuess/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
max: 500
seconds: 120
reward: "DIAMOND 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
