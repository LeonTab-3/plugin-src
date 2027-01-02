# NameFilter

Players with forbidden words in their name cannot join.

**[Download NameFilter.jar](https://github.com/LeonTab-3/plugin-src/releases/download/NameFilter-v1.0/NameFilter.jar)** · Category: Staff & Server

## How it works

Write the forbidden parts into the config.yml. The plugin also finds them when somebody uses numbers instead of letters, such as `4dmin`. Single players can be allowed anyway.

## Installation

1. Put `NameFilter.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/NameFilter/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Parts of names that are forbidden. Numbers that look like letters count too: "4dmin" is "admin".
words:
  - admin
  - owner
  - moderator
# These players can join anyway
allowed: []
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
