# ServerRules

New players have to accept the rules before they can play.

**[Download ServerRules.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ServerRules-v1.0/ServerRules.jar)** · Category: Staff & Server

## How it works

Write your rules into the config.yml. New players cannot move or build until they used `/rules accept`. Raise the version number in the file after a change, and everybody has to accept them again.

## Installation

1. Put `ServerRules.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/rules` | Shows the rules | `/rules or /rules accept` |

## Configuration

After the first start the settings are in `plugins/ServerRules/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Change these to the rules of your server. Colors work with &.
rules:
  - "Be nice to each other."
  - "Do not cheat."
  - "Do not destroy what others built."
  - "Do not spam or advertise."
# Raise this number after changing the rules, so that everybody has to accept them again
version: 1
# Whether players can only move, break and build after accepting
required: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
