Лабораторна робота № 5: Параметризоване сховище, винятки й CSV-експорт у Java-проєкті
Предметна область (Варіант 24): Заправка (FuelTransaction, FuelTransactionRecord)

Версія продукту: 5.0.0

Стек технологій: Java 21, Maven Wrapper, JUnit 5.12.2, SpotBugs 4.9.7.0, Maven Shade Plugin 3.6.0, GitHub Actions (Ubuntu, Windows, macOS).

Опис реалізації
Проєкт продовжує розвиток наскрізного застосунку обліку транзакцій заправки:

Рефакторинг типу дати: поле date в усій поліморфній моделі (FuelTransaction, PetrolTransaction, DieselTransaction), фабриці TransactionFactory та потокових запитах FuelQueries переведено на java.time.LocalDate.

Параметризоване сховище (Repository<T>): типобезпечне сховище без raw types із методами add(T), all() (повертає незмінний знімок List.copyOf) та find(Predicate<? super T>).

Власний checked-виняток (DataStorageException): розширює Exception, має конструктори (String message) та (String message, Throwable cause) для збереження першопричини (IOException, DateTimeParseException, IllegalArgumentException, IllegalAccessException).

Анотація @CsvColumn та рефлексивний CsvExporter:

Анотація @CsvColumn(value) має @Retention(RetentionPolicy.RUNTIME) і @Target(ElementType.FIELD).

CsvExporter.write(Path, Class<T>, List<? extends T>) не прив'язаний до жодного конкретного класу, знаходить поля з @CsvColumn по всій ієрархії класів, сортує їх детерміновано за іменем Java-поля (Field::getName), екранує коми, подвійні лапки та перенесення рядків і записує файл у кодуванні StandardCharsets.UTF_8.

Документний CsvParser та round-trip відновлення:

Скінченний автомат (quoted / quoteClosed) розрізняє коми та перенесення рядка всередині й поза лапками.

FuelTransactionRecord містить анотовані поля варіанта (station, fuel, liters, price, date -> CSV-заголовок дата,пальне,літри,ціна,колонка) та статичні методи fromCsv і fromFields.

Збірка, перевірка та запуск
Bash
# Запуск тестів і статичного аналізу SpotBugs
./mvnw clean verify

# Збірка виконуваного JAR
./mvnw package

# Запуск застосунку
java -jar target/lab01-5.0.0.jar
(У Windows використовуйте .\mvnw.cmd замість ./mvnw.)
17. Висновки
У межах лабораторної роботи № 5 завершено підсистему типізованого зберігання та експорту даних у проєкті обліку транзакцій заправки. Згенерований у кодуванні UTF-8 CSV-файл має стабільну структуру стовпців (дата,пальне,літри,ціна,колонка), коректно екранує спеціальні символи та пройшов перевірку відновлення round-trip. Це робить його надійним стандартизованим вхідним файлом для подальшої інтеграції з наступним програмним модулем аналітики чи візуалізації.