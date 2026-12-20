"""Завантаження та валідація CSV-файлу транзакцій заправки."""

import csv
from datetime import date
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS = ("station", "fuel", "liters", "price", "date")


def load_records(path: Path) -> list[dict[str, object]]:
    """Читає CSV-файл у UTF-8, перетворює поля на типізовані значення та перевіряє інваріанти."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None or set(reader.fieldnames) != set(REQUIRED_FIELDS):
                raise DataError("Некоректний заголовок CSV")

            records: list[dict[str, object]] = []
            for row_number, row in enumerate(reader, start=2):
                for field in REQUIRED_FIELDS:
                    if row.get(field) is None:
                        raise DataError(
                            f"Рядок {row_number}, поле '{field}': відсутнє обов'язкове значення"
                        )

                station = str(row["station"]).strip()
                if not station:
                    raise DataError(f"Рядок {row_number}, поле 'station': значення порожнє")

                fuel = str(row["fuel"]).strip().upper()
                if not fuel:
                    raise DataError(f"Рядок {row_number}, поле 'fuel': значення порожнє")

                try:
                    liters = float(str(row["liters"]).strip())
                except ValueError as error:
                    raise DataError(
                        f"Рядок {row_number}, поле 'liters': некоректне числове значення"
                    ) from error
                if liters <= 0:
                    raise DataError(f"Рядок {row_number}, поле 'liters': значення має бути > 0")

                try:
                    price = float(str(row["price"]).strip())
                except ValueError as error:
                    raise DataError(
                        f"Рядок {row_number}, поле 'price': некоректне числове значення"
                    ) from error
                if price <= 0:
                    raise DataError(f"Рядок {row_number}, поле 'price': значення має бути > 0")

                try:
                    tx_date = date.fromisoformat(str(row["date"]).strip())
                except ValueError as error:
                    raise DataError(
                        f"Рядок {row_number}, поле 'date': некоректна дата (очікується YYYY-MM-DD)"
                    ) from error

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
