"""Інтерфейс командного рядка для kzp-lab07."""

import argparse
import sys
from collections.abc import Sequence
from pathlib import Path

from kzp_lab07.analysis import make_summary
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_transactions
from kzp_lab07.reporting import format_report, write_report


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="Об'єктно-орієнтований аналіз CSV транзакцій заправки (Варіант 24)."
    )
    parser.add_argument("--input", required=True, type=Path, help="Шлях до вхідного CSV.")
    parser.add_argument("--output", required=True, type=Path, help="Шлях до вихідного звіту.")
    parser.add_argument(
        "--threshold",
        type=float,
        default=30.0,
        help="Поріг відбору за літрами (типово 30.0).",
    )
    return parser


def main(argv: Sequence[str] | None = None) -> int:
    if hasattr(sys.stderr, "reconfigure"):
        sys.stderr.reconfigure(encoding="utf-8")

    args = build_parser().parse_args(argv)
    try:
        transactions = load_transactions(args.input)
        summary = make_summary(transactions, threshold=args.threshold)
        report_text = format_report(summary, threshold=args.threshold)
        write_report(args.output, report_text)
        return 0
    except DataError as err:
        print(f"Помилка даних: {err}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
