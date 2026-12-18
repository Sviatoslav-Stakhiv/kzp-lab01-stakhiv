# ЛР № 7 — Об'єктно-орієнтована обробка даних у Python (Варіант 24)

## Опис
Пакет `kzp_lab07` реалізує об'єктно-орієнтовану модель транзакцій заправки (поля CSV: `station, fuel, liters, price, date`), зберігаючи повну сумісність із зовнішнім звітом ЛР № 6.

## Модель та структура
- `src/kzp_lab07/models.py` — базовий клас `FuelTransaction` (`@property`, setter-валідація, `__str__`, `__repr__`, `__eq__`), підтипи `PetrolTransaction` і `DieselTransaction`, протокол `PricedTransaction` (`total_price()`), незмінний `@dataclass(frozen=True)` `FuelSummary`.
- `src/kzp_lab07/loader.py` — читання UTF-8 CSV та фабрична функція `build_transaction` (CSV -> об'єкт).
- `src/kzp_lab07/analysis.py` — функції аналізу над протоколом `PricedTransaction` без перевірок конкретних підтипів.
- `src/kzp_lab07/reporting.py` — детерміноване форматування та запис звіту у UTF-8 через `with` і `Path.open`.
- `src/kzp_lab07/errors.py` — власний виняток `DataError`.
- `src/kzp_lab07/cli.py` — інтерфейс командного рядка (`kzp-lab07`), коди завершення `0` (успіх) / `2` (помилка даних).
- `tests/test_lab07.py` — поведінкові тести `pytest`.

## Встановлення та запуск
- `cd lab07`
- `py -m venv .venv && source .venv/Scripts/activate`
- `python -m pip install -e ".[dev]"`
- `python -m pytest`
- `ruff check . && ruff format --check .`
- `python -m build --wheel`

## Приклад використання CLI
- `kzp-lab07 --input data/input.csv --output reports/wheel-summary.txt`
