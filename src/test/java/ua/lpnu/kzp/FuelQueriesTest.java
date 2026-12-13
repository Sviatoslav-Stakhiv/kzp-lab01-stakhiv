package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FuelQueriesTest {

    private final List<FuelTransaction> sample = List.of(
            new DieselTransaction(LocalDate.of(2026, 10, 15), 1, 40.5, 52.0, true),   // > 30
            new PetrolTransaction(LocalDate.of(2026, 10, 15), 2, 25.0, 55.5, false),  // < 30
            new DieselTransaction(LocalDate.of(2026, 10, 16), 3, 150.0, 52.0, true),  // > 30 (знижка 5%)
            new PetrolTransaction(LocalDate.of(2026, 10, 17), 1, 30.0, 56.0, true),   // == 30 (межа фільтра!)
            new DieselTransaction(LocalDate.of(2026, 10, 14), 2, 65.0, 51.5, false),  // > 30 (65 л, пізніша дата)
            new PetrolTransaction(LocalDate.of(2026, 10, 12), 4, 65.0, 54.0, true)    // > 30 (65 л, раніша дата)
    );

    @Test
    void filtersStrictlyAboveThreshold() {
        List<FuelTransaction> filtered = FuelQueries.filterLitersAboveThreshold(sample);
        assertEquals(4, filtered.size());
    }

    @Test
    void mapsColumnNames() {
        List<String> columns = FuelQueries.mapColumnNames(sample);
        assertEquals(List.of("Колонка 1", "Колонка 2", "Колонка 3", "Колонка 1", "Колонка 2", "Колонка 4"), columns);
    }

    @Test
    void groupsRevenueByFuelKind() {
        Map<FuelKind, Double> revenue = FuelQueries.revenueByFuelKind(sample);
        double expectedPetrol = (25.0 * 55.5) + (30.0 * 56.0 * 0.98) + (65.0 * 54.0 * 0.98);
        double expectedDiesel = (40.5 * 52.0) + (150.0 * 52.0 * 0.95) + (65.0 * 51.5);

        assertEquals(expectedPetrol, revenue.get(FuelKind.PETROL), 0.01);
        assertEquals(expectedDiesel, revenue.get(FuelKind.DIESEL), 0.01);
    }

    @Test
    void summarizesPricePerLiterAndMatchesLegacyLoop() {
        DoubleSummaryStatistics stats = FuelQueries.pricePerLiterStatistics(sample);
        double legacySum = 0.0;
        for (FuelTransaction t : sample) {
            legacySum += t.getPricePerLiter();
        }
        assertEquals(6, stats.getCount());
        assertEquals(51.5, stats.getMin(), 0.001);
        assertEquals(56.0, stats.getMax(), 0.001);
        assertEquals(legacySum, stats.getSum(), 0.001);
    }

    @Test
    void sortsTopByLitersDescAndDateAscWithEdgeLimits() {
        List<FuelTransaction> top5 = FuelQueries.topByLitersAndDate(sample, 5);
        assertEquals(5, top5.size());
        assertEquals(150.0, top5.get(0).getLiters());
        assertEquals(LocalDate.of(2026, 10, 12), top5.get(1).getDate());
        assertEquals(LocalDate.of(2026, 10, 14), top5.get(2).getDate());

        assertTrue(FuelQueries.topByLitersAndDate(sample, 0).isEmpty());
        assertEquals(6, FuelQueries.topByLitersAndDate(sample, 100).size());
        assertThrows(IllegalArgumentException.class, () -> FuelQueries.topByLitersAndDate(sample, -1));
    }

    @Test
    void findsByColumnAndDateOrReturnsEmptyOptional() {
        Optional<FuelTransaction> found = FuelQueries.findByColumnAndDate(sample, 3, LocalDate.of(2026, 10, 16));
        assertTrue(found.isPresent());
        assertEquals(150.0, found.get().getLiters());

        Optional<FuelTransaction> missing = FuelQueries.findByColumnAndDate(sample, 99, LocalDate.of(2026, 1, 1));
        assertTrue(missing.isEmpty());
    }

    @Test
    void handlesEmptyInputAndDoesNotMutateSource() {
        List<FuelTransaction> copy = List.copyOf(sample);
        FuelQueries.topByLitersAndDate(sample, 3);
        assertEquals(copy, sample);

        assertTrue(FuelQueries.filterLitersAboveThreshold(List.of()).isEmpty());
        assertEquals(0, FuelQueries.pricePerLiterStatistics(List.of()).getCount());
        assertTrue(FuelQueries.findByColumnAndDate(List.of(), 1, LocalDate.of(2026, 10, 15)).isEmpty());
    }
}