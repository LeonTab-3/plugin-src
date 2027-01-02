# TodoList

A list of things that have to be done on the server. Everybody can take one of them.

**[Download TodoList.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TodoList-v1.0/TodoList.jar)** · Category: Chat & Social

## How it works

"/todo add Build a bridge" writes something on the list, "/todo take 2" tells the others that you do it, "/todo done 2" crosses it out for everybody. Only the author and operators can remove something.

## Installation

1. Put `TodoList.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/todo` | Shows the list or changes it | `/todo, /todo add <text>, /todo take <number>, /todo done <number> or /todo remove <number>` |

## Configuration

After the first start the settings are in `plugins/TodoList/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
max-entries: 50
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
