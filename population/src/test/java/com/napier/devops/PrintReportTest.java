package com.napier.devops;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Tests for the print methods. Lab 06 style: null, empty, null inside the list, and a normal list.
 */
class PrintReportTest
{
    static App app;

    @BeforeAll
    static void init()
    {
        app = new App();
    }

    // country report

    // should not throw if the list is null
    @Test
    void printCountryReportNull()
    {
        assertDoesNotThrow(() -> app.printCountryReport(null),
                "Null country list should not throw");
    }

    // empty list should just print the header
    @Test
    void printCountryReportEmpty()
    {
        assertDoesNotThrow(() -> app.printCountryReport(new ArrayList<>()),
                "Empty country list should not throw");
    }

    // list with a null country in it should not throw
    @Test
    void printCountryReportContainsNull()
    {
        List<Country> countries = new ArrayList<>();
        countries.add(null);

        assertDoesNotThrow(() -> app.printCountryReport(countries),
                "Null country entry should not throw");
    }

    // one normal country
    @Test
    void printCountryReportNormal()
    {
        List<Country> countries = new ArrayList<>();
        countries.add(new Country("GBR", "United Kingdom", "Europe",
                "British Islands", 59623400L, "London"));

        assertDoesNotThrow(() -> app.printCountryReport(countries),
                "Single country report should not throw");
    }

    // more than one country
    @Test
    void printCountryReportMultiple()
    {
        List<Country> countries = new ArrayList<>();
        countries.add(new Country("CHN", "China", "Asia", "Eastern Asia", 1277558000L, "Peking"));
        countries.add(new Country("IND", "India", "Asia", "Southern and Central Asia", 1013662000L, "New Delhi"));
        countries.add(new Country("USA", "United States", "North America", "North America", 278357000L, "Washington"));

        assertDoesNotThrow(() -> app.printCountryReport(countries),
                "Multiple countries should not throw");
    }

    // mix of real countries and nulls
    @Test
    void printCountryReportMixedNull()
    {
        List<Country> countries = new ArrayList<>();
        countries.add(new Country("GBR", "United Kingdom", "Europe", "British Islands", 59623400L, "London"));
        countries.add(null);
        countries.add(new Country("FRA", "France", "Europe", "Western Europe", 59225700L, "Paris"));

        assertDoesNotThrow(() -> app.printCountryReport(countries),
                "Country list with mixed null entries should not throw");
    }

    // country with 0 population and no capital
    @Test
    void printCountryReportZeroPopulation()
    {
        List<Country> countries = new ArrayList<>();
        countries.add(new Country("ATA", "Antarctica", "Antarctica", "Antarctica", 0L, null));

        assertDoesNotThrow(() -> app.printCountryReport(countries),
                "Country with zero population and no capital should not throw");
    }

    // city report

    // null list
    @Test
    void printCityReportNull()
    {
        assertDoesNotThrow(() -> app.printCityReport(null),
                "Null city list should not throw");
    }

    // empty list
    @Test
    void printCityReportEmpty()
    {
        assertDoesNotThrow(() -> app.printCityReport(new ArrayList<>()),
                "Empty city list should not throw");
    }

    // null city in the list
    @Test
    void printCityReportContainsNull()
    {
        List<City> cities = new ArrayList<>();
        cities.add(null);

        assertDoesNotThrow(() -> app.printCityReport(cities),
                "Null city entry should not throw");
    }

    // one city
    @Test
    void printCityReportNormal()
    {
        List<City> cities = new ArrayList<>();
        cities.add(new City(1L, "London", "GBR", "United Kingdom", "England", 7285000L));

        assertDoesNotThrow(() -> app.printCityReport(cities),
                "Single city report should not throw");
    }

    // a few cities
    @Test
    void printCityReportMultiple()
    {
        List<City> cities = new ArrayList<>();
        cities.add(new City(1L, "Mumbai (Bombay)", "IND", "India", "Maharashtra", 10500000L));
        cities.add(new City(2L, "Seoul", "KOR", "South Korea", "Seoul", 9981619L));
        cities.add(new City(3L, "Sao Paulo", "BRA", "Brazil", "Sao Paulo", 9968485L));

        assertDoesNotThrow(() -> app.printCityReport(cities),
                "Multiple cities should not throw");
    }

    // nulls mixed in with real cities
    @Test
    void printCityReportMixedNull()
    {
        List<City> cities = new ArrayList<>();
        cities.add(null);
        cities.add(new City(1L, "London", "GBR", "United Kingdom", "England", 7285000L));
        cities.add(null);

        assertDoesNotThrow(() -> app.printCityReport(cities),
                "City list with mixed null entries should not throw");
    }

    // capital city report

    // null list
    @Test
    void printCapitalReportNull()
    {
        assertDoesNotThrow(() -> app.printCapitalReport(null),
                "Null capital list should not throw");
    }

    // empty list
    @Test
    void printCapitalReportEmpty()
    {
        assertDoesNotThrow(() -> app.printCapitalReport(new ArrayList<>()),
                "Empty capital list should not throw");
    }

    // null capital in the list
    @Test
    void printCapitalReportContainsNull()
    {
        List<City> capitals = new ArrayList<>();
        capitals.add(null);

        assertDoesNotThrow(() -> app.printCapitalReport(capitals),
                "Null capital entry should not throw");
    }

    // one capital
    @Test
    void printCapitalReportNormal()
    {
        List<City> capitals = new ArrayList<>();
        capitals.add(new City(1L, "London", "GBR", "United Kingdom", "England", 7285000L));

        assertDoesNotThrow(() -> app.printCapitalReport(capitals),
                "Single capital report should not throw");
    }

    // a couple of capitals
    @Test
    void printCapitalReportMultiple()
    {
        List<City> capitals = new ArrayList<>();
        capitals.add(new City(1L, "Seoul", "KOR", "South Korea", "Seoul", 9981619L));
        capitals.add(new City(2L, "Jakarta", "IDN", "Indonesia", "Jakarta Raya", 9604900L));

        assertDoesNotThrow(() -> app.printCapitalReport(capitals),
                "Multiple capitals should not throw");
    }

    // null mixed in
    @Test
    void printCapitalReportMixedNull()
    {
        List<City> capitals = new ArrayList<>();
        capitals.add(new City(1L, "London", "GBR", "United Kingdom", "England", 7285000L));
        capitals.add(null);

        assertDoesNotThrow(() -> app.printCapitalReport(capitals),
                "Capital list with mixed null entries should not throw");
    }

    // population report

    // null list
    @Test
    void printPopulationReportNull()
    {
        assertDoesNotThrow(() -> app.printPopulationReport(null),
                "Null population list should not throw");
    }

    // empty list
    @Test
    void printPopulationReportEmpty()
    {
        assertDoesNotThrow(() -> app.printPopulationReport(new ArrayList<>()),
                "Empty population list should not throw");
    }

    // null entry in the list
    @Test
    void printPopulationReportContainsNull()
    {
        List<Population> populations = new ArrayList<>();
        populations.add(null);

        assertDoesNotThrow(() -> app.printPopulationReport(populations),
                "Null population entry should not throw");
    }

    // one continent
    @Test
    void printPopulationReportNormal()
    {
        List<Population> populations = new ArrayList<>();
        populations.add(new Population("Europe", 730074600L, 200000000L, 27.4,
                530074600L, 72.6));

        assertDoesNotThrow(() -> app.printPopulationReport(populations),
                "Single population entry should not throw");
    }

    // a few continents
    @Test
    void printPopulationReportMultiple()
    {
        List<Population> populations = new ArrayList<>();
        populations.add(new Population("Asia", 3705025700L, 1500000000L, 40.5, 2205025700L, 59.5));
        populations.add(new Population("Europe", 730074600L, 200000000L, 27.4, 530074600L, 72.6));
        populations.add(new Population("Africa", 784475000L, 100000000L, 12.7, 684475000L, 87.3));

        assertDoesNotThrow(() -> app.printPopulationReport(populations),
                "Multiple population entries should not throw");
    }

    // nulls mixed in
    @Test
    void printPopulationReportMixedNull()
    {
        List<Population> populations = new ArrayList<>();
        populations.add(null);
        populations.add(new Population("Europe", 730074600L, 200000000L, 27.4, 530074600L, 72.6));
        populations.add(null);

        assertDoesNotThrow(() -> app.printPopulationReport(populations),
                "Population list with mixed null entries should not throw");
    }

    // zero population
    @Test
    void printPopulationReportZero()
    {
        List<Population> populations = new ArrayList<>();
        populations.add(new Population("Antarctica", 0L, 0L, 0.0, 0L, 0.0));

        assertDoesNotThrow(() -> app.printPopulationReport(populations),
                "Zero population should not throw");
    }

    // language report

    // null list
    @Test
    void printLanguageReportNull()
    {
        assertDoesNotThrow(() -> app.printLanguageReport(null),
                "Null language list should not throw");
    }

    // empty list
    @Test
    void printLanguageReportEmpty()
    {
        assertDoesNotThrow(() -> app.printLanguageReport(new ArrayList<>()),
                "Empty language list should not throw");
    }

    // null language in the list
    @Test
    void printLanguageReportContainsNull()
    {
        List<Language> languages = new ArrayList<>();
        languages.add(null);

        assertDoesNotThrow(() -> app.printLanguageReport(languages),
                "Null language entry should not throw");
    }

    // one language
    @Test
    void printLanguageReportNormal()
    {
        List<Language> languages = new ArrayList<>();
        languages.add(new Language("English", 347077867L, 5.71));

        assertDoesNotThrow(() -> app.printLanguageReport(languages),
                "Single language report should not throw");
    }

    // all five languages from the spec
    @Test
    void printLanguageReportMultiple()
    {
        List<Language> languages = new ArrayList<>();
        languages.add(new Language("Chinese", 1191843539L, 19.61));
        languages.add(new Language("Hindi", 405633070L, 6.67));
        languages.add(new Language("Spanish", 355029462L, 5.84));
        languages.add(new Language("English", 347077867L, 5.71));
        languages.add(new Language("Arabic", 233839239L, 3.85));

        assertDoesNotThrow(() -> app.printLanguageReport(languages),
                "Multiple languages should not throw");
    }

    // null mixed in
    @Test
    void printLanguageReportMixedNull()
    {
        List<Language> languages = new ArrayList<>();
        languages.add(new Language("English", 347077867L, 5.71));
        languages.add(null);
        languages.add(new Language("Spanish", 355029462L, 5.84));

        assertDoesNotThrow(() -> app.printLanguageReport(languages),
                "Language list with mixed null entries should not throw");
    }
}