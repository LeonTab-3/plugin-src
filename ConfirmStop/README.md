# ConfirmStop

Asks before the server stops or reloads, so nobody does it by accident.

**[Download ConfirmStop.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ConfirmStop-v1.0/ConfirmStop.jar)** · Category: Staff & Server

## How it works

Send the same command again to confirm it. The console is only asked too if you turn it on in the config.yml.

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
# Ask in the console too. Most hosts stop the server by sending "stop" there, so this is off
console: false
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
