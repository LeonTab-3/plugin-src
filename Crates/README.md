# Crates

Crates that players open with keys to win random prizes.

**[Download Crates.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Crates-v1.0/Crates.jar)** · Category: Economy & Rewards

## How it works

Use `/crate set <crate>` and click a chest to turn it into a crate. Give keys with `/crate key <player> <crate>`. Players click the crate with a key and win something by chance. Prizes with a bigger weight come more often.

## Installation

1. Put `Crates.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/crate` | Gives keys, or turns the next chest you click into a crate or back | `/crate key <player> <crate> [amount] or /crate set <crate> or /crate remove` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `crates.manage` | Place crates and give keys | op |

## Configuration

After the first start the settings are in `plugins/Crates/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Every crate has a name and prizes. Every prize is: item, amount, weight.
# A prize with weight 20 comes twice as often as one with weight 10.
crates:
  common:
    - IRON_INGOT 16 40
    - GOLD_INGOT 8 30
    - EXPERIENCE_BOTTLE 16 20
    - DIAMOND 2 10
  rare:
    - DIAMOND 5 40
    - GOLDEN_APPLE 4 30
    - NETHERITE_SCRAP 2 20
    - ENCHANTED_GOLDEN_APPLE 1 8
    - ELYTRA 1 2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
