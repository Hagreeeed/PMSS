# Light Exposure Tracker — ЛР7

Мініпроєкт: усі модулі ЛР1–ЛР6 зібрані в одну систему моніторингу освітленості робочого місця.

Гілка `lab7-smart-system`, зроблена на основі ЛР6. Пакет `com.example.lab7`, minSdk 31, версія 1.1.
Відкриваю цю папку в Android Studio і запускаю конфігурацію `app` (варіант `debug`) на емуляторі.

## Як працює система

Кожні 50 мс:

1. Беру останнє значення датчика світла (ЛР1) і пропускаю через медіанний фільтр на 9 значень.
2. Відфільтроване значення йде у вікно з 20 точок для моделі TFLite (ЛР6).
3. Стан вважається критичним, якщо:
   - освітленість нижче порога ON і тримається так заданий час (норма від порога OFF, між ними стан не змінюється);
   - або модель 3 рази поспіль бачить «різке затемнення» з потрібною впевненістю, і світло при цьому нижче 70 % від максимуму у вікні.
4. У критичному стані в режимі «Авто» вмикається лампа і вібрація (ЛР4), а на Mock BLE-хаб іде `LAMP:ON` (ЛР2).
5. Кожні 2 с (0,5 с, коли освітленість змінюється) запис іде в Room (ЛР5). Події пишуться окремо.
6. Невідправлені записи йдуть на REST-хаб (ЛР3). Запис позначається `synced` тільки після того, як сервер повернув той самий `sampleId`.
   Без мережі записи чекають у Room і досилаються одразу після її появи.

### Налаштування

Пороги змінюються на екрані «Налаштування» (шестерня у верхній панелі або чіп з порогами на панелі).
Зберігаються в DataStore і застосовуються одразу, без перезапуску.

| Параметр | За замовчуванням | Допустимо |
|---|---|---|
| Увімкнути лампу нижче | 300 лк | 10–10 000 лк |
| Вимкнути лампу від | 350 лк | 20–20 000 лк, щонайменше на 10 лк більше за ON |
| Час підтвердження | 1 с | 0,2–10 с |
| Мінімальна впевненість AI | 80 % | 50–99 % (ціле) |
| Утримання після затемнення | 10 с | 1–120 с |
| Інтервал синхронізації | 5 с | 2–300 с |
| AI-детектор, вібрація при тривозі | увімкнено | перемикачі |

У полях можна набрати лише цифри, крапку і кому, максимум 8 символів. Значення перевіряється під час набору:
порожнє поле, «1e5», «NaN», «1..2», зайві знаки після коми і значення поза діапазоном підсвічуються з поясненням,
а кнопка «Зберегти» вимкнена. Ті самі перевірки повторює use case перед записом і репозиторій при читанні,
тож пошкоджене сховище дає стандартні значення, а не падіння.

Smart-правила («якщо метрика > / < поріг, то дія») налаштовуються на вкладці «Правила». Поріг перевіряється
за межами метрики (освітленість 0–100 000 лк, прискорення −40…40 м/с²), дублікати й понад 20 правил не додаються.

### Помилки

Помилки показуються в Snackbar. Зрозумілі ситуації описано прямо («Немає зв'язку з сервером», «Хмара недоступна:
записи чекають у черзі»). Технічні, наприклад зламаний JSON від хаба чи помилка БД, показуються як «Щось пішло не так».
Сам виняток зі stacktrace пишеться в Logcat (теги `LightSystem`, `LightUi`, `LightCrash`), але тільки в debug-збірці.

## Структура

```
core/logging/        AppLogger: AndroidLogger (debug) і SilentLogger (release)
di/                  модулі Koin: app, data, domain, presentation
                     buildTypeModule лежить окремо в src/debug і src/release
domain/
  model/             моделі та enum-и (Reading, SmartRule, AlertSettings, SystemState, ble/...)
  repository/        інтерфейси репозиторіїв
  device/            інтерфейси датчиків, моделі, мережі, актуатора, BLE-хаба
  engine/            MedianFilter, DecisionEngine, RuleEngine, SpikeMonitor, LightWindow
  system/            SmartSystem (інтерфейс) і SmartPipeline
  validation/        перевірка налаштувань і порогів правил
  usecase/           system, history, rules, settings, hub
  error/             ConnectionException, ServerUnavailableException
data/
  local/             Room (entity, dao, db) і ключі DataStore
  remote/            Retrofit: api, dto, обгортка мережевих помилок
  mapper/            Entity ↔ domain ↔ DTO
  repository/        реалізації репозиторіїв
  device/            SensorManager, TFLite, ConnectivityManager, вібрація і ліхтарик
  ble/               Mock BLE-хаб
presentation/
  mvi/               MviViewModel<State, Action, Event>
  navigation/        AppRoot, верхня і нижня панелі
  theme/             кольори, шрифти, форми
  common/            спільні компоненти, форматування, тексти помилок, дані для Preview
  <екран>/           XContract.kt, XViewModel.kt, XScreen.kt (Route + Screen + Preview)
    components/      один компонент — один файл, у кожному свій @Preview
```

Екрани: dashboard, history, rules, connection, sensors, settings.
ViewModel звертаються тільки до use case-ів, use case-и — до інтерфейсів domain, реалізації з data підставляє Koin.

Activity тільки передає `onStart` / `onStop` у `SmartSystem`. Коли застосунок у фоні, датчики, модель, запис
і опитування зупиняються. Поворот екрана роботу не перериває.

## Запуск хаба

```
python demo-hub/server.py
adb reverse tcp:8787 tcp:8787
```

Консоль хаба: http://127.0.0.1:8787/. Там видно отримані записи й кнопки для режиму «Хаб».
Адресу хаба можна змінити в `local.properties` (`hub.url=...`, для release `hub.release.url=...`).

## Debug і release

| | debug | release |
|---|---|---|
| applicationId | `com.example.lab7.debug` | `com.example.lab7` |
| Назва | Light Tracker Debug | Light Tracker |
| Логи | Logcat, помилки зі stacktrace, HTTP-лог | вимкнено |
| Cleartext до localhost | дозволено network_security_config | за замовчуванням Android |
| R8 / стиснення ресурсів | ні | так |
| LeakCanary | так | ні |

Release підписується ключем з `keystore.properties`:

```
storeFile=signing/lab7-release.jks
storePassword=...
keyAlias=lab7
keyPassword=...
```

Ключ і файл з паролями в git не потрапляють. Ключ створюю так:

```
keytool -genkeypair -keystore signing/lab7-release.jks -alias lab7 -keyalg RSA -keysize 2048 -validity 10000
```

## Збірка і тести

```
gradlew.bat :app:assembleDebug :app:testDebugUnitTest
gradlew.bat :app:koverHtmlReportDebug :app:koverVerifyDebug
gradlew.bat :app:bundleRelease
python -m unittest discover -s demo-hub
```

Kover рахує покриття для domain, data і ViewModel. Composable-функції, тема, DI, Android-адаптери
й згенерований Room-код виключено. `koverVerifyDebug` падає, якщо покриття рядків нижче 80 %.
Підписаний бандл лежить у `app/build/outputs/bundle/release/app-release.aab`.

## Як перевіряв

- Критичний стан: Virtual Sensors → Light, 600 → 150 лк. Лампа ON, `LAMP:ON` у терміналі BLE, подія в Room і на хабі.
- Свої пороги: ON 700 / OFF 800 лк → при 600 лк лампа вмикається одразу після збереження.
- Хибне спрацювання: викид до 20 лк на 0,15 с поглинається фільтром, на панелі росте лічильник викидів.
- Втрата зв'язку: `adb shell svc wifi disable` і `svc data disable`. Хмара OFFLINE, Pending росте, після `enable` записи досилаються.
- Правила: `adb emu sensor set acceleration 12:0:5` → вібрація; `light 8000` → `ALERT` на BLE-хаб.
- Зламаний JSON від хаба в режимі «Хаб» → Snackbar «Щось пішло не так», у Logcat `JsonParseException` зі stacktrace.
