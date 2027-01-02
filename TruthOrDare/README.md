# TruthOrDare

The classic party game. The server picks a player, who chooses truth or dare.

**[Download TruthOrDare.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TruthOrDare-v1.0/TruthOrDare.jar)** · Category: Chat & Social

## How it works

Everybody uses `/truthordare join`. `/truthordare spin` chooses a player, who answers with `/truth` for a question or `/dare` for a task. Put your own questions and tasks into the config.yml.

## Installation

1. Put `TruthOrDare.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/truthordare` | Joins or leaves the game, or spins for the next player | `/truthordare <join\|leave\|spin>` |
| `/truth` | Chooses a question | `/truth` |
| `/dare` | Chooses a task | `/dare` |

## Configuration

After the first start the settings are in `plugins/TruthOrDare/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
truths:
  - "What is the worst thing you have built?"
  - "Have you ever taken something from a chest that was not yours?"
  - "Who is the best builder on this server?"
  - "What did you do when you found your first diamond?"
  - "Which mob are you afraid of?"
dares:
  - "Jump into the next water without looking."
  - "Give the player next to you five blocks of your choice."
  - "Build a statue of the last player who died."
  - "Speak only in questions for five minutes."
  - "Eat something rotten right now."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
