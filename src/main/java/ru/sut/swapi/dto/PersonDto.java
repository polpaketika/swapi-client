package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO-класс для десериализации JSON-ответа с информацией о персонаже из SWAPI.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PersonDto {

    private String name;
    private String height;
    private String mass;

    @JsonProperty("hair_color")
    private String hairColor;

    @JsonProperty("eye_color")
    private String eyeColor;

    @JsonProperty("birth_year")
    private String birthYear;

    private String gender;
    private String homeworld;
    private List<String> films;

    /**
     * Конструктор по умолчанию для библиотеки Jackson.
     */
    public PersonDto() {
    }

    /** @return имя персонажа */
    public String getName() { return name; }
    /** @param name имя персонажа */
    public void setName(String name) { this.name = name; }

    /** @return рост персонажа в сантиметрах */
    public String getHeight() { return height; }
    /** @param height рост персонажа */
    public void setHeight(String height) { this.height = height; }

    /** @return масса персонажа в килограммах */
    public String getMass() { return mass; }
    /** @param mass масса персонажа */
    public void setMass(String mass) { this.mass = mass; }

    /** @return цвет волос персонажа */
    public String getHairColor() { return hairColor; }
    /** @param hairColor цвет волос */
    public void setHairColor(String hairColor) { this.hairColor = hairColor; }

    /** @return цвет глаз персонажа */
    public String getEyeColor() { return eyeColor; }
    /** @param eyeColor цвет глаз */
    public void setEyeColor(String eyeColor) { this.eyeColor = eyeColor; }

    /** @return год рождения по летоисчислению ЗВ */
    public String getBirthYear() { return birthYear; }
    /** @param birthYear год рождения */
    public void setBirthYear(String birthYear) { this.birthYear = birthYear; }

    /** @return пол персонажа */
    public String getGender() { return gender; }
    /** @param gender пол персонажа */
    public void setGender(String gender) { this.gender = gender; }

    /** @return ссылка на родную планету */
    public String getHomeworld() { return homeworld; }
    /** @param homeworld ссылка на родную планету */
    public void setHomeworld(String homeworld) { this.homeworld = homeworld; }

    /** @return список URL фильмов с участием персонажа */
    public List<String> getFilms() { return films; }
    /** @param films список URL фильмов */
    public void setFilms(List<String> films) { this.films = films; }

    /**
     * Формирует читаемое текстовое представление информации о персонаже.
     *
     * @param homeworldName название родной планеты
     * @return отформатированная строка с данными персонажа
     */
    public String toFormattedString(String homeworldName) {
        return String.format(
                "=== ПЕРСОНАЖ ===%n" +
                        "Имя: %s%n" +
                        "Год рождения: %s%n" +
                        "Пол: %s%n" +
                        "Рост: %s см | Вес: %s кг%n" +
                        "Цвет волос: %s | Цвет глаз: %s%n" +
                        "Родная планета: %s%n" +
                        "Количество фильмов: %d",
                name, birthYear, gender, height, mass, hairColor, eyeColor,
                homeworldName, (films != null ? films.size() : 0)
        );
    }
}
