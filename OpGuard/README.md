# OpGuard

Only names on a list can be operator. Everybody else loses it at once.

**[Download OpGuard.jar](https://github.com/LeonTab-3/plugin-src/releases/download/OpGuard-v1.0/OpGuard.jar)** · Category: Staff & Server

## How it works

Write the names of your operators into the config.yml and set `enabled: true`. Everybody else who gets operator rights loses them at once. Nobody can add a name in the game, only in the file.

## Installation

1. Put `OpGuard.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/opguard` | Shows who can be operator | `/opguard` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `opguard.see` | See the list | op |

## Configuration

After the first start the settings are in `plugins/OpGuard/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Without this nothing is checked
enabled: false
# Only these players can be operator. The list can only be changed here, so nobody can add themselves in the game.
operators:
  - LeonTabasco
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
