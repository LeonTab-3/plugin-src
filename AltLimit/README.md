# AltLimit

Limits how many accounts can join from the same internet connection.

**[Download AltLimit.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AltLimit-v1.0/AltLimit.jar)** · Category: Staff & Server

## How it works

The plugin remembers which accounts came from the same connection and refuses further ones. It only saves a fingerprint of the address, never the address itself. Brothers and sisters often share a connection, so do not set the limit too low.

## Installation

1. Put `AltLimit.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/alts` | Shows the other accounts of a player | `/alts <player>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `altlimit.see` | See the other accounts of players | op |

## Configuration

After the first start the settings are in `plugins/AltLimit/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Accounts that can use the same connection. Brothers and sisters often share one.
max-accounts: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
