"""Інтерфейс командного рядка (CLI) для пакета kzp_lab06."""

import argparse
import sys
from importlib.metadata import PackageNotFoundError, version
from pathlib import Path

from .analysis import make_summary
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report


def _get_version() -> str:
    try:
        return version("kzp-lab06-stakhiv")
    except PackageNotFoundError:
        return "6.0.0"


def _print_data_error(error: DataError) -> None:
    try:
        sys.stderr.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass
    print(f"Помилка даних: {error}", file=sys.stderr)


def main(argv: list[str] | None = None) -> int:
    """Обробляє аргументи CLI, виконує аналіз та записує звіт."""
    parser = argparse.ArgumentParser(description="Аналіз CSV-даних заправки (Варіант 24)")
    parser.add_argument(
        "--version",
        action="version",
        version=f"%(prog)s {_get_version()}",
    )
    parser.add_argument("input_csv", type=Path, help="Шлях до вхідного CSV-файлу")
    parser.add_argument("output_report", type=Path, help="Шлях до вихідного файлу звіту")
    parser.add_argument("--threshold", type=float, default=30.0, help="Поріг літрів для відбору")
    args = parser.parse_args(argv)

    try:
        records = load_records(args.input_csv)
        summary = make_summary(records, "revenue", threshold=args.threshold, revenue="Виторг")
        write_report(args.output_report, format_report(summary))
    except DataError as error:
        _print_data_error(error)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
