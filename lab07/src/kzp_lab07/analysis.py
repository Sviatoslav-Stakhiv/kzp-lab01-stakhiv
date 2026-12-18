"""Функції аналізу над протоколом PricedTransaction (без перевірок підтипів)."""

from collections.abc import Iterable

from kzp_lab07.models import FuelSummary, PricedTransaction


def filter_by_liters(
    transactions: Iterable[PricedTransaction],
    threshold: float = 30.0,
) -> list[PricedTransaction]:
    """Відбирає транзакції, у яких liters > threshold."""
    return [tx for tx in transactions if tx.liters > threshold]


def calculate_revenue_by_fuel(
    transactions: Iterable[PricedTransaction],
) -> dict[str, float]:
    """Обчислює виторг за кожним видом пального у детермінованому порядку."""
    items = list(transactions)
    fuels = sorted({tx.fuel for tx in items})
    return {fuel: sum(tx.total_price() for tx in items if tx.fuel == fuel) for fuel in fuels}


def make_summary(
    transactions: Iterable[PricedTransaction],
    threshold: float = 30.0,
) -> FuelSummary:
    """Формує незмінний підсумок FuelSummary для відібраних записів."""
    selected = filter_by_liters(transactions, threshold=threshold)
    count = len(selected)
    total_liters = sum(tx.liters for tx in selected)
    average_price = sum(tx.price for tx in selected) / count if count else 0.0
    stations = tuple(sorted({tx.station for tx in selected}))
    revenue_map = calculate_revenue_by_fuel(selected)
    return FuelSummary(
        count=count,
        total_liters=total_liters,
        average_price=average_price,
        stations=stations,
        revenue_by_fuel=tuple(revenue_map.items()),
    )
