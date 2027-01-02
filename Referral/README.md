# Referral

New players say who invited them, and both get a present.

**[Download Referral.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Referral-v1.0/Referral.jar)** · Category: Economy & Rewards

## How it works

New players use `/referral <player>` once to say who invited them. Both get a present. It only works during the first five hours of playing.

## Installation

1. Put `Referral.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/referral` | Says which player invited you | `/referral <player>` |

## Configuration

After the first start the settings are in `plugins/Referral/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Only players with less playtime than this can still use it
max-minutes: 300
reward-new: "IRON_INGOT 16"
reward-friend: "DIAMOND 2"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
