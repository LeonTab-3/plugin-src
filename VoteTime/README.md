# VoteTime

Players vote for day or good weather.

**[Download VoteTime.jar](https://github.com/LeonTab-3/plugin-src/releases/download/VoteTime-v1.0/VoteTime.jar)** · Category: World & Survival

## How it works

`/voteday` asks for the day and `/votesun` for good weather. When half of the players in the world agree within a minute, it happens.

## Installation

1. Put `VoteTime.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/voteday` | Votes for day | `/voteday` |
| `/votesun` | Votes for good weather | `/votesun` |

## Configuration

After the first start the settings are in `plugins/VoteTime/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many percent of the players in the world have to vote
needed-percent: 50
# Votes count for this many seconds
vote-seconds: 60
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
