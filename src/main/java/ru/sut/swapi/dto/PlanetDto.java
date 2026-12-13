package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO-класс для десериализации JSON-ответа с информацией о планете из SWAPI.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlanetDto {

    private String name;

    @JsonProperty("rotation_period")
    private String rotationPeriod;

    @JsonProperty("orbital_period")
    private String orbitalPeriod;

    private String diameter;
    private String climate;
    private String gravity;
    private String terrain;
    private String population;
    private List<String> residents;

    /**
     * Конструктор по умолчанию для библиотеки Jackson.
     */
    public PlanetDto() {
    }

    /** @return название планеты */
    public String getName() { return name; }
    /** @param name название планеты */
    public void setName(String name) { this.name = name; }

    /** @return период вращения вокруг оси в часах */
    public String getRotationPeriod() { return rotationPeriod; }
    /** @param rotationPeriod период вращения */
    public void setRotationPeriod(String rotationPeriod) { this.rotationPeriod = rotationPeriod; }

    /** @return орбитальный период в днях */
    public String getOrbitalPeriod() { return orbitalPeriod; }
    /** @param orbitalPeriod орбитальный период */
    public void setOrbitalPeriod(String orbitalPeriod) { this.orbitalPeriod = orbitalPeriod; }

    /** @return диаметр планеты в километрах */
    public String getDiameter() { return diameter; }
    /** @param diameter диаметр планеты */
    public void setDiameter(String diameter) { this.diameter = diameter; }

    /** @return тип климата */
    public String getClimate() { return climate; }
    /** @param climate тип климата */
    public void setClimate(String climate) { this.climate = climate; }

    /** @return уровень гравитации */
    public String getGravity() { return gravity; }
    /** @param gravity уровень гравитации */
    public void setGravity(String gravity) { this.gravity = gravity; }

    /** @return тип ландшафта */
    public String getTerrain() { return terrain; }
    /** @param terrain тип ландшафта */
    public void setTerrain(String terrain) { this.terrain = terrain; }

    /** @return численность населения */
    public String getPopulation() { return population; }
    /** @param population численность населения */
    public void setPopulation(String population) { this.population = population; }

    /** @return список URL известных жителей */
    public List<String> getResidents() { return residents; }
    /** @param residents список URL жителей */
    public void setResidents(List<String> residents) { this.residents = residents; }

    /**
     * Формирует читаемое текстовое представление информации о планете.
     *
     * @return отформатированная строка с характеристиками планеты
     */
    public String toFormattedString() {
        return String.format(
                "=== ПЛАНЕТА ===%n" +
                        "Название: %s%n" +
                        "Климат: %s%n" +
                        "Ландшафт: %s%n" +
                        "Гравитация: %s%n" +
                        "Диаметр: %s км | Население: %s%n" +
                        "Период вращения: %s ч | Орбитальный период: %s дн.%n" +
                        "Известных персонажей с планеты: %d",
                name, climate, terrain, gravity, diameter, population,
                rotationPeriod, orbitalPeriod, (residents != null ? residents.size() : 0)
        );
    }
}
