"""Завантаження та валідація CSV-файлу транзакцій заправки."""

import csv
from datetime import date
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS = {"station", "fuel", "liters", "price", "date"}


def load_records(path: Path) -> list[dict[str, object]]:
    """Читає CSV-файл у UTF-8, перетворює поля на типізовані значення та перевіряє інваріанти."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None or set(reader.fieldnames) != REQUIRED_FIELDS:
                raise DataError("Некоректний заголовок CSV")

            records: list[dict[str, object]] = []
            for row_number, row in enumerate(reader, start=2):
                try:
                    raw_station = row["station"]
                    raw_fuel = row["fuel"]
                    raw_liters = row["liters"]
                    raw_price = row["price"]
                    raw_date = row["date"]
                    if any(
                        v is None for v in (raw_station, raw_fuel, raw_liters, raw_price, raw_date)
                    ):
                        raise DataError(f"Рядок {row_number}: відсутнє обов'язкове поле")

                    station = raw_station.strip()
                    fuel = raw_fuel.strip().upper()
                    liters = float(raw_liters)
                    price = float(raw_price)
                    tx_date = date.fromisoformat(raw_date.strip())
                except DataError:
                    raise
                except (AttributeError, KeyError, TypeError, ValueError) as error:
                    raise DataError(f"Рядок {row_number}: некоректне значення поля") from error

                if not station or not fuel:
                    raise DataError(f"Рядок {row_number}: текстове поле порожнє")
                if liters <= 0 or price <= 0:
                    raise DataError(f"Рядок {row_number}: liters і price мають бути > 0")

                records.append(
                    {
                        "station": station,
                        "fuel": fuel,
                        "liters": liters,
                        "price": price,
                        "date": tx_date,
                        "revenue": liters * price,
                    }
                )
            return records
    except OSError as error:
        raise DataError(f"Не вдалося прочитати файл: {path}") from error
