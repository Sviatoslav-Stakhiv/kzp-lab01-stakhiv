package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageExportTest {

    @TempDir
    Path temporaryDirectory;

    /** Допоміжний сторонній клас для перевірки універсальності рефлексивного експортера. */
    private static final class SensorSample {
        @CsvColumn("Код датчика")
        private final String sensorId;

        @CsvColumn("Показник")
        private final double reading;

        @SuppressWarnings("unused")
        private final String internalNote;

        private SensorSample(String sensorId, double reading, String internalNote) {
            this.sensorId = sensorId;
            this.reading = reading;
            this.internalNote = internalNote;
        }
    }

    /** Клас без анотованих полів для перевірки реакції експортера. */
    private static final class UnannotatedDummy {
        @SuppressWarnings("unused")
        private final int value = 42;
    }

    @Test
    void repositoryStoresItemsReturnsUnmodifiableSnapshotAndFilters() {
        Repository<FuelTransactionRecord> repository = new Repository<>();
        FuelTransactionRecord r1 = new FuelTransactionRecord(
                "Колонка 1", FuelKind.PETROL, 40.0, 55.0, LocalDate.of(2026, 10, 15));
        FuelTransactionRecord r2 = new FuelTransactionRecord(
                "Колонка 2", FuelKind.DIESEL, 120.0, 52.0, LocalDate.of(2026, 10, 16));

        repository.add(r1);
        repository.add(r2);

        List<FuelTransactionRecord> snapshot = repository.all();
        assertEquals(2, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(r1));

        List<FuelTransactionRecord> dieselOnly = repository.find(item -> item.fuel() == FuelKind.DIESEL);
        assertEquals(1, dieselOnly.size());
        assertEquals(r2, dieselOnly.get(0));
    }

    @Test
    void exportEscapesSpecialCharsAndRoundTripPreservesAllRecords() throws Exception {
        Repository<FuelTransactionRecord> repository = new Repository<>();
        repository.add(new FuelTransactionRecord(
                "Колонка 1", FuelKind.PETROL, 35.5, 55.5, LocalDate.of(2026, 10, 12)));
        repository.add(new FuelTransactionRecord(
                "Колонка 2, термінал \"Південь\"", FuelKind.DIESEL, 80.0, 52.0, LocalDate.of(2026, 10, 13)));
        repository.add(new FuelTransactionRecord(
                "Колонка 3\nСектор Б", FuelKind.PETROL, 20.0, 56.0, LocalDate.of(2026, 10, 14)));
        repository.add(new FuelTransactionRecord(
                "Колонка 4", FuelKind.DIESEL, 150.0, 51.5, LocalDate.of(2026, 10, 15)));
        repository.add(new FuelTransactionRecord(
                "Колонка 5", FuelKind.PETROL, 45.0, 54.5, LocalDate.of(2026, 10, 16)));

        List<FuelTransactionRecord> original = repository.all();
        Path csvPath = temporaryDirectory.resolve("fuel-transactions.csv");

        CsvExporter.write(csvPath, FuelTransactionRecord.class, original);

        String csvContent = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csvContent);

        // 1 заголовок + 5 логічних записів (попри перенесення рядка всередині 3-го запису)
        assertEquals(6, rows.size());
        assertEquals("дата,пальне,літри,ціна,колонка", String.join(",", rows.get(0)));
        assertTrue(csvContent.contains("\"Колонка 2, термінал \"\"Південь\"\"\""));
        assertTrue(csvContent.contains("\"Колонка 3\nСектор Б\""));

        List<FuelTransactionRecord> restored = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            restored.add(FuelTransactionRecord.fromFields(rows.get(i)));
        }

        assertEquals(original, restored);
    }

    @Test
    void exporterWorksGenericallyWithArbitraryAnnotatedClass() throws Exception {
        Path csvPath = temporaryDirectory.resolve("sensors.csv");
        List<SensorSample> samples = List.of(new SensorSample("T-01", 23.5, "приховане поле"));

        CsvExporter.write(csvPath, SensorSample.class, samples);

        String csv = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csv);

        // Поля сортуються за Java-іменами: reading ("Показник"), sensorId ("Код датчика")
        assertEquals(List.of("Показник", "Код датчика"), rows.get(0));
        assertEquals(List.of("23.5", "T-01"), rows.get(1));
    }

    @Test
    void handlesEmptyInputAndRejectsMalformedCsvOrUnannotatedClass() throws Exception {
        Path emptyCsvPath = temporaryDirectory.resolve("empty.csv");
        CsvExporter.write(emptyCsvPath, FuelTransactionRecord.class, List.of());

        String csv = Files.readString(emptyCsvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csv);
        assertEquals(1, rows.size());
        assertEquals(List.of("дата", "пальне", "літри", "ціна", "колонка"), rows.get(0));

        // Неправильна кількість полів
        assertThrows(DataStorageException.class,
                () -> FuelTransactionRecord.fromCsv("2026-10-15,PETROL,40.0"));

        // Невідомий enum або некоректна дата
        DataStorageException badValueEx = assertThrows(DataStorageException.class,
                () -> FuelTransactionRecord.fromCsv("2026-10-15,GAS,40.0,50.0,Колонка 1"));
        assertTrue(badValueEx.getCause() instanceof IllegalArgumentException);

        // Клас без @CsvColumn
        assertThrows(DataStorageException.class,
                () -> CsvExporter.write(emptyCsvPath, UnannotatedDummy.class, List.of()));
    }

    @Test
    void wrapsFileIoErrorWithCause() throws Exception {
        Path directoryInsteadOfFile = temporaryDirectory.resolve("not-a-file");
        Files.createDirectory(directoryInsteadOfFile);

        DataStorageException exception = assertThrows(DataStorageException.class,
                () -> CsvExporter.write(directoryInsteadOfFile, FuelTransactionRecord.class, List.of()));
        assertTrue(exception.getCause() instanceof IOException);
    }
}