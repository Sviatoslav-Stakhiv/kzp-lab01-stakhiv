"""Завантаження CSV-файлу та перетворення рядків на об'єкти FuelTransaction."""

import csv
from datetime import date
from pathlib import Path

from kzp_lab07.errors import DataError
from kzp_lab07.models import DieselTransaction, FuelTransaction, PetrolTransaction

REQUIRED_COLUMNS = ("station", "fuel", "liters", "price", "date")


def build_transaction(row: dict[str, str | None], row_num: int) -> FuelTransaction:
    """Перетворює один словник CSV-рядка на відповідний підтип FuelTransaction."""
    for col in REQUIRED_COLUMNS:
        raw = row.get(col)
        if raw is None or not raw.strip():
            raise DataError(f"Рядок {row_num}: відсутнє або порожнє поле '{col}'")

    station = str(row["station"]).strip()
    fuel = str(row["fuel"]).strip().upper()

    try:
        liters = float(str(row["liters"]).strip())
    except ValueError as err:
        raise DataError(f"Рядок {row_num}: некоректне число у полі 'liters'") from err

    try:
        price = float(str(row["price"]).strip())
    except ValueError as err:
        raise DataError(f"Рядок {row_num}: некоректне число у полі 'price'") from err

    try:
        tx_date = date.fromisoformat(str(row["date"]).strip())
    except ValueError as err:
        raise DataError(f"Рядок {row_num}: некоректна ISO-дата у полі 'date'") from err

    try:
        if fuel == "PETROL":
            return PetrolTransaction(station, fuel, liters, price, tx_date)
        if fuel == "DIESEL":
            return DieselTransaction(station, fuel, liters, price, tx_date)
        raise DataError(f"Рядок {row_num}: невідомий вид пального '{fuel}'")
    except ValueError as err:
        if isinstance(err, DataError):
            raise
        raise DataError(f"Рядок {row_num}: {err}") from err


def load_transactions(path: Path) -> list[FuelTransaction]:
    """Читає UTF-8 CSV та повертає список типізованих транзакцій."""
    if not path.exists():
        raise DataError(f"Файл не знайдено: {path}")

    try:
        with path.open("r", encoding="utf-8", newline="") as file:
            reader = csv.DictReader(file)
            if reader.fieldnames is None or any(
                col not in reader.fieldnames for col in REQUIRED_COLUMNS
            ):
                raise DataError(
                    f"Некоректний заголовок CSV. Очікувано: {', '.join(REQUIRED_COLUMNS)}"
                )
            return [build_transaction(row, row_num) for row_num, row in enumerate(reader, start=2)]
    except OSError as err:
        raise DataError(f"Помилка читання файлу '{path}': {err}") from err
