# AutoReply

Answers questions that players ask in the chat again and again.

**[Download AutoReply.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AutoReply-v1.0/AutoReply.jar)** · Category: Chat & Social

## How it works

The config.yml has pairs of words and answers. When a message contains all the words, in any order, the server writes the answer. Write words together with a plus sign, such as `how+home`.

## Installation

1. Put `AutoReply.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/AutoReply/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# When a message contains all words, the answer is sent. Words can be joined with +.
answers:
  "how+claim": "Use a golden shovel to protect your land."
  "how+home": "Set your home with /sethome and come back with /home."
  "where+spawn": "Use /spawn to get there."
  "server+ip": "You find the address in your server list."
# Seconds before the same answer is sent again
cooldown: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
