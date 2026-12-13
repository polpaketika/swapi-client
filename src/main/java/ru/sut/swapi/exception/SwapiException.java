package ru.sut.swapi.exception;

/**
 * Пользовательское исключение для обработки ошибок при работе с SWAPI и словарем запросов.
 */
public class SwapiException extends Exception {

    /**
     * Создает новое исключение с заданным сообщением об ошибке.
     *
     * @param message описание причины ошибки
     */
    public SwapiException(String message) {
        super(message);
    }

    /**
     * Создает новое исключение с заданным сообщением и исходной причиной.
     *
     * @param message описание причины ошибки
     * @param cause   исходное исключение
     */
    public SwapiException(String message, Throwable cause) {
        super(message, cause);
    }
}
