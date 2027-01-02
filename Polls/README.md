# Polls

Ask the whole server a question and let everybody vote.

**[Download Polls.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Polls-v1.0/Polls.jar)** · Category: Chat & Social

## How it works

`/poll create Which game next? / Spleef / TntRun` asks everybody. Players click an answer or use `/poll 1`. The result comes after five minutes, or earlier with `/poll end`.

## Installation

1. Put `Polls.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/poll` | Shows the poll, votes, or starts and ends a poll | `/poll or /poll <number> or /poll create Question? / Answer / Answer or /poll end` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `polls.manage` | Start and end polls | op |

## Configuration

After the first start the settings are in `plugins/Polls/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# A poll ends by itself after this time
minutes: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
