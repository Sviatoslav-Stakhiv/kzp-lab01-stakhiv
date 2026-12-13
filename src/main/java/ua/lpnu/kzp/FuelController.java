package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Контролер обробки транзакцій заправки, агрегації звіту та CSV-експорту. */
public class FuelController {

    public void run(AppArguments args) {
        Path input = Path.of(args.inputPath());
        Path output = Path.of(args.outputPath());

        List<String> lines;
        try {
            lines = Files.readAllLines(input, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.printf(Locale.ROOT, "Помилка читання файлу: %s%n", e.getMessage());
            return;
        }

        Repository<FuelTransaction> repository = new Repository<>();
        List<String> errors = new ArrayList<>();

        for (int index = 0; index < lines.size(); index++) {
            try {
                FuelTransaction transaction = TransactionFactory.fromCsv(lines.get(index));
                repository.add(transaction);
            } catch (IllegalArgumentException exception) {
                errors.add(String.format(Locale.ROOT, "Рядок %d: %s", index + 1, exception.getMessage()));
            }
        }

        List<FuelTransaction> transactions = repository.all();
        double totalLiters = transactions.stream().mapToDouble(FuelTransaction::getLiters).sum();
        double totalCost = transactions.stream().mapToDouble(FuelTransaction::calculateCost).sum();
        double avgPrice = totalLiters == 0 ? 0 : totalCost / totalLiters;

        FuelSummary summary = new FuelSummary(transactions.size(), totalLiters, totalCost, avgPrice);
        writeReport(summary, errors, output);

        Path csvOutput = Path.of("target", "fuel-records.csv");
        exportAndVerifyRoundTrip(transactions, csvOutput);
    }

    private void exportAndVerifyRoundTrip(List<FuelTransaction> transactions, Path csvOutput) {
        List<FuelTransactionRecord> records = transactions.stream()
                .map(FuelTransactionRecord::fromTransaction)
                .toList();
        try {
            CsvExporter.write(csvOutput, FuelTransactionRecord.class, records);
            String csvContent = Files.readString(csvOutput, StandardCharsets.UTF_8);
            List<List<String>> rows = CsvParser.parseDocument(csvContent);
            List<FuelTransactionRecord> restored = new ArrayList<>();
            for (int i = 1; i < rows.size(); i++) {
                restored.add(FuelTransactionRecord.fromFields(rows.get(i)));
            }
            System.out.printf(Locale.ROOT, "CSV-експорт: %s (round-trip: %b)%n",
                    csvOutput, records.equals(restored));
        } catch (DataStorageException | IOException exception) {
            System.out.printf(Locale.ROOT, "Помилка CSV-експорту: %s%n", exception.getMessage());
        }
    }

    private void writeReport(FuelSummary summary, List<String> errors, Path output) {
        StringBuilder report = new StringBuilder();
        report.append(String.format(Locale.ROOT, "Коректних записів: %d%n", summary.validCount()));
        report.append(String.format(Locale.ROOT, "Загальна кількість літрів: %.2f%n", summary.totalLiters()));
        report.append(String.format(Locale.ROOT, "Загальна вартість: %.2f%n", summary.totalCost()));
        report.append(String.format(Locale.ROOT, "Середня ціна літра: %.2f%n", summary.averagePrice()));
        report.append(String.format(Locale.ROOT, "Помилок: %d%n", errors.size()));

        System.out.print(report);
        errors.forEach(System.out::println);

        try {
            Path parentDir = output.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }
            Files.writeString(output, report.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.printf(Locale.ROOT, "Помилка запису файлу: %s%n", e.getMessage());
        }
    }
}