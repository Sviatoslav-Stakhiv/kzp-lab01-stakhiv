package ua.lpnu.kzp;

/** Повідомляє про помилку зберігання, формату CSV, файлової системи або рефлексії. */
public class DataStorageException extends Exception {

    /** Створює виняток із пояснювальним повідомленням. */
    public DataStorageException(String message) {
        super(message);
    }

    /** Створює виняток із повідомленням та збереженою першопричиною. */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}