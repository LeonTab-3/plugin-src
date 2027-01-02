# Tpa

Ask other players if you may teleport to them.

**[Download Tpa.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Tpa-v1.0/Tpa.jar)** · Category: Teleport & Travel

## How it works

`/tpa <player>` asks if you may come, and `/tpahere <player>` asks somebody to come to you. The other one answers with `/tpaccept` or `/tpdeny` within a minute. Whoever teleports has to stand still for three seconds.

## Installation

1. Put `Tpa.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/tpa` | Asks a player if you may teleport to them | `/tpa <player>` |
| `/tpahere` | Asks a player to teleport to you | `/tpahere <player>` |
| `/tpaccept` | Accepts the last request | `/tpaccept` |
| `/tpdeny` | Denies the last request | `/tpdeny` |

## Configuration

After the first start the settings are in `plugins/Tpa/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds until a request expires
request-seconds: 60
# Seconds the teleporting player has to stand still. 0 = at once
wait-seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
