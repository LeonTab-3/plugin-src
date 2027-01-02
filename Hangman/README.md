# Hangman

Guess a word letter by letter in the chat before the man hangs.

**[Download Hangman.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Hangman-v1.0/Hangman.jar)** · Category: Minigames & Events

## How it works

`/hangman` starts a round for the whole server. Everybody guesses with `/hangman <letter>` or with the whole word. After eight mistakes the round is lost. Whoever finds the word gets a small reward.

## Installation

1. Put `Hangman.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/hangman` | Starts a round for everybody, or guesses a letter or the word | `/hangman or /hangman <letter or word>` |

## Configuration

After the first start the settings are in `plugins/Hangman/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Mistakes until the round is lost
mistakes: 8
# The winner gets this item. Empty = nothing
reward: "GOLD_INGOT 2"
words:
  - creeper
  - obsidian
  - enchantment
  - pickaxe
  - village
  - dragon
  - redstone
  - furnace
  - skeleton
  - emerald
  - portal
  - mushroom
  - waterfall
  - treasure
  - beacon
  - lantern
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
