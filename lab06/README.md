# kzp-lab06-stakhiv

Лабораторна робота № 6 з дисципліни «Кросплатформні засоби програмування»  
**Варіант 24 — Заправка (`station`, `fuel`, `liters`, `price`, `date`)**

## Структура проєкту
- `.github/workflows/ci.yml` — GitHub Actions (Ubuntu, Windows, macOS)
- `data/input.csv` — вхідний CSV-файл (UTF-8)
- `reports/` — каталог для згенерованих звітів
- `src/kzp_lab06/` — модулі `errors.py`, `loader.py`, `analysis.py`, `reporting.py`, `cli.py`
- `tests/test_lab06.py` — модульні тести `pytest`
- `pyproject.toml` — метадані, залежності, `ruff`, `pytest`

## Команди
- `py -m venv .venv`
- `source .venv/Scripts/activate`
- `python -m pip install -e ".[dev]"`
- `python -m pytest`
- `ruff check && ruff format --check`
- `python -m build`
- `python -m kzp_lab06.cli data/input.csv reports/summary.txt`
