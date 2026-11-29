# Облік транзакцій АЗС (Варіант 24) — Лабораторна робота № 4

Кросплатформний Maven-проєкт на Java 21 для обробки транзакцій автозаправної станції з використанням декларативних конвеєрів **Stream API**, поліморфної об'єктної моделі, статичного аналізу SpotBugs та CI/CD на Windows, macOS і Ubuntu.

## Основні можливості (v4.0.0)
- **Поліморфна модель:** `FuelTransaction` (базовий клас), `PetrolTransaction`, `DieselTransaction`, `FuelKind` (enum).
- **Потокові запити (`FuelQueries`):**
  1. `filterLitersAboveThreshold` — відбір заправок понад `30.0` л (`filter`).
  2. `mapColumnNames` — проєкція номерів колонок у текстові назви (`map`).
  3. `revenueByFuelKind` — групування сумарного виторгу за видом пального через `EnumMap` (`Collectors.groupingBy`).
  4. `pricePerLiterStatistics` — зведена статистика ціни за літр (`Collectors.summarizingDouble`).
  5. `topByLitersAndDate` — топ-$N$ заправок за літрами (спадання) та датою (зростання) (`Comparator.reversed().thenComparing`, `sorted`, `limit`).
  6. `findByColumnAndDate` — безпечний пошук за колонкою і датою з поверненням `Optional<FuelTransaction>`.

## Збірка, перевірка та запуск

```bash
# Запуск модульних тестів та перевірка SpotBugs
./mvnw clean verify

# Пакування виконуваного JAR
./mvnw package

# Запуск програми
java -Dfile.encoding=UTF-8 -jar target/lab01-4.0.0.jar