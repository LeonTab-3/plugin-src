# Giveaway

Give away an item. One random player wins it.

**[Download Giveaway.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Giveaway-v1.0/Giveaway.jar)** · Category: Economy & Rewards

## How it works

Hold the item and use `/giveaway start`. The others have 60 seconds to use `/giveaway join`, and then one of them gets it by chance. If nobody joins, you get it back.

## Installation

1. Put `Giveaway.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/giveaway` | Gives away the item in your hand, or enters the current giveaway | `/giveaway start or /giveaway join` |

## Configuration

After the first start the settings are in `plugins/Giveaway/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long players can join
seconds: 60
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
