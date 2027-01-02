# WouldYouRather

Difficult questions with two answers. Which one do most players choose?

**[Download WouldYouRather.jar](https://github.com/LeonTab-3/plugin-src/releases/download/WouldYouRather-v1.0/WouldYouRather.jar)** · Category: Chat & Social

## How it works

`/wouldyourather` asks everybody a question with two answers. Use `/choose 1` or `/choose 2` within 30 seconds, and then you see what most players would do.

## Installation

1. Put `WouldYouRather.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/wouldyourather` | Asks a new question | `/wouldyourather` |
| `/choose` | Answers the question | `/choose <1\|2>` |

## Configuration

After the first start the settings are in `plugins/WouldYouRather/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 30
questions:
  - "live in the Nether | live in the End"
  - "only eat rotten flesh | never sleep again"
  - "fight ten small zombies | fight one big creeper"
  - "lose all your diamonds | lose your best friend's house"
  - "always walk backwards | always jump"
  - "have a dragon as a pet | be able to fly"
  - "build only with dirt | mine only with a wooden pickaxe"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
