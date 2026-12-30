# Loans

Borrow diamonds from the server and pay them back with interest before the time is over.

**[Download Loans.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Loans-v1.0/Loans.jar)** · Category: Economy & Rewards

## How it works

You can only have one loan at a time. When the days are over, the server takes the diamonds that you carry until the loan is paid.

## Installation

1. Put `Loans.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/loan` | Shows your loan, takes one or pays it back | `/loan, /loan <diamonds> or /loan pay [diamonds]` |

## Configuration

After the first start the settings are in `plugins/Loans/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
max-diamonds: 32
# Percent on top of what you borrow
interest: 20
days: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
