# SlotMachine

A slot machine in a menu. Three equal pictures win diamonds.

**[Download SlotMachine.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SlotMachine-v1.0/SlotMachine.jar)** · Category: Economy & Rewards

## How it works

One round costs one diamond. Two equal pictures give nothing, three equal ones win. On average players get back about 60 percent of what they pay.

## Installation

1. Put `SlotMachine.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/slotmachine` | Opens the slot machine | `/slotmachine` |

## Configuration

After the first start the settings are in `plugins/SlotMachine/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Diamonds for one round
price: 1
# Diamonds for three equal pictures. The rarest is the last.
prizes: [3, 6, 15, 50]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
