# CoolCinema 📽️

Android-приложение - каталог фильмов и сериалов с поиском, коллекциями, историей и отслеживанием просмотренного.  
Данные - [Kinopoisk Unofficial API](https://kinopoiskapiunofficial.tech/).

## 📱 Скриншоты

| Главная | Поиск | Детали | Профиль |
|---|---|---|---|
| ![Главная](screenshots/home.png) | ![Поиск](screenshots/search.png) | ![Детали](screenshots/details.png) | ![Профиль](screenshots/profile.png) |

| Настройки поиска | Коллекции | Сезоны | Онбординг |
|---|---|---|---|
| ![Настройки](screenshots/search_settings.png) | ![Коллекции](screenshots/collections.png) | ![Сезоны](screenshots/staff_details.png) | ![Онбординг](screenshots/onboarding.png) |

## ✨ Функциональность

- **Главная** - Топ-250, Премьеры, Популярные фильмы/сериалы, динамические подборки "жанр + страна"
- **Поиск** - по названию + фильтры (страна, жанр, год, рейтинг, тип, сортировка)
- **Детали** - постер, рейтинг, описание, актёры, съёмочная группа, галерея, похожие, сезоны и серии
- **Коллекции** - Любимые, Хочу посмотреть, Просмотренные + пользовательские
- **Профиль** - просмотренные, коллекции, история
- **Просмотрено** - градиент + иконка на постере во всех списках
- **История** - автоматически сохраняется при открытии фильма
- **Онбординг** - 3 слайда при первом запуске

## 🏗 Архитектура

MVVM + Repository + UDF (StateFlow + onAction).  
Room для коллекций, истории, просмотренных.  
Hilt для DI.

```
┌────────────────────────────────────┐
│  UI (Fragment → ViewModel → Flow)  │
└──────────────────┬─────────────────┘
                   │
┌──────────────────▼─────────────────┐
│         Repository Layer           │
└──────────┬─────────────┬───────────┘
           │             │
┌──────────▼────┐  ┌─────▼──────────┐
│ Retrofit +    │  │ Room (Flow)    │
│ Moshi (API)   │  │ MovieEntity... │
└───────────────┘  └────────────────┘
```

## 🛠 Стек

| Слой | Технологии |
|---|---|
| Язык | Kotlin 2.2.21 |
| UI | XML + ViewBinding, Material 3, Navigation Component |
| Архитектура | MVVM + UDF (StateFlow, onAction) |
| Сеть | Retrofit 2 + Moshi + OkHttp |
| БД | Room (Flow) |
| DI | Hilt |
| Асинхронность | Coroutines + Flow |
| Настройки | DataStore (Preferences) |
| Картинки | Glide |
| API | Kinopoisk Unofficial |

## 🚀 Запуск

1. Клонировать:
   ```bash
   git clone https://github.com/USERNAME/CoolCinema.git
   cd CoolCinema
   ```

2. Получить бесплатный API-ключ на [kinopoiskapiunofficial.tech](https://kinopoiskapiunofficial.tech/) (регистрация -> Email -> ключ придет на почту).

3. Создать `local.properties` в корне проекта (рядом с `settings.gradle.kts`). Если файла нет — создать:
   ```properties
   sdk.dir=/путь/к/Android/sdk
   KINOPOISK_API_KEY=твой_ключ
   ```
   ⚠️ **Без `KINOPOISK_API_KEY` приложение соберется, но запросы к API будут падать с 401.**

4. Собрать и запустить:
   ```bash
   ./gradlew assembleDebug
   ```
   Или **Open in Android Studio → Run** (зеленая кнопка).

**Требования:** JDK 21, Android Studio Koala+ (AGP 8.x), minSdk 28.

## 📁 Структура

```
app/src/main/java/com/example/mycinemapetproject/
├── data/
│   ├── api/           # Retrofit, Kinopoisk API
│   ├── local/db/      # Room (entity, dao, db)
│   ├── models/        # Модели данных
│   ├── preferences/   # DataStore
│   └── repository/    # Репозитории
├── di/                # Hilt-модули
├── ui/                # Экраны (fragment + viewmodel + adapter)
└── utils/             # Утилиты
```

## ⚠️ Известные ограничения

- Нет unit-тестов (пет-проект)
- Single module - не модуляризовано
- Лимит Kinopoisk API 25 req/s - при быстром скролле возможны 429
- На странице с фильмографией актера, режиссера нет подгрузки постеров, реализовано как заглушка, чтобы не перегружать количеством запросов из-за специфики API ответа

## 📄 Credits & Disclaimer

- **Design mockups & illustrations** - property of the original authors (educational course materials), used for educational purposes only. Not for redistribution.
- **Font** - [Inter](https://rsms.me/inter/) by Rasmus Andersson, licensed under [SIL Open Font License 1.1](https://scripts.sil.org/OFL).
- **API data** - [Kinopoisk Unofficial API](https://kinopoiskapiunofficial.tech/), non-commercial use.
- **Source code** - © 2026 Dmitry Shvedov. All rights reserved.

## 👤 Автор

**Dmitry Shvedov**  
[GitHub](https://github.com/HollowTea)
