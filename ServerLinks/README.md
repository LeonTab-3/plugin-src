# ServerLinks

Shows your Discord, your website and more as links that everybody can click.

**[Download ServerLinks.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ServerLinks-v1.0/ServerLinks.jar)** · Category: Staff & Server

## How it works

Write your links into the config.yml. Players click them in `/links`, and everybody who joins for the first time sees them once.

## Installation

1. Put `ServerLinks.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/links` | Shows all links of the server | `/links` |

## Configuration

After the first start the settings are in `plugins/ServerLinks/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Name and address. Remove what you do not need
links:
  Discord: "https://discord.gg/example"
  Website: "https://example.com"
# Show the links to everybody who joins for the first time
on-first-join: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
