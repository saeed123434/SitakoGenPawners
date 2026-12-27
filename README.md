# SitakoGenPawners

> Advanced Generator & Custom Mob Spawner suite for Paper 1.20.1 with fuel, upgrades, trust, limits, and economy integration.

**Version:** `${project.version}` · **Platform:** `Paper 1.20+` · **Java:** `17+` · **Source Files:** `57 main / 1 test`

---

## How It Works

Combines tiered resource Generators and upgraded custom Mob Spawners into a unified progression engine. Players forge, upgrade, fuel, and share generators/spawners via `/generators`, `/genforge`, `/gentrust`, `/genfuel`, and `/spawnerforge`, while admins balance limits and dynamic drop prices via `/genlimit` and `/geneconomy`.

## Key Features

- Tiered item Generators and custom Mob Spawners with holographic status & upgrade GUIs.
- Fuel mechanics (`/genfuel`), per-rank placement limits (`/genlimit`), and plot/player trust (`/gentrust`).
- Dynamic economy pricing (`/geneconomy`) and visual forge editors (`/genforge`, `/spawnerforge`).

## Commands

| Command | Usage | Description |
| :--- | :--- | :--- |
| `/generators` | `/generators [subcommand]` | Opens the Master Generator Control Center GUI (OP-Only) |
| `/genforge` | `/genforge` | Opens the 54-slot Generator Forge creator GUI (OP-Only) |
| `/gensetting` | `/gensetting` | Opens the 2-page Generator Settings & Price Manager GUI (OP-Only) |
| `/geneconomy` | `/geneconomy [gui|info|get|set|reload|reset] [args]` | Administrative management for item sell prices and economy (OP-Only) |
| `/genhelp` | `/genhelp` | Directly opens the interactive tutorial guide GUI (OP-Only) |
| `/givegenerator` | `/givegenerator <player|create|save|remove> [args]` | Preset generator management and distribution (OP/Console/Store) |
| `/gentrust` | `/gentrust <add|remove|list> [player]` | Trusts or untrusts players to access your placed generators and vacuum chests |
| `/genlimit` | `/genlimit <add|set|get|reset> <player> [amount]` | Manages generator placement limits for players (OP-Only) |
| `/genfuel` | `/genfuel` | Generator fuel and battery energy administration (OP-Only) |
| `/spawnerforge` | `/spawnerforge` | Opens the Mob Spawner Forge creator GUI (OP-Only) |
| `/givespawner` | `/givespawner <player> <mob|preset> [interval] [mobs] [stack]` | Gives custom mob spawner item to a player (OP/Console/Store) |

## Permissions

| Permission Node | Default | Description |
| :--- | :---: | :--- |
| `sitakogenpawners.admin` | `op` | Allows administrative access to SitakoGenPawners systems |
| `sitakogenpawners.use` | `true` | Allows players to use and trust generators |
| `sitakogenpawners.autosell` | `op` | Allows player or rank to use the generator auto-sell feature in PERMISSION mode |
| `genpawners.admin` | `op` | Legacy permission alias for admin |
| `genpawners.use` | `true` | Legacy permission alias for use |
| `genpawners.autosell` | `op` | Legacy permission alias for autosell |
| `beacongenerators.admin` | `op` | Legacy permission alias for admin |
| `beacongenerators.use` | `true` | Legacy permission alias for use |
| `beacongenerators.autosell` | `op` | Legacy permission alias for autosell |

## Configuration & Integrations

- Vault API
- Optional integrations: `Vault`, `SitakoShop`
- `config.yml` sections: `hologram`, `upgrade`, `autosell`, `limits`, `protection`, `presets`, `mining`, `particles`, `fuel`, `rendering`, `gui`, `persistence`

## Build & Installation

```bash
mvn clean package
```

1. Copy the compiled JAR from `target/` into your server's `plugins/` folder.
2. Restart the server to generate default configuration files.

---

*Part of the **TakoMC / Sitako** custom Minecraft plugin suite.*
