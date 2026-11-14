# ПОЛНЫЙ ДАМП КОНТЕКСТА ПРОЕКТА "MY VISUALS" (FABRIC 1.21.11)
> **Дата формирования дампа:** 13 ноября 2026 г.  
> **Назначение файла:** Передайте этот файл ассистенту в начале нового диалога, чтобы мгновенно восстановить 100% контекста проекта и продолжить работу без повторных объяснений.

---

## 📌 ИНСТРУКЦИЯ ДЛЯ ИИ-АССИСТЕНТА
При получении этого файла ты обязан:
1. Ознакомиться со всеми разделами ниже и считать проект активным в директории `C:\Users\Admin\Desktop\My Visuals`.
2. Не переспрашивать у пользователя уже решенные вопросы.
3. Сохранять единый стиль: темный **Glassmorphism / VisionOS** (ReGlass), сглаживание шрифтов 2x HiDPI, русский язык, строгая оптимизация под сервер **FunTime (mc.funtime.su)**.
4. Ни в коем случае **не использовать** словосочетание "Liquid Glass" (оно было удалено по требованию пользователя).
5. При сборке использовать команду `.\gradlew.bat build` с `BypassSandbox: true` и копировать готовый jar в `run\mods\my-visuals-1.0.0.jar`.

---

## 🛠 1. ТЕХНИЧЕСКИЙ СТЕК И ОКРУЖЕНИЕ
- **Игра:** Minecraft 1.21.11
- **Загрузчик модов:** Fabric Loader (Fabric API, Fabric Loom 1.14.10)
- **Java:** JDK 21 (Eclipse Adoptium)
- **ОС:** Windows
- **Директория проекта:** `C:\Users\Admin\Desktop\My Visuals`
- **Выходной jar:** `build\libs\my-visuals-1.0.0.jar`
- **Рабочий мод для клиента:** `run\mods\my-visuals-1.0.0.jar`
- **Шрифт:** Встроенный кастомный TTF `Golos Text` (`/assets/myvisuals/font/GolosText.ttf`), отрендеренный через HiDPI 2x атлас.
- **Дизайн:** VisionOS / ReGlass Glassmorphism (акриловое стекло, неоновые обводки, мягкие размытия, скругления).

---

## 📜 2. ХРОНОЛОГИЯ ЗАПРОСОВ ПОЛЬЗОВАТЕЛЯ И ИХ РЕШЕНИЕ

1. **AutoClicker -> TapeMouse, удаление NoFall, добавление TargetHUD:**
   - Модуль AutoClicker переименован в `TapeMouse`.
   - Модуль NoFall полностью удален из проекта.
   - Создан `TargetHUD`: показывает никнейм цели, полоску здоровья с плавной анимацией и точное числовое значение HP в виде цифр (например, `19hp`).
2. **Переименование категории:**
   - Категория `COMBAT` («Бой») переименована в `PVE`.
3. **Безопасный PVE TapeMouse:**
   - Настроен так, чтобы не работать как TriggerBot — атаковать только мобов и никогда не наводиться на игроков.
4. **Waypoints (Путевые точки):**
   - Отдельное кастомное меню GUI (`WaypointScreen.java`).
   - Поля ввода: только **Название**, **X** и **Z** (координата Y намеренно исключена по требованию пользователя).
   - 3D-метки в мире с дистанцией.
5. **ItemSwap (Свап предметов под FunTime):**
   - Быстрый свап предметов в левую руку (offhand) с открытием инвентаря на 1–3 тика (слайдер) для безопасного обхода античита FunTime.
   - Режимы: `Сфера-Тотем`, `Тотем-Тотем`, `Сфера-Сфера`.
6. **Шрифт Golos Text:**
   - Интегрирован шрифт `Golos Text` с 2x сглаживанием и глифами regular, bold, title, small.
7. **Удаление «Liquid Glass»:**
   - Все упоминания «Liquid Glass» вычищены из кода, названий методов, конфигов и рендерера. Метод переименован в `drawGlassPanel`.
8. **Виджеты HUD по скриншотам пользователя:**
   - **TargetHUD (Скриншот 1):** аватар цели, ник, бейдж доната (`[Герцог]`), полоска HP, цифры `19hp`, снизу отдельная карточка экипировки цели (оружие, вторая рука, броня).
   - **Potions (Скриншот 2):** шапка с иконкой `♨` («Potions»), разделитель, индикаторы эффектов, иконки, названия с уровнями, пиллы с длительностью (`3s`, `1m4s`).
   - **Keybinds (Скриншот 3):** шапка с иконкой `⌨` («Keybinds»), разделитель, список модулей на биндах (выключенные приглушены серым, включенные — яркие).
   - Все виджеты интерактивно перетаскиваются мышью при открытом чате (`T` или `/`).
9. **Цветовые темы:**
   - `Фиолетовая` (по скриншотам пользователя)
   - `Черная` (глубокий матовый OLED `#08080C` с платиновыми акцентами)
   - `Белая` (фарфоровый светлый `#F3F5FA` с четким контрастным темным текстом `#0F172A`)
   - `Неон`, `Радуга`, `Изумруд`, `Коралл`
10. **Полная адаптация под FunTime (2026):**
    - **Донат-ранги TargetHUD:** официальная иерархия FunTime:
      1. `Герцог` — бордово-розовый `#FFA8A8` / bg `0xD83D2529` *(как на скриншоте 1)*
      2. `Князь` — насыщенный зеленый `#2ED573`
      3. `Принц` — маджента / розовый `#FF70A6`
      4. `Титан` — холодный бирюзовый `#00E5FF`
      5. `Элита` — золотой `#FFD700`
      6. `Глава` — оранжевый `#FFA502`
      7. `Сквид` — цвет морской волны `#00D2D3`
      8. `Аспид` — токсично-зеленый `#05C46B`
      9. `Герой` — фиолетовый `#B388FF`
      10. `Страж` — стальной серо-синий `#54A0FF`
      11. `Барон` — синий `#1E90FF`
      - Дополнительно: `YouTube / Media`, `Admin`, `Модер`, `Хелпер`, `Игрок`.
    - **Отображение Offhand в TargetHUD:** в полоску экипировки под целью добавлен 5-й и 6-й слоты: Оружие, Вторая рука (Тотем / Сфера), Шлем, Нагрудник, Поножи, Ботинки. Теперь сразу видно, что противник держит в левой руке.
    - **Актуальные Сферы и Талисманы в ItemSwap (2026):**
      - *Старые сферы (Аполлон, Гефест) полностью удалены.*
      - *Сферы FunTime:* `Крушитель`, `Каратель`, `Сфера Эрида` (Эриды), `Сфера Икара`, `Сфера Гидры`, `Сфера Ареса`, `Сфера Бестии`, `Сфера Хаоса`, `Сфера Сатиры`.
      - *Талисманы FunTime:* `Талисман Мрака`, `Талисман Вихря`, `Талисман Тирана`, `Талисман Ярости`, `Талисман Раздора`, `Талисман Демона`.
      - *Настройка «Предпочтение»:* позволяет выбрать приоритетный предмет (например, только Крушитель или Сфера Ареса) с умным фоллбеком на любую другую сферу/талик при отсутствии.
    - **TapeMouse (PVE автоклик):**
      - Сам нажимает ЛКМ при наведении на мобов (не требует зажатия кнопок).
      - **100% блокировка ударов по игрокам:** если в прицеле игрок (`PlayerEntity`), клик и атака моментально блокируются.
      - Настройка «По кулдауну» для 100% шкалы удара меча/топора или свободный CPS слайдером.
11. **Бекапы:**
    - Создана полная резервная копия в zip-архивах на рабочем столе и в папке проекта.
12. **Исправление ошибок запуска клиента (14 ноября 2026):**
    - **KeyBinding Category:** Устранено повторное создание категории `KeyBinding.Category.create(...)` в `MyVisualsClient.java`, вызывавшее краш `Category 'myvisuals:main' is already registered`.
    - **Шрифтовой атлас (CustomFont):** Загрузка текстуры шрифта `NativeImageBackedTexture` вынесена из ранней стадии инициализации клиента в отложенную загрузку при рендере, что устранило исключение `Can't getDevice() before it was initialized`.
    - Клиент и мод успешно пересобраны и синхронизированы в `run\mods\my-visuals-1.0.0.jar`.
13. **Модульный 2D и 3D рендеринг на будущее (14 ноября 2026):**
    - **Render2D (`com.myvisuals.render.Render2D`):** сглаженные антиалиасинг фигуры (скругленные прямоугольники, круги, арки, пироги, треугольники), градиенты, тени (drop shadows), неоновые свечения (glow), ножницы / маскирование (`pushScissor` / `popScissor`) и цветовая математика.
    - **Render3D (`com.myvisuals.render.Render3D`):** полноценный 3D мир (Box ESP, Block ESP, Entity ESP, трейсеры Tracers, 3D окружности, цилиндры, лучи маяков Beacon Beams, 3D Billboard текст) и проекция 3D -> 2D (World-to-Screen) с дистанцией и стрелками за экраном.
    - **Интеграция:** подключен к `WorldRenderEvents.AFTER_ENTITIES` с подпиской `Render3D.register(...)`. В модуль `Waypoints` добавлена опция «3D Маяки» с отображением 3D бокса и луча в небо.

---

## 📂 3. КЛЮЧЕВЫЕ ФАЙЛЫ ПРОЕКТА И ИХ РОЛИ

### 🎬 GIF-подсистема (Анимированные GIF на экране / HUD):
- `src/main/java/com/myvisuals/gif/GifFrame.java` — отдельный кадр с NativeImageBackedTexture, авто-загрузкой на GPU и задержкой.
- `src/main/java/com/myvisuals/gif/GifAnimation.java` — контроллер проигрывания анимации с поддержкой скорости, зацикливания, масштаба и альфы.
- `src/main/java/com/myvisuals/gif/GifDecoder.java` — встроенный декодер .gif файлов на базе стандартного javax.imageio без внешних библиотек.
- `src/main/java/com/myvisuals/gif/GifGenerator.java` — генератор 6 встроенных процедурных анимированных пресетов (Cyber Orb, Cat Jam, Pixel Heart, Sonic Waves, Magic Star, Retro Flame).
- `src/main/java/com/myvisuals/gif/GifManager.java` — управление библиотекой, автосканирование `config/myvisuals/gifs/`, сохранение выбора в `config/myvisuals_gif.json`, поиск и открытие папки в проводнике.
- `src/main/java/com/myvisuals/gui/GifScreen.java` — интерактивный экран поиска и выбора GIF в стиле VisionOS (живое превью, поиск по названию, выбор, кнопка открытия папки).
- `src/main/java/com/myvisuals/modules/GifOverlay.java` — модуль HUD с настройками размера (Масштаб), прозрачности (Прозрачность), скорости (Скорость), неонового ореола (Свечение) и стеклянной подложки (Фон).

### 🎨 Движки рендеринга (2D / 3D):
- `src/main/java/com/myvisuals/render/Render2D.java` — универсальный 2D движок: сглаживание, примитивы, градиенты, тени, круги, арки, маскирование (Scissor).
- `src/main/java/com/myvisuals/render/Render3D.java` — универсальный 3D движок: Box/Block/Entity ESP, Tracers, Beacon Beams, 3D Billboard текст, World-to-Screen проекция.

### 🖥 GUI и Рендеринг:
- `src/main/java/com/myvisuals/gui/HudOverlay.java` — главный оверлей: рендеринг TargetHUD, Potions, Keybinds, Watermark, ArrayList, Waypoints, GifOverlay.
- `src/main/java/com/myvisuals/gui/HudPositionManager.java` — сохранение и перетаскивание позиций виджетов (включая GIF) в `config/myvisuals_hud.json`.
- `src/main/java/com/myvisuals/gui/CustomFont.java` — движок шрифта Golos Text с 2x HiDPI сглаживанием и векторными значками (`♨`, `⌨`).
- `src/main/java/com/myvisuals/gui/GlassRenderer.java` — примитивы отрисовки стекла, карточек, пиллов и градиентов без сторонних библиотек.
- `src/main/java/com/myvisuals/gui/ReGlassBridge.java` — интеграция с шейдерами размытия и стекла.
- `src/main/java/com/myvisuals/gui/Theme.java` — 7 тем оформления (PURPLE, BLACK, WHITE, CYAN, RAINBOW, EMERALD, CORAL).
- `src/main/java/com/myvisuals/gui/MenuScreen.java` — главное GUI меню мода (вызывается на `Right Shift`) с кнопкой `[ 🎬 Гифки ]`.
- `src/main/java/com/myvisuals/gui/WaypointScreen.java` — отдельный экран управления путевыми точками (Название, X, Z).

### ⚙ Модули:
- `src/main/java/com/myvisuals/modules/GifOverlay.java` — оверлей анимированных GIF на экране с перетаскиванием в чате.
- `src/main/java/com/myvisuals/modules/TargetHUD.java` — виджет текущей цели с настройками темы, брони, доната, дистанции.
- `src/main/java/com/myvisuals/modules/ItemSwap.java` — автосвап тотема, сфер и талисманов FunTime с открытием инвентаря на 1–3 тика.
- `src/main/java/com/myvisuals/modules/TapeMouse.java` — PVE автоатака по мобам с блокировкой ударов по игрокам.
- `src/main/java/com/myvisuals/modules/Potions.java` — виджет активных эффектов зелий.
- `src/main/java/com/myvisuals/modules/Keybinds.java` — виджет активных горячих клавиш.
- `src/main/java/com/myvisuals/modules/Watermark.java` — ватермарка с автоопределением сервера FunTime, пинга, FPS и времени.
- `src/main/java/com/myvisuals/modules/ActiveModules.java` — список активных модулей (ArrayList).
- `src/main/java/com/myvisuals/modules/Waypoints.java` — путевые точки с поддержкой 3D маяков (Render3D).

### 🧩 Миксины и Ядро:
- `src/main/java/com/myvisuals/MyVisualsClient.java` — точка входа клиента (`ClientModInitializer`), регистрация модулей, шрифтов, GifManager, Render3D и горячих клавиш.
- `src/main/java/com/myvisuals/mixin/MinecraftClientAccessor.java` — аксессор к `doAttack()` и `doItemUse()`.
- `src/main/java/com/myvisuals/mixin/KeyboardMixin.java` — глобальный перехват нажатий клавиш для биндов и меню.
- `src/main/java/com/myvisuals/mixin/ChatScreenMixin.java` — перехват кликов мыши в чате для перетаскивания и сброса виджетов HUD.

---

## 🚀 4. КОМАНДЫ ДЛЯ СБОРКИ И ПРОВЕРКИ
В терминале PowerShell в папке `C:\Users\Admin\Desktop\My Visuals`:

```powershell
# Сборка мода через Gradle:
.\gradlew.bat build

# Копирование в тестовую папку запуска:
Copy-Item -Path "build\libs\my-visuals-1.0.0.jar" -Destination "run\mods\my-visuals-1.0.0.jar" -Force
Remove-Item -Path "run\.fabric\processedMods\my-visuals*.jar" -Force -ErrorAction SilentlyContinue
```

---
*Конец файла дампа контекста.*
