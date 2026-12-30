# SuggestionBox

Players hand in ideas and vote for the ideas of others.

**[Download SuggestionBox.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SuggestionBox-v1.0/SuggestionBox.jar)** · Category: Chat & Social

## Installation

1. Put `SuggestionBox.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/suggest` | Hands in an idea | `/suggest <idea>` |
| `/suggestions` | Shows the best ideas, votes for one, or marks one as done | `/suggestions, /suggestions vote <number> or /suggestions done <number>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `suggestionbox.manage` | Mark ideas as done | op |

## Configuration

After the first start the settings are in `plugins/SuggestionBox/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Open ideas for every player
max-ideas: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
