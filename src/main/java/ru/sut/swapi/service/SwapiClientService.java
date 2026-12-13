package ru.sut.swapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.swapi.dto.PersonDto;
import ru.sut.swapi.dto.PlanetDto;
import ru.sut.swapi.exception.SwapiException;

import java.util.List;

/**
 * Клиентский сервис для выполнения REST-запросов к SWAPI через RestAssured
 * и преобразования JSON-ответов в DTO при помощи Jackson.
 */
public class SwapiClientService {

    private static final Logger logger = LogManager.getLogger(SwapiClientService.class);
    private static final List<String> API_MIRRORS = List.of(
            "https://" + "py4e.com",
            "https://" + "swapi.dev/api/"
    );


    private final ObjectMapper objectMapper;

    /**
     * Инициализирует клиентский сервис и настраивает парсер JSON.
     */
    public SwapiClientService() {
        this.objectMapper = new ObjectMapper();
        RestAssured.useRelaxedHTTPSValidation();
    }

    /**
     * Выполняет GET-запрос к API по указанному относительному пути с перебором зеркал.
     *
     * @param endpoint относительный путь ресурса (например, "people/1")
     * @return тело ответа сервера в формате JSON
     * @throws SwapiException если ни один из серверов API не вернул корректный ответ
     */
    public String fetchJson(String endpoint) throws SwapiException {
        for (String baseUrl : API_MIRRORS) {
            String fullUrl = baseUrl + endpoint + "/";
            try {
                logger.info("Отправка GET-запроса: {}", fullUrl);
                Response response = RestAssured.given()
                        .header("Accept", "application/json")
                        .get(fullUrl);

                if (response.getStatusCode() == 200) {
                    logger.info("Успешный ответ (HTTP 200) от {}", fullUrl);
                    return response.getBody().asString();
                }
                logger.warn("Сервер {} вернул статус {}", fullUrl, response.getStatusCode());
            } catch (Exception e) {
                logger.warn("Не удалось подключиться к {}: {}", fullUrl, e.getMessage());
            }
        }
        throw new SwapiException("Не удалось получить данные от серверов SWAPI. Проверьте подключение к интернету.");
    }

    /**
     * Получает данные о персонаже, включая название его родной планеты.
     *
     * @param endpoint относительный путь персонажа (например, "people/1")
     * @return форматированная строка с информацией о персонаже
     * @throws SwapiException при сетевой ошибке или ошибке разбора JSON
     */
    public String getPersonInfo(String endpoint) throws SwapiException {
        String json = fetchJson(endpoint);
        try {
            PersonDto person = objectMapper.readValue(json, PersonDto.class);
            String homeworldName = resolvePlanetName(person.getHomeworld());
            return person.toFormattedString(homeworldName);
        } catch (JsonProcessingException e) {
            logger.error("Ошибка десериализации PersonDto", e);
            throw new SwapiException("Ошибка обработки JSON-ответа о персонаже", e);
        }
    }

    /**
     * Получает данные о планете по ее относительном пути.
     *
     * @param endpoint относительный путь планеты (например, "planets/1")
     * @return форматированная строка с характеристиками планеты
     * @throws SwapiException при сетевой ошибке или ошибке разбора JSON
     */
    public String getPlanetInfo(String endpoint) throws SwapiException {
        String json = fetchJson(endpoint);
        try {
            PlanetDto planet = objectMapper.readValue(json, PlanetDto.class);
            return planet.toFormattedString();
        } catch (JsonProcessingException e) {
            logger.error("Ошибка десериализации PlanetDto", e);
            throw new SwapiException("Ошибка обработки JSON-ответа о планете", e);
        }
    }

    /**
     * Выполняет дополнительный REST-запрос по URL родной планеты персонажа для получения ее названия.
     *
     * @param planetUrl полный URL планеты из поля homeworld
     * @return название планеты или "неизвестно" при сбое запроса
     */
    private String resolvePlanetName(String planetUrl) {
        if (planetUrl == null || planetUrl.isBlank()) {
            return "неизвестно";
        }
        try {
            String normalizedUrl = planetUrl.replace("http://", "https://");
            Response response = RestAssured.given()
                    .header("Accept", "application/json")
                    .get(normalizedUrl);
            if (response.getStatusCode() == 200) {
                PlanetDto planet = objectMapper.readValue(response.getBody().asString(), PlanetDto.class);
                return planet.getName();
            }
        } catch (Exception e) {
            logger.warn("Не удалось загрузить название родной планеты по ссылке {}", planetUrl);
        }
        return "неизвестно";
    }
}
