package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FuelTransactionTest {

    @Test
    void subtypesCalculateCostDifferently() {
        LocalDate date = LocalDate.of(2026, 10, 15);
        FuelTransaction petrol = new PetrolTransaction(date, 1, 150, 50.0, true); // Знижка 2%
        FuelTransaction diesel = new DieselTransaction(date, 1, 150, 50.0, true); // Знижка 5%

        assertNotEquals(petrol.calculateCost(), diesel.calculateCost());
        assertEquals(7350.0, petrol.calculateCost(), 0.001); // 150 * 50 * 0.98
        assertEquals(7125.0, diesel.calculateCost(), 0.001); // 150 * 50 * 0.95
    }

    @Test
    void equalObjectsHaveOneSetEntry() {
        LocalDate date = LocalDate.of(2026, 10, 15);
        Set<FuelTransaction> items = new HashSet<>();
        items.add(new PetrolTransaction(date, 1, 50, 50.0, false));
        items.add(new PetrolTransaction(date, 1, 50, 50.0, false));

        assertEquals(1, items.size());
    }

    @Test
    void subtypeRejectsInvalidSpecificValue() {
        LocalDate date = LocalDate.of(2026, 10, 15);
        assertThrows(IllegalArgumentException.class,
                () -> new DieselTransaction(date, 1, 50, -50.0, false));
    }

    @Test
    void factoryRejectsInvalidFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionFactory.fromCsv("Газ;50;50;2026-10-15;1;false"));
        assertThrows(IllegalArgumentException.class,
                () -> TransactionFactory.fromCsv("Бензин;50;50;15.10.2026;1;false"));
    }
}