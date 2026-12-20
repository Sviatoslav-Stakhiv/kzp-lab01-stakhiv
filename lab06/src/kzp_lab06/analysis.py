"""Функції аналізу записів заправки (Варіант 24)."""

from collections.abc import Iterable

ALLOWED_METRICS = {"liters", "price", "revenue"}


def filter_by_liters(
    records: Iterable[dict[str, object]],
    threshold: float = 30.0,
) -> list[dict[str, object]]:
    """Повертає записи, у яких об'єм пального строго перевищує threshold."""
    return [record for record in records if float(record["liters"]) > threshold]


def calculate_revenue_by_fuel(records: list[dict[str, object]]) -> dict[str, float]:
    """Обчислює виторг за видом пального у детермінованому порядку ключів."""
    fuels = {str(record["fuel"]) for record in records}
    return {
        fuel: sum(
            float(record["liters"]) * float(record["price"])
            for record in records
            if str(record["fuel"]) == fuel
        )
        for fuel in sorted(fuels)
    }


def make_summary(
    records: list[dict[str, object]],
    *metrics: str,
    threshold: float = 30.0,
    **labels: str,
) -> dict[str, object]:
    """Формує підсумок за відібраними записами, включаючи довільні метрики (*args, **kwargs)."""
    for metric in metrics:
        if metric not in ALLOWED_METRICS or any(metric not in record for record in records):
            raise ValueError(f"Невідома метрика: {metric}")

    selected = filter_by_liters(records, threshold=threshold)
    stations = sorted({str(record["station"]) for record in selected})
    total_liters = sum(float(record["liters"]) for record in selected)
    avg_price = (
        sum(float(record["price"]) for record in selected) / len(selected) if selected else 0.0
    )

    result: dict[str, object] = {
        "count": len(selected),
        "threshold": threshold,
        "stations": stations,
        "revenue_by_fuel": calculate_revenue_by_fuel(selected),
        "total_liters": total_liters,
        "average_price": avg_price,
    }

    for metric in metrics:
        result[labels.get(metric, metric)] = sum(float(record[metric]) for record in selected)

    return result
