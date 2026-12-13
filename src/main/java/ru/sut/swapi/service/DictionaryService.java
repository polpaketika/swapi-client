package ru.sut.swapi.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.swapi.exception.SwapiException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Сервис для загрузки и поиска разрешенных запросов в словаре приложения.
 */
public class DictionaryService {

    private static final Logger logger = LogManager.getLogger(DictionaryService.class);
    private final Map<String, String> dictionary = new LinkedHashMap<>();

    /**
     * Загружает словарь доступных запросов из файла ресурсов.
     *
     * @param resourceName имя файла словаря в каталоге resources
     * @throws SwapiException если файл словаря не найден или поврежден
     */
    public DictionaryService(String resourceName) throws SwapiException {
        loadDictionary(resourceName);
    }

    /**
     * Считывает пары «запрос=эндпоинт» из текстового файла ресурсов.
     *
     * @param resourceName имя файла в ресурсах
     * @throws SwapiException при ошибке чтения файла
     */
    private void loadDictionary(String resourceName) throws SwapiException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourceName);
        if (inputStream == null) {
            logger.error("Файл словаря {} не найден в ресурсах", resourceName);
            throw new SwapiException("Файл словаря не найден: " + resourceName);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#") && line.contains("="))
                    .forEach(line -> {
                        String[] parts = line.split("=", 2);
                        dictionary.put(parts[0].trim().toLowerCase(), parts[1].trim());
                    });
            logger.info("Словарь успешно загружен. Доступно записей: {}", dictionary.size());
        } catch (IOException e) {
            logger.error("Ошибка при чтении файла словаря", e);
            throw new SwapiException("Ошибка чтения словаря запросов", e);
        }
    }

    /**
     * Ищет эндпоинт API по пользовательскому запросу с использованием Stream API.
     *
     * @param userQuery строка запроса, введенная пользователем
     * @return Optional с относительным путем ресурса API (например, "people/1")
     */
    public Optional<String> findEndpoint(String userQuery) {
        if (userQuery == null || userQuery.isBlank()) {
            return Optional.empty();
        }
        String normalized = userQuery.trim().toLowerCase();
        return dictionary.entrySet().stream()
                .filter(entry -> entry.getKey().equals(normalized))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    /**
     * Возвращает отформатированный список всех доступных запросов из словаря.
     *
     * @return список ключей словаря с указанием категории (персонаж или планета)
     */
    public List<String> getAvailableQueries() {
        return dictionary.entrySet().stream()
                .map(entry -> {
                    String category = entry.getValue().startsWith("people") ? "Персонаж" : "Планета";
                    return String.format(" - %s [%s]", entry.getKey(), category);
                })
                .collect(Collectors.toList());
    }

    /**
     * Возвращает количество записей в словаре.
     *
     * @return размер словаря
     */
    public int size() {
        return dictionary.size();
    }
}
