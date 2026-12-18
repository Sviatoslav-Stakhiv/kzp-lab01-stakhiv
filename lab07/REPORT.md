# Звіт до лабораторної роботи № 7

## 1. Тема, номер і варіант
- **Тема:** Об'єктно-орієнтована обробка даних у Python.
- **Варіант:** 24 — Заправка (`station, fuel, liters, price, date`).
- **Середовище:** Windows 11 (Git Bash UCRT64), Python 3.15.0.
- **Репозиторій:** `kzp-lab01-stakhiv` (гілка `lab07`, тег `v7.0.0`).

## 2. Стан до і після
| Критерій | ЛР № 6 (словникова модель) | ЛР № 7 (об'єктна модель) |
|---|---|---|
| Запис CSV | `dict[str, object]` | `FuelTransaction` (`PetrolTransaction` / `DieselTransaction`) |
| Перевірка інваріантів | Зовнішні функції в `loader.py` | `@property` і setter у класі |
| Спільна операція | `revenue = liters * price` | Поліморфний `total_price()` через `Protocol` |
| Аналіз даних | Функції над словниками | Функції над `PricedTransaction` без `isinstance` |
| Підсумок | `dict[str, object]` | Незмінний `@dataclass(frozen=True)` `FuelSummary` |

## 3. Модель, протокол і Dataclass
Базовий клас `FuelTransaction` перевіряє `station`, `fuel`, `liters > 0` і `price > 0` через `@property` та setter-методи. Реалізовано `__str__`, `__repr__` та `__eq__`. Підтипи `PetrolTransaction` і `DieselTransaction` реалізують спільний протокол `PricedTransaction` (`total_price()`). Підсумки повертаються як незмінний `@dataclass(frozen=True)` `FuelSummary`.

## 4. Тестування та порівняння звітів
- `python -m pytest`: **5 passed in 0.24s**
- `ruff check .`: **All checks passed!**
- `ruff format --check .`: **10 files already formatted**
- `python -m build --wheel`: зібрано `dist/kzp_lab07_stakhiv-0.2.0-py3-none-any.whl`

### Вивід CLI (ізольоване середовище `.venv-wheel`)
```text
EXIT CODE: 0
Відібрано записів (liters > 30.0): 4
Загальні літри: 306.00
Середня ціна: 53.50
Унікальні колонки: Колонка 1, Колонка 2, Колонка 2, термінал "Південь", Колонка 3
Виторг за видом пального:
  DIESEL: 11885.00
  PETROL: 4197.75

Помилка даних: Файл не знайдено: data\nonexistent.csv
ERROR EXIT CODE: 2
Результати повністю еквівалентні ЛР № 6.

5. Висновки
Словникову модель ЛР № 6 переведено на об'єктно-орієнтований пакет kzp-lab07-stakhiv (0.2.0) із повною збереженістю формату звіту, числових результатів та успішним проходженням pytest, ruff, build --wheel і перевірок CLI.
