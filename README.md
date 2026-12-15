# Nirvana Dealer Expansion — Fabric (1.20.1)

Порт NeoForge-мода `nirvana-dealer-expansion 1.4.1` на Fabric.

## Требования для игры
- Minecraft 1.20.1, Fabric Loader ≥ 0.14.21, Java 17, **Fabric API**
- Мод **Nirvana** (1.2.5 для Fabric 1.20.1) (иначе торговля просто не добавится — мод это переживает)
- Мод нужен и на клиенте, и на сервере

## Сборка
Нужен JDK 25+ (его требует плагин сборки Loom 1.19; сам мод компилируется под Java 21 и работает на ней).

    ./gradlew build        # Linux / macOS
    gradlew.bat build      # Windows

Готовый файл: `build/libs/nirvana-dealer-expansion-fabric-1.20.1-1.4.1+1.20.1.jar`
(второй файл `-sources.jar` в mods класть не нужно).

Без установки JDK: загрузите папку в свой репозиторий GitHub — workflow
`.github/workflows/build.yml` соберёт jar, и его можно скачать из Actions → Artifacts.

## Конфиг
`config/nirvanadealerexpansion.json` (создаётся при первом запуске):

    normalVillagerTrades   true   — добавлять скупку Nirvana-предметов у жителей
    golemReaction          true   — големы злятся после сделки
    golemAngerDurationTicks 600   — длительность гнева (20..12000)

## Что изменилось относительно NeoForge-версии
| NeoForge | Fabric |
|---|---|
| DeferredRegister профессии | Registry.register |
| ModConfigSpec (toml) | JSON-конфиг (Gson) |
| Entity#getPersistentData() | поле в жителе через миксин (сохраняется в NBT) |
| EntityTickEvent.Post | миксин в Villager#tick |
| TradeWithVillagerEvent | миксин в AbstractVillager#notifyTrade |
| PlayerInteractEvent.EntityInteract | UseEntityCallback |

Состояние ротации торговли у уже существующих жителей не переносится из
NeoForge-мира: оно пересчитается при первой проверке.
