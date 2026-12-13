package ua.lpnu.kzp;

import java.time.LocalDate;

/** Транзакція для дизелю. */
public final class DieselTransaction extends FuelTransaction {
    private final double pricePerLiter;
    private final boolean isWholesale;

    public DieselTransaction(LocalDate date, int column, double liters, double pricePerLiter, boolean isWholesale) {
        super(date, column, FuelKind.DIESEL, liters);
        if (pricePerLiter < 0 || !Double.isFinite(pricePerLiter)) {
            throw new IllegalArgumentException("Ціна за літр має бути не від'ємною");
        }
        this.pricePerLiter = pricePerLiter;
        this.isWholesale = isWholesale;
    }

    @Override
    public double calculateCost() {
        double cost = getLiters() * pricePerLiter;
        if (isWholesale && getLiters() > 100) {
            return cost * 0.95;
        }
        return cost;
    }

    @Override
    public double getPricePerLiter() {
        return pricePerLiter;
    }
}