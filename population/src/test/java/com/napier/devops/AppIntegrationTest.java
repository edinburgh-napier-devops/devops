package com.napier.devops;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the population reports.
 * Requires the MySQL world database to be running.
 */
// Each report needs several checks to verify the results.
@SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
class AppIntegrationTest
{
    static App app;
    static DBConnection db;
    static Connection con;

    // Connect to the database before running the tests.
    @BeforeAll
    static void init()
    {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "33061");

        db = new DBConnection();
        con = db.connect(host + ":" + port, 5000);

        assertNotNull(con, "Could not connect to world database");

        app = new App(con);
    }

    // Close the connection once all tests have finished.
    @AfterAll
    static void cleanup()
    {
        if (db != null)
        {
            db.disconnect(con);
        }
    }

    // Check that the database connection is open and valid.
    @Test
    void testDatabaseConnection() throws Exception
    {
        assertNotNull(con, "Database connection is null");
        assertFalse(con.isClosed(), "Database connection is closed");
        assertTrue(con.isValid(5), "Database connection is invalid");
    }

    // Country reports

    // Report 1: Check all countries are returned in population order.
    @Test
    void testAllCountriesInWorld()
    {
        List<Country> countries = app.allCountriesInWorld();

        assertNotNull(countries, "Country list is null");
        assertEquals(239, countries.size(), "Expected 239 countries");

        // China has the largest population in the world database.
        assertEquals("China", countries.get(0).getName(),
                "China should be first");
        assertEquals(1277558000L, countries.get(0).getPopulation(),
                "Incorrect population for China");

        assertCountriesDescending(countries);
    }

    // Report 2: Check only countries in Europe are returned.
    @Test
    void testCountriesInContinent()
    {
        List<Country> countries = app.countriesInContinent("Europe");

        assertNotNull(countries, "Country list is null");
        assertFalse(countries.isEmpty(), "No European countries returned");

        assertTrue(countries.stream().allMatch(
                        country -> "Europe".equals(country.getContinent())),
                "All countries should be in Europe");

        assertCountriesDescending(countries);
    }

    // Report 3: Check the countries returned for the British Islands.
    @Test
    void testCountriesInRegion()
    {
        List<Country> countries =
                app.countriesInRegion("British Islands");

        assertNotNull(countries, "Country list is null");
        assertEquals(2, countries.size(), "Expected two countries");
        assertEquals("United Kingdom", countries.get(0).getName(),
                "United Kingdom should be first");
        assertEquals("Ireland", countries.get(1).getName(),
                "Ireland should be second");

        assertCountriesDescending(countries);
    }

    // Report 4: Check the five most populated countries in the world.
    @Test
    void testTopCountriesInWorld()
    {
        List<Country> countries = app.topCountriesInWorld(5);

        assertNotNull(countries, "Country list is null");
        assertEquals(5, countries.size(), "Expected five countries");

        assertEquals(
                List.of("China", "India", "United States",
                        "Indonesia", "Brazil"),
                countries.stream()
                        .map(Country::getName)
                        .collect(Collectors.toList()),
                "Incorrect top five countries");

        assertCountriesDescending(countries);
    }

    // Report 5: Check the five most populated countries in Asia.
    @Test
    void testTopCountriesInContinent()
    {
        List<Country> countries =
                app.topCountriesInContinent("Asia", 5);

        assertNotNull(countries, "Country list is null");
        assertEquals(5, countries.size(), "Expected five countries");
        assertEquals("China", countries.get(0).getName(),
                "China should be first");

        assertTrue(countries.stream().allMatch(
                        country -> "Asia".equals(country.getContinent())),
                "All countries should be in Asia");

        assertCountriesDescending(countries);
    }

    // Report 6: Check the most populated country in the British Islands.
    @Test
    void testTopCountriesInRegion()
    {
        List<Country> countries =
                app.topCountriesInRegion("British Islands", 1);

        assertNotNull(countries, "Country list is null");
        assertEquals(1, countries.size(), "Expected one country");
        assertEquals("United Kingdom", countries.get(0).getName(),
                "United Kingdom should be first");
        assertEquals(59623400L, countries.get(0).getPopulation(),
                "Incorrect UK population");
    }

    // City reports

    // Report 7: Check all cities are returned in population order.
    @Test
    void testAllCitiesInWorld()
    {
        List<City> cities = app.allCitiesInWorld();

        assertNotNull(cities, "City list is null");
        assertEquals(4079, cities.size(), "Expected 4079 cities");
        assertEquals("Mumbai (Bombay)", cities.get(0).getName(),
                "Mumbai should be first");

        assertCitiesDescending(cities);
    }

    // Report 8: Check all cities returned belong to Europe.
    @Test
    void testCitiesInContinent()
    {
        List<City> cities = app.citiesInContinent("Europe");

        assertNotNull(cities, "City list is null");
        assertFalse(cities.isEmpty(), "No European cities returned");

        // Get the country codes for Europe to check each city.
        Set<String> countryCodes =
                app.countriesInContinent("Europe").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(cities.stream().allMatch(
                        city -> countryCodes.contains(city.getCountryCode())),
                "All cities should be in Europe");

        assertCitiesDescending(cities);
    }

    // Report 9: Check cities in the British Islands.
    @Test
    void testCitiesInRegion()
    {
        List<City> cities = app.citiesInRegion("British Islands");

        assertNotNull(cities, "City list is null");
        assertFalse(cities.isEmpty(), "No cities returned");
        assertEquals("London", cities.get(0).getName(),
                "London should be first");

        // Cities should belong to either the UK or Ireland.
        assertTrue(cities.stream().allMatch(
                        city -> Set.of("GBR", "IRL")
                                .contains(city.getCountryCode())),
                "Cities should be in the UK or Ireland");

        assertCitiesDescending(cities);
    }

    // Report 10: Check cities returned for the United Kingdom.
    @Test
    void testCitiesInCountry()
    {
        List<City> cities = app.citiesInCountry("United Kingdom");

        assertNotNull(cities, "City list is null");
        assertFalse(cities.isEmpty(), "No UK cities returned");

        // London should be the largest city in the UK.
        assertEquals("London", cities.get(0).getName(),
                "London should be first");
        assertEquals(7285000L, cities.get(0).getPopulation(),
                "Incorrect population for London");

        assertTrue(cities.stream().allMatch(
                        city -> "GBR".equals(city.getCountryCode())),
                "All cities should be in the UK");

        assertCitiesDescending(cities);
    }

    // Report 11: Check only cities in England are returned.
    @Test
    void testCitiesInDistrict()
    {
        List<City> cities = app.citiesInDistrict("England");

        assertNotNull(cities, "City list is null");
        assertFalse(cities.isEmpty(), "No cities in England returned");
        assertEquals("London", cities.get(0).getName(),
                "London should be first");

        assertTrue(cities.stream().allMatch(
                        city -> "England".equals(city.getDistrict())),
                "All cities should be in England");

        assertCitiesDescending(cities);
    }

    // Report 12: Check the five most populated cities in the world.
    @Test
    void testTopCitiesInWorld()
    {
        List<City> cities = app.topCitiesInWorld(5);

        assertNotNull(cities, "City list is null");
        assertEquals(5, cities.size(), "Expected five cities");
        assertEquals("Mumbai (Bombay)", cities.get(0).getName(),
                "Mumbai should be first");

        assertCitiesDescending(cities);
    }

    // Report 13: Check the five most populated cities in Asia.
    @Test
    void testTopCitiesInContinent()
    {
        List<City> cities = app.topCitiesInContinent("Asia", 5);

        assertNotNull(cities, "City list is null");
        assertEquals(5, cities.size(), "Expected five cities");
        assertEquals("Mumbai (Bombay)", cities.get(0).getName(),
                "Mumbai should be first");

        Set<String> countryCodes =
                app.countriesInContinent("Asia").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(cities.stream().allMatch(
                        city -> countryCodes.contains(city.getCountryCode())),
                "All cities should be in Asia");

        assertCitiesDescending(cities);
    }

    // Report 14: Check the five largest cities in the British Islands.
    @Test
    void testTopCitiesInRegion()
    {
        List<City> cities =
                app.topCitiesInRegion("British Islands", 5);

        assertNotNull(cities, "City list is null");
        assertEquals(5, cities.size(), "Expected five cities");
        assertEquals("London", cities.get(0).getName(),
                "London should be first");

        assertTrue(cities.stream().allMatch(
                        city -> Set.of("GBR", "IRL")
                                .contains(city.getCountryCode())),
                "Cities should be in the UK or Ireland");

        assertCitiesDescending(cities);
    }

    // Report 15: Check the five largest cities in the UK.
    @Test
    void testTopCitiesInCountry()
    {
        List<City> cities =
                app.topCitiesInCountry("United Kingdom", 5);

        assertNotNull(cities, "City list is null");
        assertEquals(5, cities.size(), "Expected five cities");
        assertEquals("London", cities.get(0).getName(),
                "London should be first");

        assertTrue(cities.stream().allMatch(
                        city -> "GBR".equals(city.getCountryCode())),
                "All cities should be in the UK");

        assertCitiesDescending(cities);
    }

    // Report 16: Check the five largest cities in England.
    @Test
    void testTopCitiesInDistrict()
    {
        List<City> cities = app.topCitiesInDistrict("England", 5);

        assertNotNull(cities, "City list is null");
        assertEquals(5, cities.size(), "Expected five cities");
        assertEquals("London", cities.get(0).getName(),
                "London should be first");

        assertTrue(cities.stream().allMatch(
                        city -> "England".equals(city.getDistrict())),
                "All cities should be in England");

        assertCitiesDescending(cities);
    }

    // Capital city reports

    // Report 17: Check capital cities are returned in population order.
    @Test
    void testAllCapitalsInWorld()
    {
        List<City> capitals = app.allCapitalsInWorld();

        assertNotNull(capitals, "Capital list is null");
        assertFalse(capitals.isEmpty(), "No capitals returned");

        // London should be included as the capital of the UK.
        assertTrue(capitals.stream().anyMatch(
                        city -> "London".equals(city.getName())
                                && "GBR".equals(city.getCountryCode())),
                "London is missing from the capital list");

        assertCitiesDescending(capitals);
    }

    // Report 18: Check capital cities returned belong to Europe.
    @Test
    void testCapitalsInContinent()
    {
        List<City> capitals = app.capitalsInContinent("Europe");

        assertNotNull(capitals, "Capital list is null");
        assertFalse(capitals.isEmpty(), "No European capitals returned");

        Set<String> countryCodes =
                app.countriesInContinent("Europe").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(capitals.stream().allMatch(
                        city -> countryCodes.contains(city.getCountryCode())),
                "All capitals should be in Europe");

        assertCitiesDescending(capitals);
    }

    // Report 19: Check London and Dublin are returned.
    @Test
    void testCapitalsInRegion()
    {
        List<City> capitals = app.capitalsInRegion("British Islands");

        assertNotNull(capitals, "Capital list is null");
        assertEquals(2, capitals.size(), "Expected two capitals");
        assertEquals("London", capitals.get(0).getName(),
                "London should be first");
        assertEquals("Dublin", capitals.get(1).getName(),
                "Dublin should be second");

        assertCitiesDescending(capitals);
    }

    // Report 20: Check the five largest capital cities in the world.
    @Test
    void testTopCapitalsInWorld()
    {
        List<City> capitals = app.topCapitalsInWorld(5);

        assertNotNull(capitals, "Capital list is null");
        assertEquals(5, capitals.size(), "Expected five capitals");

        assertCitiesDescending(capitals);

        // The first result should match the full capital city report.
        assertEquals(
                app.allCapitalsInWorld().get(0).getId(),
                capitals.get(0).getId(),
                "Largest capital does not match the full report");
    }

    // Report 21: Check the five largest capital cities in Europe.
    @Test
    void testTopCapitalsInContinent()
    {
        List<City> capitals =
                app.topCapitalsInContinent("Europe", 5);

        assertNotNull(capitals, "Capital list is null");
        assertEquals(5, capitals.size(), "Expected five capitals");

        Set<String> countryCodes =
                app.countriesInContinent("Europe").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(capitals.stream().allMatch(
                        city -> countryCodes.contains(city.getCountryCode())),
                "All capitals should be in Europe");

        assertCitiesDescending(capitals);
    }

    // Report 22: Check the largest capital city in the British Islands.
    @Test
    void testTopCapitalsInRegion()
    {
        List<City> capitals =
                app.topCapitalsInRegion("British Islands", 1);

        assertNotNull(capitals, "Capital list is null");
        assertEquals(1, capitals.size(), "Expected one capital");
        assertEquals("London", capitals.get(0).getName(),
                "London should be first");
        assertEquals(7285000L, capitals.get(0).getPopulation(),
                "Incorrect population for London");
    }

    // Population breakdown reports

    // Report 23: Check population totals and percentages by continent.
    @Test
    void testPopulationByContinent()
    {
        List<Population> populations = app.populationByContinent();

        assertNotNull(populations, "Population list is null");
        assertEquals(7, populations.size(), "Expected seven continents");

        // The combined population should equal the world population.
        assertEquals(6078749450L,
                populations.stream()
                        .mapToLong(Population::getTotalPopulation)
                        .sum(),
                "Incorrect combined continent population");

        assertPopulationBreakdown(populations);
    }

    // Report 24: Check population totals and percentages by region.
    @Test
    void testPopulationByRegion()
    {
        List<Population> populations = app.populationByRegion();

        assertNotNull(populations, "Population list is null");
        assertFalse(populations.isEmpty(), "No regions returned");

        assertEquals(6078749450L,
                populations.stream()
                        .mapToLong(Population::getTotalPopulation)
                        .sum(),
                "Incorrect combined region population");

        assertPopulationBreakdown(populations);
    }

    // Report 25: Check population totals and percentages by country.
    @Test
    void testPopulationByCountry()
    {
        List<Population> populations = app.populationByCountry();

        assertNotNull(populations, "Population list is null");
        assertEquals(239, populations.size(), "Expected 239 countries");

        // Find the UK and check its total population.
        Population uk = populations.stream()
                .filter(population ->
                        "United Kingdom".equals(population.getName()))
                .findFirst()
                .orElseThrow();

        assertEquals(59623400L, uk.getTotalPopulation(),
                "Incorrect UK population");

        assertEquals(6078749450L,
                populations.stream()
                        .mapToLong(Population::getTotalPopulation)
                        .sum(),
                "Incorrect combined country population");

        assertPopulationBreakdown(populations);
    }

    // Individual population reports

    // Report 26: Check the total population of the world.
    @Test
    void testWorldPopulation()
    {
        assertEquals(6078749450L, app.worldPopulation(),
                "Incorrect world population");
    }

    // Report 27: Check the total population of Europe.
    @Test
    void testContinentPopulation()
    {
        // Add the population of each country in Europe.
        long expected = app.countriesInContinent("Europe").stream()
                .mapToLong(Country::getPopulation)
                .sum();

        assertTrue(expected > 0, "European population should be positive");
        assertEquals(expected, app.continentPopulation("Europe"),
                "Incorrect European population");
    }

    // Report 28: Check the population of the British Islands.
    @Test
    void testRegionPopulation()
    {
        long expected = app.countriesInRegion("British Islands").stream()
                .mapToLong(Country::getPopulation)
                .sum();

        assertTrue(expected > 0, "Region population should be positive");
        assertEquals(expected, app.regionPopulation("British Islands"),
                "Incorrect British Islands population");
    }

    // Report 29: Check the population of the United Kingdom.
    @Test
    void testCountryPopulation()
    {
        assertEquals(59623400L,
                app.countryPopulation("United Kingdom"),
                "Incorrect UK population");
    }

    // Report 30: Check the combined population of cities in England.
    @Test
    void testDistrictPopulation()
    {
        long expected = app.citiesInDistrict("England").stream()
                .mapToLong(City::getPopulation)
                .sum();

        assertTrue(expected > 0, "District population should be positive");
        assertEquals(expected, app.districtPopulation("England"),
                "Incorrect population for England");
    }

    // Report 31: Check the population of London.
    @Test
    void testCityPopulation()
    {
        // Include the country and district to identify the correct city.
        assertEquals(Long.valueOf(7285000L),
                app.cityPopulation("London", "GBR", "England"),
                "Incorrect population for London");
    }

    // Language report

    // Report 32: Check the five languages and their speaker populations.
    @Test
    void testLanguageSpeakers()
    {
        List<Language> languages = app.languageSpeakers();

        assertNotNull(languages, "Language list is null");
        assertEquals(5, languages.size(), "Expected five languages");

        Set<String> expectedLanguages =
                Set.of("Chinese", "English", "Hindi", "Spanish", "Arabic");

        assertEquals(expectedLanguages,
                languages.stream()
                        .map(Language::getLanguage)
                        .collect(Collectors.toSet()),
                "Incorrect languages returned");

        // Chinese should have the largest number of speakers.
        assertEquals("Chinese", languages.get(0).getLanguage(),
                "Chinese should be first");
        assertEquals(1191843539L, languages.get(0).getSpeakers(),
                "Incorrect number of Chinese speakers");

        // Check the languages are ordered by number of speakers.
        for (int i = 1; i < languages.size(); i++)
        {
            assertTrue(languages.get(i - 1).getSpeakers()
                            >= languages.get(i).getSpeakers(),
                    "Languages are not ordered by number of speakers");
        }

        // Check each language's percentage of the world population.
        for (Language language : languages)
        {
            double expectedPercentage =
                    language.getSpeakers() * 100.0 / 6078749450L;

            assertEquals(expectedPercentage,
                    language.getWorldPercentage(), 0.01,
                    "Incorrect percentage for " + language.getLanguage());
        }
    }

    // Tests for missing data and invalid parameters

    // Check an unknown continent returns no countries or population.
    @Test
    void testUnknownContinent()
    {
        assertTrue(app.countriesInContinent("Unknown").isEmpty(),
                "Unknown continent should return no countries");
        assertEquals(0L, app.continentPopulation("Unknown"),
                "Unknown continent should return zero population");
    }

    // Check an unknown region returns no countries or population.
    @Test
    void testUnknownRegion()
    {
        assertTrue(app.countriesInRegion("Unknown").isEmpty(),
                "Unknown region should return no countries");
        assertEquals(0L, app.regionPopulation("Unknown"),
                "Unknown region should return zero population");
    }

    // Check an unknown country returns no cities or population.
    @Test
    void testUnknownCountry()
    {
        assertTrue(app.citiesInCountry("Unknown").isEmpty(),
                "Unknown country should return no cities");
        assertEquals(0L, app.countryPopulation("Unknown"),
                "Unknown country should return zero population");
    }

    // Check an unknown district returns no cities or population.
    @Test
    void testUnknownDistrict()
    {
        assertTrue(app.citiesInDistrict("Unknown").isEmpty(),
                "Unknown district should return no cities");
        assertEquals(0L, app.districtPopulation("Unknown"),
                "Unknown district should return zero population");
    }

    // Check a city that does not exist returns null.
    @Test
    void testUnknownCity()
    {
        assertNull(app.cityPopulation("NonExistentCity"),
                "Unknown city should return null");
    }

    // Check an invalid city ID returns null.
    @Test
    void testUnknownCityId()
    {
        assertNull(app.cityPopulation(-1L),
                "Invalid city ID should return null");
    }

    // Check a city's population can be retrieved using its ID.
    @Test
    void testCityPopulationById()
    {
        City london = app.citiesInCountry("United Kingdom").stream()
                .filter(city -> "London".equals(city.getName()))
                .findFirst()
                .orElseThrow();

        assertEquals(Long.valueOf(7285000L),
                app.cityPopulation(london.getId()),
                "Incorrect population for London");
    }

    // Check that a city name shared by multiple cities returns null.
    @Test
    void testAmbiguousCityName()
    {
        assertNull(app.cityPopulation("London"),
                "Ambiguous city name should return null");
    }

    // Check requesting zero countries returns an empty list.
    @Test
    void testTopCountriesZeroLimit()
    {
        List<Country> countries = app.topCountriesInWorld(0);

        assertNotNull(countries, "Country list is null");
        assertTrue(countries.isEmpty(),
                "Zero limit should return no countries");
    }

    // Check requesting zero cities returns an empty list.
    @Test
    void testTopCitiesZeroLimit()
    {
        List<City> cities = app.topCitiesInWorld(0);

        assertNotNull(cities, "City list is null");
        assertTrue(cities.isEmpty(),
                "Zero limit should return no cities");
    }

    // Check requesting more countries than exist returns those available.
    @Test
    void testTopCountriesLimitExceedsAvailableResults()
    {
        List<Country> countries =
                app.topCountriesInRegion("British Islands", 100);

        assertNotNull(countries, "Country list is null");
        assertEquals(2, countries.size(),
                "Only two countries should be returned");
    }

    // Check null and empty country or region names return zero.
    @Test
    void testNullAndBlankPopulationParameters()
    {
        assertEquals(0L, app.countryPopulation(null),
                "Null country should return zero population");
        assertEquals(0L, app.countryPopulation(""),
                "Empty country should return zero population");
        assertEquals(0L, app.regionPopulation(null),
                "Null region should return zero population");
        assertEquals(0L, app.regionPopulation(""),
                "Empty region should return zero population");
    }

    // Check spaces before and after a country name are ignored.
    @Test
    void testCountryPopulationWithWhitespace()
    {
        assertEquals(59623400L,
                app.countryPopulation(" United Kingdom "),
                "Whitespace should not affect the population result");
    }

    // Check the database connection can be closed.
    @Test
    void testDatabaseDisconnection() throws Exception
    {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "33061");

        // Use a separate connection so the other tests are not affected.
        Connection testConnection =
                db.connect(host + ":" + port, 0);

        assertNotNull(testConnection, "Could not open test connection");

        try
        {
            assertFalse(testConnection.isClosed(),
                    "Test connection should be open");
        }
        finally
        {
            db.disconnect(testConnection);
        }

        assertTrue(testConnection.isClosed(),
                "Test connection should be closed");
    }

    // Helper methods used by multiple tests

    // Check countries are ordered from largest to smallest population.
    private void assertCountriesDescending(List<Country> countries)
    {
        for (int i = 1; i < countries.size(); i++)
        {
            assertTrue(
                    countries.get(i - 1).getPopulation()
                            >= countries.get(i).getPopulation(),
                    "Countries must be ordered by population descending");
        }
    }

    // Check cities are ordered from largest to smallest population.
    private void assertCitiesDescending(List<City> cities)
    {
        for (int i = 1; i < cities.size(); i++)
        {
            assertTrue(
                    cities.get(i - 1).getPopulation()
                            >= cities.get(i).getPopulation(),
                    "Cities must be ordered by population descending");
        }
    }

    // Check population totals and percentages are calculated correctly.
    private void assertPopulationBreakdown(
            List<Population> populations)
    {
        for (Population population : populations)
        {
            long total = population.getTotalPopulation();
            long urban = population.getPopulationInCities();
            long nonUrban = population.getPopulationNotInCities();

            // The population inside and outside cities should equal the total.
            assertEquals(total, urban + nonUrban,
                    "Population total does not match for " + population.getName());

            if (total > 0)
            {
                // Both percentages should add up to 100.
                assertEquals(100.0,
                        population.getPercentageInCities()
                                + population.getPercentageNotInCities(),
                        0.01,
                        "Percentages do not add up to 100 for " + population.getName());

                // Allow a small difference due to rounding.
                assertEquals(urban * 100.0 / total,
                        population.getPercentageInCities(), 0.01,
                        "Incorrect urban percentage for " + population.getName());

                assertEquals(nonUrban * 100.0 / total,
                        population.getPercentageNotInCities(), 0.01,
                        "Incorrect non-urban percentage for " + population.getName());
            }
            else
            {
                // Locations with no population should have zero percentages.
                assertEquals(0.0,
                        population.getPercentageInCities(), 0.01,
                        "Urban percentage should be zero for " + population.getName());

                assertEquals(0.0,
                        population.getPercentageNotInCities(), 0.01,
                        "Non-urban percentage should be zero for " + population.getName());
            }
        }
    }
}
