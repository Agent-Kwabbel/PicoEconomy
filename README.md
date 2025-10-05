# 💰 PicoEconomy

A **lightweight**, **strict**, and **fully-configurable** Minecraft economy plugin designed for simplicity, safety, and performance.  
PicoEconomy is built with **clarity**, **integer-only safety**, and **modular extensibility** in mind — the ideal foundation for any survival or roleplay server.

This plugin is NOT done in any time soon and should never be seriously used, as it has not been tested extensively or has any extensive safety features.
And a lot of (not really planned, but wanted) features are not implemented. Basically, I was oneday tasked to build a simple economy plugin (why not use an already existing one? Idk, but it sounded like a fun task.) and made this relatively quickly. without any need for maximum safety or testing, altough I do want to implement it someday.

---

## Features

- **Simple configuration**
    - All options stored in a single `config.yml`
    - Fully English, no decimals, and strict validation at startup
- **Player economy system**
    - Persistent YAML-based balance storage
    - Safe integer math (no floating point or rounding errors)
- **Transfers**
    - `/pay <player> <amount>` for instant payments
    - Transfer limits, minimum/maximum checks
    - Optional confirmation for large transactions (`/payconfirm`)
    - Configurable offline-player support
- **Admin control**
    - `/eco set|give|take|reset|balance|reload`
    - Full logging for all admin actions and player transfers
- **Leaderboard**
    - `/baltop [page]` — view top balances with caching
    - Toggleable in config for privacy or performance
- **Transaction logging**
    - CSV-based logs stored under `/plugins/PicoEconomy/logs/`
- **Privacy options**
    - Configurable private balances (`balances_private`)
    - Optional exemptions for admins or certain permissions
- **Localization support**
    - All messages are externalized in `messages.yml`
    - Prefix, currency symbol, and format are fully configurable

---

## Commands

| Command | Permission | Description |
|----------|-------------|-------------|
| `/balance [player]` | `picoeconomy.balance` | Shows your or another player’s balance |
| `/pay <player> <amount>` | `picoeconomy.pay` | Transfers money to another player |
| `/payconfirm` | `picoeconomy.pay` | Confirms a large transfer when prompted |
| `/baltop [page]` | `picoeconomy.baltop` | Displays the richest players |
| `/eco <subcommand>` | `picoeconomy.admin` | Admin controls (set, give, take, reset, reload) |

---

## Configuration Overview

```yaml
currency:
  name_singular: "Coin"
  name_plural: "Coins"
  symbol: "⛁"
  decimals: false

starting_balance: 100

limits:
  max_balance: 9000000000000000000
  min_transfer: 1
  max_transfer: 1000000
  warn_transfer_percent: 25

transfers:
  allow_offline: true
  fee:
    enabled: false
    percent: 0.0
    sink_account_uuid: ""

baltop:
  enabled: true
  page_size: 10
  cache_seconds: 30

privacy:
  balances_private: false
  allow_baltop_when_private: false

storage:
  type: yaml
  file: "balances.yml"

logging:
  transactions_csv: true
  csv_rotate_daily: true
  level: "INFO"
```

---

## Roadmap / Future Ideas

- **More docs** on configuration and implementation
- **Extensive testing and safety features** such as fully enforcing limits and idempotency tokens
- **Database backends:** SQLite / MySQL / PostgreSQL support
- **Interest system:** Passive income or periodic taxes
- **Transfer fees implementation**
- **More logging!**
- **More and complexer admin abilities!**
- **Economy API:** Expose a simple API for other plugins
- **Vault support:** Integrate with the Vault economy bridge
- **GUI interfaces:** Balance viewer or transaction history via inventory menus
- **Multi-currency support:** Allow multiple configured currencies
- **Scheduled payments / recurring fees**
- **Advanced fee systems:** Tiered percentages, fixed fees, or sink accounts
- **Better `/baltop` UI:** Paginated chat or hover text
- **Command tab completion and aliases**
- **Configurable date/time formatting**
- **Inactivity purge**

*Disclaimer: I want some of the more important ideas definitely in the future, but there are reasons why some of them are really future ideas and will most likely not implemented for long, if ever.*