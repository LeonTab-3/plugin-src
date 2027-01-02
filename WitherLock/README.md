# WitherLock

Withers can only be built where you allow it, so nobody destroys the spawn with one.

**[Download WitherLock.jar](https://github.com/LeonTab-3/plugin-src/releases/download/WitherLock-v1.0/WitherLock.jar)** · Category: Storage & Protection

## How it works

A wither can only be built in the Nether, in the End or deep below the ground. Everywhere else nothing happens, and the player reads why. Choose the worlds and the height in the config.yml.

## Installation

1. Put `WitherLock.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/WitherLock/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Worlds where a wither may be built. Below the height it also works in all other worlds
worlds: [world_nether, world_the_end]
below-height: 0
# Players are told why nothing happens
message: "Build the wither in the Nether or deep under the ground."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
