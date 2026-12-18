# Звіт з лабораторної роботи № 6

## 1. Тема, номер і варіант
- **Тема:** Обробка даних засобами Python.
- **Варіант:** 24 — Заправка (`station`, `fuel`, `liters`, `price`, `date`).
- **ОС / Python:** Windows 11 (Git Bash UCRT64), Python 3.15.0.
- **Репозиторій:** https://github.com/Sviatoslav-Stakhiv/kzp-lab06-stakhiv

## 2. Мета роботи
Створити модульний Python-пакет із `pyproject.toml`, який читає CSV-файл через `csv.DictReader` у кодуванні UTF-8, перетворює поля на типізовані значення, виконує відбір, агрегування за ключем і формування унікальної множини, записує детермінований текстовий звіт через `with`/`Path.open`, тестується `pytest`, перевіряється `ruff` і збирається у `wheel`.

## 3. Формат CSV (`data/input.csv`)
- **Заголовок:** `station,fuel,liters,price,date`
- **Поріг відбору (`threshold`):** `30.0` (строга нерівність `liters > 30.0`).
- **Типи полів:** `station` (`str`), `fuel` (`str`, верхній регістр), `liters` (`float`), `price` (`float`), `date` (`datetime.date`, ISO `YYYY-MM-DD`).
- **Приклад екранованого рядка:** `"Колонка 2, термінал ""Південь""",DIESEL,80.0,52.0,2026-10-13`
- **Порожній вхід:** CSV лише із заголовком повертає `[]`, у звіті виводиться `0` записів, `0.00` л і `немає`.

## 4. Структура модулів
- `errors.py` — власний виняток `DataError(ValueError)`.
- `loader.py` — читання через `csv.DictReader(..., encoding="utf-8", newline="")`, валідація заголовка, типів і значень (`> 0`).
- `analysis.py` — `filter_by_liters`, `calculate_revenue_by_fuel`, `make_summary` із типовим параметром, `*args` і `**kwargs`.
- `reporting.py` — детерміноване форматування й запис через `with path.open("w", encoding="utf-8", newline="\n")`.
- `cli.py` — обробка аргументів `argparse`, вивід помилок у `stderr` (UTF-8), коди завершення `0` (успіх) і `2` (`DataError`).

## 5. Результати локальних перевірок
- `python -m pytest` → `6 passed in 0.24s`
- `ruff check` → `All checks passed!`
- `ruff format --check` → `8 files already formatted`
- `python -m build` → зібрано `dist/kzp_lab06_stakhiv-0.1.0-py3-none-any.whl`
- Встановлення у чисте середовище `.venv-wheel` (`--no-deps`) та запуск CLI → `EXIT CODE: 0`
- Помилковий сценарій CLI (`nonexistent.csv`) → `ERROR EXIT CODE: 2`

## 6. Очікуваний вихідний звіт (`reports/wheel-summary.txt`)
```text
Відібрано записів (liters > 30.0): 4
Загальні літри: 306.00
Середня ціна: 53.50
Унікальні колонки: Колонка 1, Колонка 2, Колонка 2, термінал "Південь", Колонка 3
Виторг за видом пального:
  DIESEL: 11885.00
  PETROL: 4197.75
