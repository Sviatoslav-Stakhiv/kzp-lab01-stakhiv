package ua.lpnu.kzp;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Набір чистих потокових запитів (Stream API) для обробки транзакцій заправки (Варіант 24). */
public final class FuelQueries {

    /** Поріг об'єму пального в літрах для фільтрації великих заправок. */
    public static final double LITERS_THRESHOLD = 30.0;

    private FuelQueries() {
    }

    /** 1. filter: відбирає транзакції, де кількість літрів строго перевищує поріг (30.0 л). */
    public static List<FuelTransaction> filterLitersAboveThreshold(List<FuelTransaction> transactions) {
        return streamOf(transactions)
                .filter(t -> t.getLiters() > LITERS_THRESHOLD)
                .toList();
    }

    /** 2. map: повертає список текстових назв колонок для переданих транзакцій. */
    public static List<String> mapColumnNames(List<FuelTransaction> transactions) {
        return streamOf(transactions)
                .map(t -> "Колонка " + t.getColumn())
                .toList();
    }

    /** 3. groupingBy: обчислює сумарний виторг (грн) за кожним видом пального. */
    public static Map<FuelKind, Double> revenueByFuelKind(List<FuelTransaction> transactions) {
        return streamOf(transactions)
                .collect(Collectors.groupingBy(
                        FuelTransaction::getKind,
                        () -> new EnumMap<>(FuelKind.class),
                        Collectors.summingDouble(FuelTransaction::calculateCost)
                ));
    }

    /** 4. summarizingDouble: повертає зведену статистику ціни за літр пального. */
    public static DoubleSummaryStatistics pricePerLiterStatistics(List<FuelTransaction> transactions) {
        return streamOf(transactions)
                .collect(Collectors.summarizingDouble(FuelTransaction::getPricePerLiter));
    }

    /** 5. sorted + limit: повертає top-N транзакцій за кількістю літрів (спадання) та датою (зростання). */
    public static List<FuelTransaction> topByLitersAndDate(List<FuelTransaction> transactions, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт N не може бути від'ємним");
        }
        Comparator<FuelTransaction> byLitersDescThenDateAsc = Comparator
                .comparingDouble(FuelTransaction::getLiters)
                .reversed()
                .thenComparing(FuelTransaction::getDate);

        return streamOf(transactions)
                .sorted(byLitersDescThenDateAsc)
                .limit(limit)
                .toList();
    }

    /** Optional-пошук: знаходить першу транзакцію за номером колонки та датою. */
    public static Optional<FuelTransaction> findByColumnAndDate(
            List<FuelTransaction> transactions, int column, LocalDate date) {
        Objects.requireNonNull(date, "Дата пошуку не може бути null");
        return streamOf(transactions)
                .filter(t -> t.getColumn() == column && t.getDate().equals(date))
                .findFirst();
    }

    private static Stream<FuelTransaction> streamOf(List<FuelTransaction> transactions) {
        return Objects.requireNonNull(transactions, "Список транзакцій не може бути null").stream();
    }
}