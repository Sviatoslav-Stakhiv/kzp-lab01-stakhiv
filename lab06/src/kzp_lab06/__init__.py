"""Пакет обробки транзакцій заправки (ЛР № 6, Варіант 24)."""

from .analysis import calculate_revenue_by_fuel, filter_by_liters, make_summary
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report

__all__ = [
    "DataError",
    "calculate_revenue_by_fuel",
    "filter_by_liters",
    "format_report",
    "load_records",
    "make_summary",
    "write_report",
]
