# TypingRace

The server writes a sentence, and everybody types it as fast as possible.

**[Download TypingRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TypingRace-v1.0/TypingRace.jar)** · Category: Chat & Social

## How it works

The sentence is shown with invisible marks between the words, so copying it does not work. The first right answer wins, and the words per minute are shown.

## Installation

1. Put `TypingRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/typingrace` | Starts a race for everybody | `/typingrace` |

## Configuration

After the first start the settings are in `plugins/TypingRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 60
# Seconds until the next race can start
wait: 60
sentences:
  - "The quick brown fox jumps over the lazy creeper"
  - "Never dig straight down without a bucket of water"
  - "A good farmer always closes the gate behind the cows"
  - "Seven skeletons sing a song under the full moon"
  - "Diamonds are deep but redstone is deeper"
  - "My house is made of wood and that was a mistake"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
