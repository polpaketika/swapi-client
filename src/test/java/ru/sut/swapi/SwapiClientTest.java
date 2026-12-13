package ru.sut.swapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.sut.swapi.dto.PersonDto;
import ru.sut.swapi.dto.PlanetDto;
import ru.sut.swapi.exception.SwapiException;
import ru.sut.swapi.service.DictionaryService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты для проверки работы словаря и десериализации DTO-моделей.
 */
class SwapiClientTest {

    @Test
    void testDictionaryLoadAndSearch() throws SwapiException {
        DictionaryService service = new DictionaryService("dictionary.txt");
        assertTrue(service.size() >= 15 && service.size() <= 50,
                "Количество записей в словаре должно быть от 15 до 50");

        Optional<String> yoda = service.findEndpoint("Йода");
        assertTrue(yoda.isPresent());
        assertEquals("people/20", yoda.get());

        Optional<String> tatooine = service.findEndpoint("TATOOINE");
        assertTrue(tatooine.isPresent());
        assertEquals("planets/1", tatooine.get());
    }

    @Test
    void testDictionaryUnknownQuery() throws SwapiException {
        DictionaryService service = new DictionaryService("dictionary.txt");
        assertTrue(service.findEndpoint("Неизвестный персонаж").isEmpty());
        assertTrue(service.findEndpoint("").isEmpty());
    }

    @Test
    void testPersonDtoDeserialization() throws Exception {
        String sampleJson = "{\"name\":\"Luke Skywalker\",\"height\":\"172\",\"mass\":\"77\",\"birth_year\":\"19BBY\",\"gender\":\"male\"}";
        ObjectMapper mapper = new ObjectMapper();
        PersonDto person = mapper.readValue(sampleJson, PersonDto.class);

        assertEquals("Luke Skywalker", person.getName());
        assertEquals("172", person.getHeight());
        assertEquals("19BBY", person.getBirthYear());
    }

    @Test
    void testPlanetDtoDeserialization() throws Exception {
        String sampleJson = "{\"name\":\"Tatooine\",\"climate\":\"arid\",\"terrain\":\"desert\",\"population\":\"200000\"}";
        ObjectMapper mapper = new ObjectMapper();
        PlanetDto planet = mapper.readValue(sampleJson, PlanetDto.class);

        assertEquals("Tatooine", planet.getName());
        assertEquals("arid", planet.getClimate());
        assertEquals("desert", planet.getTerrain());
    }
}
