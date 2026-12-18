"""Об'єктна модель транзакцій заправки (Варіант 24)."""

from dataclasses import dataclass
from datetime import date
from typing import Protocol


class PricedTransaction(Protocol):
    """Протокол об'єктів, що підтримують спільну операцію total_price()."""

    @property
    def station(self) -> str: ...

    @property
    def fuel(self) -> str: ...

    @property
    def liters(self) -> float: ...

    @property
    def price(self) -> float: ...

    def total_price(self) -> float:
        """Повертає підсумкову вартість транзакції."""


class FuelTransaction:
    """Базова транзакція заправки з валідацією через @property."""

    def __init__(
        self,
        station: str,
        fuel: str,
        liters: float,
        price: float,
        tx_date: date,
    ) -> None:
        self.station = station
        self.fuel = fuel
        self.liters = liters
        self.price = price
        self.date = tx_date

    @property
    def station(self) -> str:
        """Повертає назву колонки / станції."""
        return self._station

    @station.setter
    def station(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("Поле station не може бути порожнім")
        self._station = cleaned

    @property
    def fuel(self) -> str:
        """Повертає нормалізований вид пального."""
        return self._fuel

    @fuel.setter
    def fuel(self, value: str) -> None:
        cleaned = value.strip().upper()
        if not cleaned:
            raise ValueError("Поле fuel не може бути порожнім")
        self._fuel = cleaned

    @property
    def liters(self) -> float:
        """Повертає об'єм пального в літрах."""
        return self._liters

    @liters.setter
    def liters(self, value: float) -> None:
        if value <= 0:
            raise ValueError("Поле liters має бути строго більшим за 0")
        self._liters = float(value)

    @property
    def price(self) -> float:
        """Повертає ціну за літр."""
        return self._price

    @price.setter
    def price(self, value: float) -> None:
        if value <= 0:
            raise ValueError("Поле price має бути строго більшим за 0")
        self._price = float(value)

    def total_price(self) -> float:
        """Оголошує спільну операцію розрахунку вартості для підтипів."""
        raise NotImplementedError

    def __str__(self) -> str:
        return (
            f"{self.station} | {self.fuel}: {self.liters:.2f} л × {self.price:.2f} "
            f"= {self.total_price():.2f}"
        )

    def __repr__(self) -> str:
        return (
            f"{type(self).__name__}(station={self.station!r}, fuel={self.fuel!r}, "
            f"liters={self.liters!r}, price={self.price!r}, tx_date={self.date!r})"
        )

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, FuelTransaction):
            return NotImplemented
        return type(self) is type(other) and self.__dict__ == other.__dict__


class PetrolTransaction(FuelTransaction):
    """Транзакція бензину."""

    def total_price(self) -> float:
        """Повертає вартість бензину."""
        return self.liters * self.price


class DieselTransaction(FuelTransaction):
    """Транзакція дизельного пального."""

    def total_price(self) -> float:
        """Повертає вартість дизельного пального."""
        return self.liters * self.price


@dataclass(frozen=True)
class FuelSummary:
    """Незмінний підсумок аналізу транзакцій."""

    count: int
    total_liters: float
    average_price: float
    stations: tuple[str, ...]
    revenue_by_fuel: tuple[tuple[str, float], ...]
