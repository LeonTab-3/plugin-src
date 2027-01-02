# Riddles

The server asks a riddle, and the first right answer wins a prize.

**[Download Riddles.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Riddles-v1.0/Riddles.jar)** · Category: Chat & Social

## How it works

Every 20 minutes the server asks a riddle. Write the answer into the chat. The first right one wins a diamond. Add your own riddles to the config.yml.

## Installation

1. Put `Riddles.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/Riddles/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes between two riddles
minutes: 20
prize: "DIAMOND 1"
# "question = answer", more answers with |
riddles:
  - "What gets wetter the more it dries? = towel|a towel"
  - "What has keys but opens no door? = piano|a piano"
  - "What has hands but cannot clap? = clock|a clock"
  - "I explode when I like you too much. Who am I? = creeper|a creeper"
  - "What goes up but never comes down? = age|your age"
  - "It has cities but no houses, rivers but no water. = map|a map"
  - "The more you take, the more you leave behind. = steps|footsteps"
  - "I hate it when you look into my eyes. = enderman|an enderman"
  - "What has a neck but no head? = bottle|a bottle"
  - "I am black when you find me, red when you use me and gray in the end. = coal"
  - "I sleep upside down and see with my ears. = bat|a bat"
  - "What has one eye but cannot see? = needle|a needle"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
