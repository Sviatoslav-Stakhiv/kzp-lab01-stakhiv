"""Форматування та запис текстового звіту у UTF-8."""

from pathlib import Path


def format_report(summary: dict[str, object]) -> str:
    """Форматує словник підсумків у детермінований текстовий звіт."""
    lines = [
        f"Відібрано записів (liters > {summary['threshold']:.1f}): {summary['count']}",
        f"Загальні літри: {summary['total_liters']:.2f}",
        f"Середня ціна: {summary['average_price']:.2f}",
    ]

    stations: list[str] = summary["stations"]  # type: ignore[assignment]
    lines.append(f"Унікальні колонки: {', '.join(stations) if stations else 'немає'}")

    lines.append("Виторг за видом пального:")
    totals: dict[str, float] = summary["revenue_by_fuel"]  # type: ignore[assignment]
    if totals:
        for fuel, revenue in sorted(totals.items()):
            lines.append(f"  {fuel}: {revenue:.2f}")
    else:
        lines.append("  немає")

    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Створює батьківський каталог та записує звіт у файл UTF-8."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(text)
