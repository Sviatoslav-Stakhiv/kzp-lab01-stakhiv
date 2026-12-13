package ua.lpnu.kzp;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/** Плоский незмінний запис транзакції заправки для рефлексивного CSV-експорту та імпорту (Варіант 24). */
public final class FuelTransactionRecord {

    @CsvColumn("колонка")
    private final String station;

    @CsvColumn("пальне")
    private final FuelKind fuel;

    @CsvColumn("літри")
    private final double liters;

    @CsvColumn("ціна")
    private final double price;

    @CsvColumn("дата")
    private final LocalDate date;

    /** Створює перевірений запис транзакції заправки. */
    public FuelTransactionRecord(String station, FuelKind fuel, double liters, double price, LocalDate date) {
        if (station == null || station.isBlank()) {
            throw new IllegalArgumentException("Назва або номер колонки не може бути порожнім");
        }
        if (fuel == null) {
            throw new IllegalArgumentException("Вид пального не може бути null");
        }
        if (liters <= 0 || !Double.isFinite(liters)) {
            throw new IllegalArgumentException("Кількість літрів має бути додатною");
        }
        if (price <= 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Ціна за літр має бути додатною");
        }
        if (date == null) {
            throw new IllegalArgumentException("Дата транзакції не може бути null");
        }
        this.station = station;
        this.fuel = fuel;
        this.liters = liters;
        this.price = price;
        this.date = date;
    }

    /** Створює запис експорту з поліморфної транзакції. */
    public static FuelTransactionRecord fromTransaction(FuelTransaction tx) {
        Objects.requireNonNull(tx, "Транзакція не може бути null");
        return new FuelTransactionRecord(
                "Колонка " + tx.getColumn(),
                tx.getKind(),
                tx.getLiters(),
                tx.getPricePerLiter(),
                tx.getDate()
        );
    }

    /** Розбирає один CSV-рядок у порядку відсортованих полів експорту (date, fuel, liters, price, station). */
    public static FuelTransactionRecord fromCsv(String line) throws DataStorageException {
        List<String> fields = CsvParser.parse(line);
        return fromFields(fields);
    }

    /** Відновлює запис із п'яти розібраних CSV-полів (у порядку: date, fuel, liters, price, station). */
    public static FuelTransactionRecord fromFields(List<String> fields) throws DataStorageException {
        if (fields == null || fields.size() != 5) {
            throw new DataStorageException(
                    "Очікується 5 полів CSV для FuelTransactionRecord, отримано: " + (fields == null ? 0 : fields.size()));
        }
        try {
            LocalDate parsedDate = LocalDate.parse(fields.get(0).trim());
            FuelKind parsedFuel = FuelKind.valueOf(fields.get(1).trim());
            double parsedLiters = Double.parseDouble(fields.get(2).trim());
            double parsedPrice = Double.parseDouble(fields.get(3).trim());
            String parsedStation = fields.get(4);
            return new FuelTransactionRecord(parsedStation, parsedFuel, parsedLiters, parsedPrice, parsedDate);
        } catch (DateTimeParseException | IllegalArgumentException exception) {
            throw new DataStorageException("Некоректні значення полів транзакції у CSV: " + fields, exception);
        }
    }

    public String station() { return station; }
    public FuelKind fuel() { return fuel; }
    public double liters() { return liters; }
    public double price() { return price; }
    public LocalDate date() { return date; }

    /** Заглушка фіналізатора для уникнення попереджень SpotBugs (CT_CONSTRUCTOR_THROW). */
    @Override
    @SuppressWarnings("removal")
    protected void finalize() throws Throwable {
        if (this.station == null) {
            super.finalize();
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FuelTransactionRecord that)) {
            return false;
        }
        return Double.compare(that.liters, liters) == 0
                && Double.compare(that.price, price) == 0
                && station.equals(that.station)
                && fuel == that.fuel
                && date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(station, fuel, liters, price, date);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %.2f л | %.2f грн | %s", station, fuel, liters, price, date);
    }
}