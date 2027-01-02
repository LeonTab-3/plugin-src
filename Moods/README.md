# Moods

Show the others how you feel or what you are doing with a word behind your name.

**[Download Moods.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Moods-v1.0/Moods.jar)** · Category: Chat & Social

## How it works

`/mood happy` or `/mood building` shows a small word behind your name in the player list. `/mood` shows all of them, and `/mood off` takes it away.

## Installation

1. Put `Moods.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mood` | Sets the word behind your name in the player list | `/mood <word\|off>` |

## Configuration

After the first start the settings are in `plugins/Moods/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
moods:
  happy: "&e☺"
  sad: "&9☹"
  busy: "&c[busy]"
  building: "&6[building]"
  mining: "&7[mining]"
  recording: "&4[rec]"
  eating: "&a[eating]"
  bored: "&8[bored]"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
