"""Форматування та запис текстового звіту у UTF-8."""

from pathlib import Path

from kzp_lab07.models import FuelSummary


def format_report(summary: FuelSummary, threshold: float = 30.0) -> str:
    """Повертає детермінований текст звіту, сумісний із ЛР № 6."""
    stations_text = ", ".join(summary.stations) if summary.stations else "немає"
    lines = [
        f"Відібрано записів (liters > {threshold:.1f}): {summary.count}",
        f"Загальні літри: {summary.total_liters:.2f}",
        f"Середня ціна: {summary.average_price:.2f}",
        f"Унікальні колонки: {stations_text}",
        "Виторг за видом пального:",
    ]
    if summary.revenue_by_fuel:
        for fuel, revenue in summary.revenue_by_fuel:
            lines.append(f"  {fuel}: {revenue:.2f}")
    else:
        lines.append("  немає")
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Записує звіт через контекстний менеджер with і Path.open у UTF-8."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as file:
        file.write(text)
