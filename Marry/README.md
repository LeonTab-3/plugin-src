# Marry

Two players can marry and teleport to each other.

**[Download Marry.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Marry-v1.0/Marry.jar)** · Category: Chat & Social

## How it works

`/marry <player>` asks, and the other one says yes with the same command and your name. Partners cannot hurt each other, and `/partner tp` takes you to your partner. `/divorce` ends it.

## Installation

1. Put `Marry.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/marry` | Asks somebody to marry you, or says yes | `/marry <player>` |
| `/divorce` | Ends your marriage | `/divorce` |
| `/partner` | Shows your partner or teleports you to them | `/partner or /partner tp` |

## Configuration

After the first start the settings are in `plugins/Marry/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Partners do not hurt each other
protect-partners: true
# Seconds between two teleports to the partner
teleport-cooldown: 300
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
