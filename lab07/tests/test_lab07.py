"""Поведінкові тести об'єктної моделі та CLI для ЛР № 7."""

import dataclasses
from datetime import date
from pathlib import Path

import pytest

from kzp_lab07.analysis import make_summary
from kzp_lab07.cli import main
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_transactions
from kzp_lab07.models import (
    DieselTransaction,
    FuelSummary,
    PetrolTransaction,
)
from kzp_lab07.reporting import format_report


def test_property_validation_and_equality() -> None:
    tx1 = PetrolTransaction("Колонка 1", "PETROL", 40.0, 55.0, date(2026, 10, 12))
    tx2 = PetrolTransaction("Колонка 1", "petrol", 40.0, 55.0, date(2026, 10, 12))
    tx3 = DieselTransaction("Колонка 1", "DIESEL", 40.0, 55.0, date(2026, 10, 12))

    assert tx1 == tx2
    assert tx1 != tx3
    assert "Колонка 1" in str(tx1)
    assert "PetrolTransaction(" in repr(tx1)

    with pytest.raises(ValueError):
        tx1.liters = 0.0
    with pytest.raises(ValueError):
        tx1.price = -10.0


def test_frozen_summary_is_immutable() -> None:
    summary = FuelSummary(
        count=1,
        total_liters=40.0,
        average_price=55.0,
        stations=("Колонка 1",),
        revenue_by_fuel=(("PETROL", 2200.0),),
    )
    with pytest.raises(dataclasses.FrozenInstanceError):
        summary.count = 2  # type: ignore[misc]


def test_empty_csv(tmp_path: Path) -> None:
    csv_file = tmp_path / "empty.csv"
    csv_file.write_text("station,fuel,liters,price,date\n", encoding="utf-8")

    records = load_transactions(csv_file)
    assert records == []

    summary = make_summary(records)
    assert summary.count == 0
    assert summary.total_liters == 0.0
    report = format_report(summary)
    assert "Унікальні колонки: немає" in report


def test_invalid_csv_raises_data_error(tmp_path: Path) -> None:
    bad_header = tmp_path / "bad_header.csv"
    bad_header.write_text("a,b,c\n1,2,3\n", encoding="utf-8")
    with pytest.raises(DataError):
        load_transactions(bad_header)

    bad_num = tmp_path / "bad_num.csv"
    bad_num.write_text(
        "station,fuel,liters,price,date\nS1,PETROL,abc,50.0,2026-10-12\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="Рядок 2"):
        load_transactions(bad_num)


def test_cli_success_and_error(tmp_path: Path) -> None:
    csv_file = tmp_path / "input.csv"
    csv_file.write_text(
        "station,fuel,liters,price,date\n"
        "Колонка 1,PETROL,35.5,55.5,2026-10-12\n"
        "Колонка 2,DIESEL,80.0,52.0,2026-10-13\n"
        "Колонка 1,PETROL,30.0,56.0,2026-10-14\n",
        encoding="utf-8",
    )
    out_file = tmp_path / "out.txt"

    code_ok = main(["--input", str(csv_file), "--output", str(out_file)])
    assert code_ok == 0
    text = out_file.read_text(encoding="utf-8")
    assert "Відібрано записів (liters > 30.0): 2" in text
    assert "DIESEL: 4160.00" in text

    code_err = main(["--input", str(tmp_path / "missing.csv"), "--output", str(out_file)])
    assert code_err == 2
