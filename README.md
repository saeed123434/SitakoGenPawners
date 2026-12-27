<div dir="rtl">

# SitakoGenPawners 🇮🇷

> پلاگین جامع ژنراتور و اسپاونرهای سفارشی برای Paper 1.20.1 با سیستم سوخت، ارتقا، محدودیت رنک، تراست و اقتصاد پویا

**نسخه:** `${project.version}` · **پلتفرم:** `Paper 1.20+` · **جاوا:** `17+` · **فایل‌های سورس:** `57 اصلی / 1 تست`

---

## نحوه کارکرد پلاگین

ژنراتورهای تولید منابع و اسپاونرهای پیشرفته ماب را در یک سیستم یکپارچه ترکیب می‌کند. بازیکنان می‌توانند از طریق `/generators`, `/genforge`, `/gentrust`, `/genfuel` و `/spawnerforge` ژنراتورها را ارتقا دهند، سوخت‌رسانی کنند و با دوستان خود به اشتراک بگذارند.

## ویژگی‌های کلیدی

- ژنراتورهای سطح‌بندی‌شده و اسپاونرهای اختصاصی همراه با هولوگرام و منوی ارتقا.
- سیستم سوخت (`/genfuel`)، سقف تعداد بر اساس رنک (`/genlimit`) و اشتراک‌گذاری (`/gentrust`).
- مدیریت قیمت‌های اقتصاد (`/geneconomy`) و ویرایشگر درون‌گیم (`/genforge`, `/spawnerforge`).

## دستورات (Commands)

| دستور | نحوه استفاده | توضیح |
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

## دسترسی‌ها (Permissions)

| نود دسترسی | پیش‌فرض | توضیح |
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

## تنظیمات و پیش‌نیازها

- اتصال به **Vault API**
- ادغام‌های اختیاری: `Vault`، `SitakoShop`
- بخش‌های `config.yml`: `hologram`، `upgrade`، `autosell`، `limits`، `protection`، `presets`، `mining`، `particles`، `fuel`، `rendering`، `gui`، `persistence`

## بیلد و نصب (Build & Install)

</div>

```bash
mvn clean package
```

<div dir="rtl">

1. فایل `.jar` ساخته‌شده را از پوشه `target/` به پوشه `plugins/` سرور خود منتقل کنید.
2. سرور را ری‌استارت کنید تا فایل‌های تنظیمات پیش‌فرض ساخته شوند.

---

ساخته‌شده با ❤️ توسط **saeed1234** 🇮🇷 — توسعه‌دهنده پلاگین‌های اختصاصی ماینکرفت (**TakoMC / Sitako**)

</div>
