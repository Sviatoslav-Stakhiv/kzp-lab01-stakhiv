package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Універсальний рефлексивний CSV-експортер із підтримкою UTF-8 та екранування спецсимволів. */
public final class CsvExporter {

    private CsvExporter() {
    }

    /**
     * Експортує анотовані {@link CsvColumn} поля записів у CSV-файл із кодуванням UTF-8.
     *
     * @param <T>     тип об'єктів для експорту
     * @param path    шлях до вихідного CSV-файлу
     * @param type    клас об'єктів (потрібен також для формування заголовка при порожньому списку)
     * @param records список записів для запису
     * @throws DataStorageException якщо клас не має анотованих полів, доступ обмежено або сталася помилка I/O
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        Objects.requireNonNull(path, "Шлях до CSV не може бути null");
        Objects.requireNonNull(type, "Клас записів не може бути null");
        Objects.requireNonNull(records, "Список записів не може бути null");

        List<Field> fields = annotatedFields(type);
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас " + type.getSimpleName() + " не містить полів із @CsvColumn");
        }

        String header = fields.stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","));

        StringBuilder csv = new StringBuilder(header).append(System.lineSeparator());

        for (T record : records) {
            if (record == null) {
                throw new DataStorageException("Список для експорту містить null-запис");
            }
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                try {
                    values.add(escape(field.get(record)));
                } catch (IllegalAccessException exception) {
                    throw new DataStorageException(
                            "Не вдалося прочитати значення поля " + field.getName(), exception);
                }
            }
            csv.append(String.join(",", values)).append(System.lineSeparator());
        }

        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                    path,
                    csv.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            throw new DataStorageException("Не вдалося записати CSV-файл: " + path, exception);
        }
    }

    private static <T> List<Field> annotatedFields(Class<T> type) throws DataStorageException {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            fields.addAll(Arrays.stream(current.getDeclaredFields())
                    .filter(field -> field.isAnnotationPresent(CsvColumn.class))
                    .toList());
        }
        fields.sort(Comparator.comparing(Field::getName));
        for (Field field : fields) {
            if (!field.trySetAccessible()) {
                throw new DataStorageException("Немає доступу до анотованого поля " + field.getName());
            }
        }
        return List.copyOf(fields);
    }

    private static String escape(Object value) {
        String text = Objects.toString(value, "");
        boolean needsQuotes = text.contains(",")
                || text.contains("\"")
                || text.contains("\r")
                || text.contains("\n");
        return needsQuotes
                ? "\"" + text.replace("\"", "\"\"") + "\""
                : text;
    }
}