package ru.sut.swapi;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.swapi.exception.SwapiException;
import ru.sut.swapi.service.DictionaryService;
import ru.sut.swapi.service.SwapiClientService;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Scanner;

/**
 * Главный класс консольного приложения для взаимодействия с онлайн-библиотекой SWAPI.
 */
public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);
    private static final String DICTIONARY_FILE = "dictionary.txt";

    /**
     * Точка входа в приложение. Запускает интерактивный консольный цикл обработки запросов пользователя.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        logger.info("Запуск приложения SWAPI Client");
        try {
            DictionaryService dictionaryService = new DictionaryService(DICTIONARY_FILE);
            SwapiClientService clientService = new SwapiClientService();
            runConsoleLoop(dictionaryService, clientService);
        } catch (SwapiException e) {
            logger.fatal("Критическая ошибка инициализации приложения: {}", e.getMessage());
            System.err.println("Ошибка запуска приложения: " + e.getMessage());
        }
    }

    /**
     * Обрабатывает команды пользователя в цикле до ввода команды выхода.
     *
     * @param dictionaryService сервис словаря допустимых запросов
     * @param clientService     сервис выполнения REST-запросов
     */
    private static void runConsoleLoop(DictionaryService dictionaryService, SwapiClientService clientService) {
        printWelcomeMessage();
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.print("\nВведите запрос (или команду list / exit): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("выход")) {
                    logger.info("Завершение работы приложения по команде пользователя");
                    System.out.println("Работа программы завершена.");
                    break;
                }

                if (input.equalsIgnoreCase("list") || input.equalsIgnoreCase("словарь")) {
                    printDictionary(dictionaryService);
                    continue;
                }

                processQuery(input, dictionaryService, clientService);
            }
        }
    }

    /**
     * Выполняет поиск запроса в словаре и отображает полученные из API сведения.
     *
     * @param query             текст запроса пользователя
     * @param dictionaryService сервис словаря
     * @param clientService     клиентский сервис SWAPI
     */
    private static void processQuery(String query, DictionaryService dictionaryService, SwapiClientService clientService) {
        Optional<String> endpointOpt = dictionaryService.findEndpoint(query);
        if (endpointOpt.isEmpty()) {
            logger.warn("Запрос отсутствует в словаре: '{}'", query);
            System.out.println("Ошибка: запрос '" + query + "' не найден в словаре. Введите 'list' для просмотра доступных вариантов.");
            return;
        }

        String endpoint = endpointOpt.get();
        try {
            String result = endpoint.startsWith("people")
                    ? clientService.getPersonInfo(endpoint)
                    : clientService.getPlanetInfo(endpoint);
            System.out.println("\n" + result);
        } catch (SwapiException e) {
            logger.error("Ошибка выполнения запроса '{}': {}", query, e.getMessage());
            System.out.println("Ошибка при обращении к API: " + e.getMessage());
        }
    }

    /**
     * Выводит в консоль приветственное сообщение и инструкцию по работе.
     */
    private static void printWelcomeMessage() {
        System.out.println("====================================================");
        System.out.println("   Информационно-справочная система Star Wars API   ");
        System.out.println("====================================================");
        System.out.println("Доступные команды:");
        System.out.println(" - list (или словарь) : показать список доступных запросов");
        System.out.println(" - <имя/планета>      : получить данные (например: Йода, Татуин, Luke Skywalker)");
        System.out.println(" - exit (или выход)   : завершить работу");
    }

    /**
     * Выводит в консоль все доступные запросы из словаря.
     *
     * @param dictionaryService сервис словаря
     */
    private static void printDictionary(DictionaryService dictionaryService) {
        System.out.println("\nДоступные запросы в словаре (" + dictionaryService.size() + " шт.):");
        dictionaryService.getAvailableQueries().forEach(System.out::println);
    }
}
