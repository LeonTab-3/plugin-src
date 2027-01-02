# Bank

Keep your diamonds safe in a bank and get interest every day.

**[Download Bank.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Bank-v1.0/Bank.jar)** · Category: Economy & Rewards

## How it works

Pay diamonds in with `/bank deposit` and take them out with `/bank withdraw`, also with `all` instead of a number. Every day you get 2 percent interest, at least one diamond. Diamonds in the bank are safe when you die.

## Installation

1. Put `Bank.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bank` | Shows your account, pays in or takes out | `/bank, /bank deposit <amount\|all> or /bank withdraw <amount\|all>` |

## Configuration

After the first start the settings are in `plugins/Bank/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Percent for every day
interest: 2
# Diamonds above this amount get no interest
interest-limit: 1000
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
