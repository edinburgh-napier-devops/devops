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
public class AppIntegrationTest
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
        assertNotNull(con);
        assertFalse(con.isClosed());
        assertTrue(con.isValid(5));
    }

    // Country reports

    // Report 1: Check all countries are returned in population order.
    @Test
    void testAllCountriesInWorld()
    {
        List<Country> countries = app.allCountriesInWorld();

        assertNotNull(countries);
        assertEquals(239, countries.size());

        // China has the largest population in the world database.
        assertEquals("China", countries.get(0).getName());
        assertEquals(1277558000L, countries.get(0).getPopulation());

        assertCountriesDescending(countries);
    }

    // Report 2: Check only countries in Europe are returned.
    @Test
    void testCountriesInContinent()
    {
        List<Country> countries = app.countriesInContinent("Europe");

        assertNotNull(countries);
        assertFalse(countries.isEmpty());

        assertTrue(countries.stream().allMatch(
                country -> "Europe".equals(country.getContinent())));

        assertCountriesDescending(countries);
    }

    // Report 3: Check the countries returned for the British Islands.
    @Test
    void testCountriesInRegion()
    {
        List<Country> countries =
                app.countriesInRegion("British Islands");

        assertNotNull(countries);
        assertEquals(2, countries.size());
        assertEquals("United Kingdom", countries.get(0).getName());
        assertEquals("Ireland", countries.get(1).getName());

        assertCountriesDescending(countries);
    }

    // Report 4: Check the five most populated countries in the world.
    @Test
    void testTopCountriesInWorld()
    {
        List<Country> countries = app.topCountriesInWorld(5);

        assertNotNull(countries);
        assertEquals(5, countries.size());

        assertEquals(
                List.of("China", "India", "United States",
                        "Indonesia", "Brazil"),
                countries.stream()
                        .map(Country::getName)
                        .collect(Collectors.toList()));

        assertCountriesDescending(countries);
    }

    // Report 5: Check the five most populated countries in Asia.
    @Test
    void testTopCountriesInContinent()
    {
        List<Country> countries =
                app.topCountriesInContinent("Asia", 5);

        assertNotNull(countries);
        assertEquals(5, countries.size());
        assertEquals("China", countries.get(0).getName());

        assertTrue(countries.stream().allMatch(
                country -> "Asia".equals(country.getContinent())));

        assertCountriesDescending(countries);
    }

    // Report 6: Check the most populated country in the British Islands.
    @Test
    void testTopCountriesInRegion()
    {
        List<Country> countries =
                app.topCountriesInRegion("British Islands", 1);

        assertNotNull(countries);
        assertEquals(1, countries.size());
        assertEquals("United Kingdom", countries.get(0).getName());
        assertEquals(59623400L, countries.get(0).getPopulation());
    }

    // City reports

    // Report 7: Check all cities are returned in population order.
    @Test
    void testAllCitiesInWorld()
    {
        List<City> cities = app.allCitiesInWorld();

        assertNotNull(cities);
        assertEquals(4079, cities.size());
        assertEquals("Mumbai (Bombay)", cities.get(0).getName());

        assertCitiesDescending(cities);
    }

    // Report 8: Check all cities returned belong to Europe.
    @Test
    void testCitiesInContinent()
    {
        List<City> cities = app.citiesInContinent("Europe");

        assertNotNull(cities);
        assertFalse(cities.isEmpty());

        // Get the country codes for Europe to check each city.
        Set<String> countryCodes =
                app.countriesInContinent("Europe").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(cities.stream().allMatch(
                city -> countryCodes.contains(city.getCountryCode())));

        assertCitiesDescending(cities);
    }

    // Report 9: Check cities in the British Islands.
    @Test
    void testCitiesInRegion()
    {
        List<City> cities = app.citiesInRegion("British Islands");

        assertNotNull(cities);
        assertFalse(cities.isEmpty());
        assertEquals("London", cities.get(0).getName());

        // Cities should belong to either the UK or Ireland.
        assertTrue(cities.stream().allMatch(
                city -> Set.of("GBR", "IRL")
                        .contains(city.getCountryCode())));

        assertCitiesDescending(cities);
    }

    // Report 10: Check cities returned for the United Kingdom.
    @Test
    void testCitiesInCountry()
    {
        List<City> cities = app.citiesInCountry("United Kingdom");

        assertNotNull(cities);
        assertFalse(cities.isEmpty());

        // London should be the largest city in the UK.
        assertEquals("London", cities.get(0).getName());
        assertEquals(7285000L, cities.get(0).getPopulation());

        assertTrue(cities.stream().allMatch(
                city -> "GBR".equals(city.getCountryCode())));

        assertCitiesDescending(cities);
    }

    // Report 11: Check only cities in England are returned.
    @Test
    void testCitiesInDistrict()
    {
        List<City> cities = app.citiesInDistrict("England");

        assertNotNull(cities);
        assertFalse(cities.isEmpty());
        assertEquals("London", cities.get(0).getName());

        assertTrue(cities.stream().allMatch(
                city -> "England".equals(city.getDistrict())));

        assertCitiesDescending(cities);
    }

    // Report 12: Check the five most populated cities in the world.
    @Test
    void testTopCitiesInWorld()
    {
        List<City> cities = app.topCitiesInWorld(5);

        assertNotNull(cities);
        assertEquals(5, cities.size());
        assertEquals("Mumbai (Bombay)", cities.get(0).getName());

        assertCitiesDescending(cities);
    }

    // Report 13: Check the five most populated cities in Asia.
    @Test
    void testTopCitiesInContinent()
    {
        List<City> cities = app.topCitiesInContinent("Asia", 5);

        assertNotNull(cities);
        assertEquals(5, cities.size());
        assertEquals("Mumbai (Bombay)", cities.get(0).getName());

        Set<String> countryCodes =
                app.countriesInContinent("Asia").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(cities.stream().allMatch(
                city -> countryCodes.contains(city.getCountryCode())));

        assertCitiesDescending(cities);
    }

    // Report 14: Check the five largest cities in the British Islands.
    @Test
    void testTopCitiesInRegion()
    {
        List<City> cities =
                app.topCitiesInRegion("British Islands", 5);

        assertNotNull(cities);
        assertEquals(5, cities.size());
        assertEquals("London", cities.get(0).getName());

        assertTrue(cities.stream().allMatch(
                city -> Set.of("GBR", "IRL")
                        .contains(city.getCountryCode())));

        assertCitiesDescending(cities);
    }

    // Report 15: Check the five largest cities in the UK.
    @Test
    void testTopCitiesInCountry()
    {
        List<City> cities =
                app.topCitiesInCountry("United Kingdom", 5);

        assertNotNull(cities);
        assertEquals(5, cities.size());
        assertEquals("London", cities.get(0).getName());

        assertTrue(cities.stream().allMatch(
                city -> "GBR".equals(city.getCountryCode())));

        assertCitiesDescending(cities);
    }

    // Report 16: Check the five largest cities in England.
    @Test
    void testTopCitiesInDistrict()
    {
        List<City> cities = app.topCitiesInDistrict("England", 5);

        assertNotNull(cities);
        assertEquals(5, cities.size());
        assertEquals("London", cities.get(0).getName());

        assertTrue(cities.stream().allMatch(
                city -> "England".equals(city.getDistrict())));

        assertCitiesDescending(cities);
    }

    // Capital city reports

    // Report 17: Check capital cities are returned in population order.
    @Test
    void testAllCapitalsInWorld()
    {
        List<City> capitals = app.allCapitalsInWorld();

        assertNotNull(capitals);
        assertFalse(capitals.isEmpty());

        // London should be included as the capital of the UK.
        assertTrue(capitals.stream().anyMatch(
                city -> "London".equals(city.getName())
                        && "GBR".equals(city.getCountryCode())));

        assertCitiesDescending(capitals);
    }

    // Report 18: Check capital cities returned belong to Europe.
    @Test
    void testCapitalsInContinent()
    {
        List<City> capitals = app.capitalsInContinent("Europe");

        assertNotNull(capitals);
        assertFalse(capitals.isEmpty());

        Set<String> countryCodes =
                app.countriesInContinent("Europe").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(capitals.stream().allMatch(
                city -> countryCodes.contains(city.getCountryCode())));

        assertCitiesDescending(capitals);
    }

    // Report 19: Check London and Dublin are returned.
    @Test
    void testCapitalsInRegion()
    {
        List<City> capitals = app.capitalsInRegion("British Islands");

        assertNotNull(capitals);
        assertEquals(2, capitals.size());
        assertEquals("London", capitals.get(0).getName());
        assertEquals("Dublin", capitals.get(1).getName());

        assertCitiesDescending(capitals);
    }

    // Report 20: Check the five largest capital cities in the world.
    @Test
    void testTopCapitalsInWorld()
    {
        List<City> capitals = app.topCapitalsInWorld(5);

        assertNotNull(capitals);
        assertEquals(5, capitals.size());

        assertCitiesDescending(capitals);

        // The first result should match the full capital city report.
        assertEquals(
                app.allCapitalsInWorld().get(0).getId(),
                capitals.get(0).getId());
    }

    // Report 21: Check the five largest capital cities in Europe.
    @Test
    void testTopCapitalsInContinent()
    {
        List<City> capitals =
                app.topCapitalsInContinent("Europe", 5);

        assertNotNull(capitals);
        assertEquals(5, capitals.size());

        Set<String> countryCodes =
                app.countriesInContinent("Europe").stream()
                        .map(Country::getCode)
                        .collect(Collectors.toSet());

        assertTrue(capitals.stream().allMatch(
                city -> countryCodes.contains(city.getCountryCode())));

        assertCitiesDescending(capitals);
    }

    // Report 22: Check the largest capital city in the British Islands.
    @Test
    void testTopCapitalsInRegion()
    {
        List<City> capitals =
                app.topCapitalsInRegion("British Islands", 1);

        assertNotNull(capitals);
        assertEquals(1, capitals.size());
        assertEquals("London", capitals.get(0).getName());
        assertEquals(7285000L, capitals.get(0).getPopulation());
    }

    // Population breakdown reports

    // Report 23: Check population totals and percentages by continent.
    @Test
    void testPopulationByContinent()
    {
        List<Population> populations = app.populationByContinent();

        assertNotNull(populations);
        assertEquals(7, populations.size());

        // The combined population should equal the world population.
        assertEquals(6078749450L,
                populations.stream()
                        .mapToLong(Population::getTotalPopulation)
                        .sum());

        assertPopulationBreakdown(populations);
    }

    // Report 24: Check population totals and percentages by region.
    @Test
    void testPopulationByRegion()
    {
        List<Population> populations = app.populationByRegion();

        assertNotNull(populations);
        assertFalse(populations.isEmpty());

        assertEquals(6078749450L,
                populations.stream()
                        .mapToLong(Population::getTotalPopulation)
                        .sum());

        assertPopulationBreakdown(populations);
    }

    // Report 25: Check population totals and percentages by country.
    @Test
    void testPopulationByCountry()
    {
        List<Population> populations = app.populationByCountry();

        assertNotNull(populations);
        assertEquals(239, populations.size());

        // Find the UK and check its total population.
        Population uk = populations.stream()
                .filter(population ->
                        "United Kingdom".equals(population.getName()))
                .findFirst()
                .orElseThrow();

        assertEquals(59623400L, uk.getTotalPopulation());

        assertEquals(6078749450L,
                populations.stream()
                        .mapToLong(Population::getTotalPopulation)
                        .sum());

        assertPopulationBreakdown(populations);
    }

    // Individual population reports

    // Report 26: Check the total population of the world.
    @Test
    void testWorldPopulation()
    {
        assertEquals(6078749450L, app.worldPopulation());
    }

    // Report 27: Check the total population of Europe.
    @Test
    void testContinentPopulation()
    {
        // Add the population of each country in Europe.
        long expected = app.countriesInContinent("Europe").stream()
                .mapToLong(Country::getPopulation)
                .sum();

        assertTrue(expected > 0);
        assertEquals(expected, app.continentPopulation("Europe"));
    }

    // Report 28: Check the population of the British Islands.
    @Test
    void testRegionPopulation()
    {
        long expected = app.countriesInRegion("British Islands").stream()
                .mapToLong(Country::getPopulation)
                .sum();

        assertTrue(expected > 0);
        assertEquals(expected, app.regionPopulation("British Islands"));
    }

    // Report 29: Check the population of the United Kingdom.
    @Test
    void testCountryPopulation()
    {
        assertEquals(59623400L,
                app.countryPopulation("United Kingdom"));
    }

    // Report 30: Check the combined population of cities in England.
    @Test
    void testDistrictPopulation()
    {
        long expected = app.citiesInDistrict("England").stream()
                .mapToLong(City::getPopulation)
                .sum();

        assertTrue(expected > 0);
        assertEquals(expected, app.districtPopulation("England"));
    }

    // Report 31: Check the population of London.
    @Test
    void testCityPopulation()
    {
        // Include the country and district to identify the correct city.
        assertEquals(Long.valueOf(7285000L),
                app.cityPopulation("London", "GBR", "England"));
    }

    // Language report

    // Report 32: Check the five languages and their speaker populations.
    @Test
    void testLanguageSpeakers()
    {
        List<Language> languages = app.languageSpeakers();

        assertNotNull(languages);
        assertEquals(5, languages.size());

        Set<String> expectedLanguages =
                Set.of("Chinese", "English", "Hindi", "Spanish", "Arabic");

        assertEquals(expectedLanguages,
                languages.stream()
                        .map(Language::getLanguage)
                        .collect(Collectors.toSet()));

        // Chinese should have the largest number of speakers.
        assertEquals("Chinese", languages.get(0).getLanguage());
        assertEquals(1191843539L, languages.get(0).getSpeakers());

        // Check the languages are ordered by number of speakers.
        for (int i = 1; i < languages.size(); i++)
        {
            assertTrue(languages.get(i - 1).getSpeakers()
                    >= languages.get(i).getSpeakers());
        }

        // Check each language's percentage of the world population.
        for (Language language : languages)
        {
            double expectedPercentage =
                    language.getSpeakers() * 100.0 / 6078749450L;

            assertEquals(expectedPercentage,
                    language.getWorldPercentage(), 0.01);
        }
    }

    // Tests for missing data and invalid parameters

    // Check an unknown continent returns no countries or population.
    @Test
    void testUnknownContinent()
    {
        assertTrue(app.countriesInContinent("Unknown").isEmpty());
        assertEquals(0L, app.continentPopulation("Unknown"));
    }

    // Check an unknown region returns no countries or population.
    @Test
    void testUnknownRegion()
    {
        assertTrue(app.countriesInRegion("Unknown").isEmpty());
        assertEquals(0L, app.regionPopulation("Unknown"));
    }

    // Check an unknown country returns no cities or population.
    @Test
    void testUnknownCountry()
    {
        assertTrue(app.citiesInCountry("Unknown").isEmpty());
        assertEquals(0L, app.countryPopulation("Unknown"));
    }

    // Check an unknown district returns no cities or population.
    @Test
    void testUnknownDistrict()
    {
        assertTrue(app.citiesInDistrict("Unknown").isEmpty());
        assertEquals(0L, app.districtPopulation("Unknown"));
    }

    // Check a city that does not exist returns null.
    @Test
    void testUnknownCity()
    {
        assertNull(app.cityPopulation("NonExistentCity"));
    }

    // Check an invalid city ID returns null.
    @Test
    void testUnknownCityId()
    {
        assertNull(app.cityPopulation(-1L));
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
                app.cityPopulation(london.getId()));
    }

    // Check that a city name shared by multiple cities returns null.
    @Test
    void testAmbiguousCityName()
    {
        assertNull(app.cityPopulation("London"));
    }

    // Check requesting zero countries returns an empty list.
    @Test
    void testTopCountriesZeroLimit()
    {
        List<Country> countries = app.topCountriesInWorld(0);

        assertNotNull(countries);
        assertTrue(countries.isEmpty());
    }

    // Check requesting zero cities returns an empty list.
    @Test
    void testTopCitiesZeroLimit()
    {
        List<City> cities = app.topCitiesInWorld(0);

        assertNotNull(cities);
        assertTrue(cities.isEmpty());
    }

    // Check requesting more countries than exist returns those available.
    @Test
    void testTopCountriesLimitExceedsAvailableResults()
    {
        List<Country> countries =
                app.topCountriesInRegion("British Islands", 100);

        assertNotNull(countries);
        assertEquals(2, countries.size());
    }

    // Check null and empty country or region names return zero.
    @Test
    void testNullAndBlankPopulationParameters()
    {
        assertEquals(0L, app.countryPopulation(null));
        assertEquals(0L, app.countryPopulation(""));
        assertEquals(0L, app.regionPopulation(null));
        assertEquals(0L, app.regionPopulation(""));
    }

    // Check spaces before and after a country name are ignored.
    @Test
    void testCountryPopulationWithWhitespace()
    {
        assertEquals(59623400L,
                app.countryPopulation(" United Kingdom "));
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

        assertNotNull(testConnection);

        try
        {
            assertFalse(testConnection.isClosed());
        }
        finally
        {
            db.disconnect(testConnection);
        }

        assertTrue(testConnection.isClosed());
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
            assertEquals(total, urban + nonUrban);

            if (total > 0)
            {
                // Both percentages should add up to 100.
                assertEquals(100.0,
                        population.getPercentageInCities()
                                + population.getPercentageNotInCities(),
                        0.01);

                // Allow a small difference due to rounding.
                assertEquals(urban * 100.0 / total,
                        population.getPercentageInCities(), 0.01);

                assertEquals(nonUrban * 100.0 / total,
                        population.getPercentageNotInCities(), 0.01);
            }
            else
            {
                // Locations with no population should have zero percentages.
                assertEquals(0.0,
                        population.getPercentageInCities(), 0.01);

                assertEquals(0.0,
                        population.getPercentageNotInCities(), 0.01);
            }
        }
    }
}