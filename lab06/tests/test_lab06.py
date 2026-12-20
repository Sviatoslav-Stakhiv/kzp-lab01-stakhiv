"""Модульні тести для ЛР № 6 (Варіант 24)."""

from datetime import date
from pathlib import Path

import pytest

from kzp_lab06.analysis import calculate_revenue_by_fuel, filter_by_liters, make_summary
from kzp_lab06.cli import main
from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records
from kzp_lab06.reporting import format_report, write_report


def test_load_and_filter_records(tmp_path: Path) -> None:
    csv_file = tmp_path / "sample.csv"
    csv_file.write_text(
        "station,fuel,liters,price,date\n"
        '"Колонка 1, центр",petrol,35.5,55.5,2026-10-12\n'
        "Колонка 1,diesel,30.0,52.0,2026-10-13\n",
        encoding="utf-8",
    )
    records = load_records(csv_file)
    assert len(records) == 2
    assert records[0]["station"] == "Колонка 1, центр"
    assert records[0]["fuel"] == "PETROL"
    assert records[0]["date"] == date(2026, 10, 12)

    filtered = filter_by_liters(records, threshold=30.0)
    assert len(filtered) == 1


def test_empty_csv(tmp_path: Path) -> None:
    csv_file = tmp_path / "empty.csv"
    csv_file.write_text("station,fuel,liters,price,date\n", encoding="utf-8")
    records = load_records(csv_file)
    assert records == []
    summary = make_summary(records, "revenue", revenue="Виторг")
    assert summary["count"] == 0
    assert summary["total_liters"] == 0.0
    assert summary["Виторг"] == 0.0


def test_invalid_header_raises(tmp_path: Path) -> None:
    csv_file = tmp_path / "bad_header.csv"
    csv_file.write_text("wrong,header\n1,2\n", encoding="utf-8")
    with pytest.raises(DataError, match="Некоректний заголовок"):
        load_records(csv_file)


def test_invalid_number_and_missing_value_raise(tmp_path: Path) -> None:
    bad_num = tmp_path / "bad_num.csv"
    bad_num.write_text(
        "station,fuel,liters,price,date\nКолонка 1,PETROL,abc,55.5,2026-10-12\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="Рядок 2"):
        load_records(bad_num)

    missing_val = tmp_path / "missing.csv"
    missing_val.write_text(
        "station,fuel,liters,price,date\nКолонка 1,PETROL,10.0,55.5\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="поле 'date'"):
        load_records(missing_val)


def test_revenue_and_make_summary_args_kwargs() -> None:
    records = [
        {"station": "К1", "fuel": "DIESEL", "liters": 50.0, "price": 50.0, "revenue": 2500.0},
        {"station": "К1", "fuel": "PETROL", "liters": 40.0, "price": 55.0, "revenue": 2200.0},
    ]
    assert list(calculate_revenue_by_fuel(records).keys()) == ["DIESEL", "PETROL"]
    summary = make_summary(records, "liters", "revenue", threshold=30.0, revenue="Виторг")
    assert summary["stations"] == ["К1"]
    assert summary["liters"] == 90.0
    assert summary["Виторг"] == 4700.0


def test_write_report_and_cli(tmp_path: Path) -> None:
    csv_file = tmp_path / "in.csv"
    out_file = tmp_path / "out" / "report.txt"
    csv_file.write_text(
        "station,fuel,liters,price,date\nКолонка 1,PETROL,35.0,50.0,2026-10-12\n",
        encoding="utf-8",
    )
    assert main([str(csv_file), str(out_file)]) == 0
    text = out_file.read_text(encoding="utf-8")
    assert "Загальні літри: 35.00" in text

    write_report(out_file, format_report(make_summary([])))
    assert "немає" in out_file.read_text(encoding="utf-8")

    bad_csv = tmp_path / "bad.csv"
    bad_csv.write_text("bad\n", encoding="utf-8")
    assert main([str(bad_csv), str(out_file)]) == 2


def test_unknown_metric_rejected_on_empty_input() -> None:
    from kzp_lab06.analysis import make_summary

    with pytest.raises(ValueError, match="Невідома метрика"):
        make_summary([], "unknown_metric")


def test_cli_version_flag(capsys: pytest.CaptureFixture[str]) -> None:
    from kzp_lab06.cli import main

    with pytest.raises(SystemExit) as exc_info:
        main(["--version"])
    assert exc_info.value.code == 0
    assert "6.0.0" in capsys.readouterr().out
