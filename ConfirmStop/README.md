# ConfirmStop

Asks before the server stops or reloads, so nobody does it by accident.

**[Download ConfirmStop.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ConfirmStop-v1.0/ConfirmStop.jar)** · Category: Staff & Server

## How it works

Send the same command again to confirm it. It works for players and also in the console. Panels that stop the server on their own do it in another way on most hosts, but if yours sends "stop", take that word out of the list.

## Installation

1. Put `ConfirmStop.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/ConfirmStop/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds: 10
# These commands have to be sent twice
commands: [stop, restart, reload, rl, op, deop, ban-ip, whitelist]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
