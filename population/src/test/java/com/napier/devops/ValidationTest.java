package com.napier.devops;

import org.junit.jupiter.api.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Input validation and isolated H2 query tests for all 32 reports. */
class ValidationTest
{
    static App app;

    // These validation checks do not need a database connection.
    @BeforeAll
    static void init() { app = new App(); }

    // Report 6 - Invalid region and limit values
    @Test
    void topCountriesInRegionNull()
    {
        assertNull(app.topCountriesInRegion(null, 5), "Null region should return null");
    }

    @Test
    void topCountriesInRegionEmpty()
    {
        assertNull(app.topCountriesInRegion("", 5), "Empty region should return null");
    }

    @Test
    void topCountriesInRegionBlank()
    {
        assertNull(app.topCountriesInRegion("   ", 5), "Blank region should return null");
    }

    @Test
    void topCountriesInRegionZeroN()
    {
        assertNull(app.topCountriesInRegion("Western Europe", 0), "Zero limit should return null");
    }

    @Test
    void topCountriesInRegionNegativeN()
    {
        assertNull(app.topCountriesInRegion("Western Europe", -10), "Negative limit should return null");
    }

    // Report 28 - Missing region
    @Test
    void regionPopulationNull()
    {
        assertEquals(0, app.regionPopulation(null), "Null region should have zero population");
    }

    @Test
    void regionPopulationEmpty()
    {
        assertEquals(0, app.regionPopulation(""), "Empty region should have zero population");
    }

    @Test
    void regionPopulationBlank()
    {
        assertEquals(0, app.regionPopulation("   "), "Blank region should have zero population");
    }

    // Report 29 - Missing country
    @Test
    void countryPopulationNull()
    {
        assertEquals(0, app.countryPopulation(null), "Null country should have zero population");
    }

    @Test
    void countryPopulationEmpty()
    {
        assertEquals(0, app.countryPopulation(""), "Empty country should have zero population");
    }

    @Test
    void countryPopulationBlank()
    {
        assertEquals(0, app.countryPopulation("   "), "Blank country should have zero population");
    }

    // Report queries need several checks to verify the results.
    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Nested
    class ReportQueries
    {
        private Connection connection;
        private App queryApp;

        @BeforeEach
        void setUp() throws Exception
        {
            // Start with a fresh database for each test.
            connection = DriverManager.getConnection("jdbc:h2:mem:;MODE=MySQL");
            try (Statement statement = connection.createStatement())
            {
                statement.execute("CREATE TABLE country (Code CHAR(3) PRIMARY KEY, Name VARCHAR(52), Continent VARCHAR(30), Region VARCHAR(30), Population BIGINT, Capital INT)");
                statement.execute("CREATE TABLE city (ID INT PRIMARY KEY, Name VARCHAR(35), CountryCode CHAR(3), District VARCHAR(30), Population BIGINT)");
                statement.execute("CREATE TABLE countrylanguage (CountryCode CHAR(3), Language VARCHAR(30), Percentage DECIMAL(5,2), PRIMARY KEY (CountryCode, Language))");
                statement.execute("INSERT INTO country VALUES " +
                        "('AFG','Afghanistan','Asia','Southern and Central Asia',22720000,2)," +
                        "('IND','India','Asia','Southern and Central Asia',1013662000,1)," +
                        "('FRA','France','Europe','Western Europe',59225700,3)");
                // Use fixed populations so the expected totals are easy to calculate.
                // Shared City appears twice to test ambiguous city names.
                statement.execute("INSERT INTO city VALUES " +
                        "(1,'New Delhi','IND','Delhi',1000000)," +
                        "(2,'Kabul','AFG','Kabul',2000000)," +
                        "(3,'Paris','FRA','Ile-de-France',3000000)," +
                        "(4,'Mumbai','IND','Maharashtra',4000000)," +
                        "(5,'Delhi City','IND','Delhi',500000)," +
                        "(6,'Shared City','IND','Delhi',100000)," +
                        "(7,'Shared City','FRA','Ile-de-France',200000)");
                // English is spoken in two countries; French should be excluded.
                statement.execute("INSERT INTO countrylanguage VALUES " +
                        "('IND','Hindi',50),('IND','English',10)," +
                        "('FRA','English',10),('IND','Chinese',2)," +
                        "('FRA','Spanish',5),('AFG','Arabic',5),('FRA','French',80)");
            }
            queryApp = new App(connection);
        }

        @AfterEach
        void tearDown() throws Exception
        {
            if (connection != null) connection.close();
        }

        // Compare the whole list to check both the results and their order.
        private void assertCountries(List<Country> actual, String... codes)
        {
            assertNotNull(actual, "Country list is null");
            assertEquals(List.of(codes), actual.stream().map(Country::getCode).toList(), "Incorrect countries or population order");
        }

        private void assertCities(List<City> actual, String... names)
        {
            assertNotNull(actual, "City list is null");
            assertEquals(List.of(names), actual.stream().map(City::getName).toList(), "Incorrect cities or population order");
        }

        // Check the split between city and non-city populations.
        private void assertPopulation(Population actual, String name, long total, long urban)
        {
            assertEquals(name, actual.getName(), "Incorrect location name");
            assertEquals(total, actual.getTotalPopulation(), "Incorrect total population");
            assertEquals(urban, actual.getPopulationInCities(), "Incorrect city population");
            assertEquals(total - urban, actual.getPopulationNotInCities(), "Incorrect non-city population");
            assertEquals(100.0 * urban / total, actual.getPercentageInCities(), 0.01, "Incorrect city percentage");
            assertEquals(100.0 * (total - urban) / total, actual.getPercentageNotInCities(), 0.01, "Incorrect non-city percentage");
        }

        // Report 1 - All countries in the world

        @Test
        void allCountriesInWorldOrdersByPopulation()
        {
            assertCountries(queryApp.allCountriesInWorld(), "IND", "FRA", "AFG");
        }

        // Report 2 - Countries in a continent

        @Test
        void countriesInContinentReturnsCorrectCountries()
        {
            assertCountries(queryApp.countriesInContinent("Asia"), "IND", "AFG");
        }

        @Test
        void countriesInContinentUnknownContinent()
        {
            assertCountries(queryApp.countriesInContinent("Unknown"));
        }

        // Report 3 - Countries in a region

        @Test
        void countriesInRegionReturnsCorrectCountries()
        {
            assertCountries(queryApp.countriesInRegion("Southern and Central Asia"), "IND", "AFG");
        }

        @Test
        void countriesInRegionUnknownRegion()
        {
            assertCountries(queryApp.countriesInRegion("Unknown"));
        }

        // Report 4 - Top N countries in the world

        @Test
        void topCountriesInWorldOrdersAndLimitsResults()
        {
            assertCountries(queryApp.topCountriesInWorld(2), "IND", "FRA");
        }

        @Test
        void topCountriesInWorldZeroN()
        {
            assertCountries(queryApp.topCountriesInWorld(0));
        }

        @Test
        void topCountriesInWorldExceedsAvailableCountries()
        {
            assertCountries(queryApp.topCountriesInWorld(10), "IND", "FRA", "AFG");
        }

        // Report 5 - Top N countries in a continent

        @Test
        void topCountriesInContinentOrdersAndLimitsResults()
        {
            assertCountries(queryApp.topCountriesInContinent("Asia", 1), "IND");
        }

        @Test
        void topCountriesInContinentUnknownContinent()
        {
            assertCountries(queryApp.topCountriesInContinent("Unknown", 5));
        }

        @Test
        void topCountriesInContinentZeroN()
        {
            assertCountries(queryApp.topCountriesInContinent("Asia", 0));
        }

        // Report 6 - Top N countries in a region

        @Test
        void topCountriesInRegionReturnsCorrectCountries()
        {
            List<Country> countries = queryApp.topCountriesInRegion("Southern and Central Asia", 10);
            assertCountries(countries, "IND", "AFG");
            Country country = countries.get(0);
            assertEquals("India", country.getName(), "Incorrect country name");
            assertEquals("Asia", country.getContinent(), "Incorrect continent");
            assertEquals("Southern and Central Asia", country.getRegion(), "Incorrect region");
            assertEquals(1013662000L, country.getPopulation(), "Incorrect population for India");
            assertEquals("New Delhi", country.getCapital(), "Incorrect capital for India");
        }

        @Test
        void topCountriesInRegionOrdersAndLimitsResults()
        {
            List<Country> countries = queryApp.topCountriesInRegion("Southern and Central Asia", 1);
            assertCountries(countries, "IND");
            assertEquals("India", countries.get(0).getName(), "India should be first");
            assertEquals(1013662000L, countries.get(0).getPopulation(), "Incorrect population for India");
        }

        @Test
        void topCountriesInRegionUnknownRegion()
        {
            assertNull(queryApp.topCountriesInRegion("Unknown Region", 10), "Unknown region should return null");
        }

        // Report 7 - All cities in the world

        @Test
        void allCitiesInWorldReturnsExpectedResults()
        {
            assertCities(queryApp.allCitiesInWorld(), "Mumbai", "Paris", "Kabul", "New Delhi", "Delhi City", "Shared City", "Shared City");
        }

        @Test
        void cityFieldsAreMappedCorrectly()
        {
            City city = queryApp.allCitiesInWorld().get(0);
            assertEquals(4L, city.getId(), "Incorrect city ID");
            assertEquals("Mumbai", city.getName(), "Incorrect city name");
            assertEquals("IND", city.getCountryCode(), "Incorrect country code");
            assertEquals("India", city.getCountryName(), "Incorrect country name");
            assertEquals("Maharashtra", city.getDistrict(), "Incorrect district");
            assertEquals(4000000L, city.getPopulation(), "Incorrect population for Mumbai");
        }

        // Report 8 - Cities in a continent

        @Test
        void citiesInContinentReturnsExpectedResults()
        {
            assertCities(queryApp.citiesInContinent("Asia"), "Mumbai", "Kabul", "New Delhi", "Delhi City", "Shared City");
        }

        @Test
        void citiesInContinentUnknownLocation()
        {
            assertCities(queryApp.citiesInContinent("Unknown"));
        }

        // Report 9 - Cities in a region

        @Test
        void citiesInRegionReturnsExpectedResults()
        {
            assertCities(queryApp.citiesInRegion("Southern and Central Asia"), "Mumbai", "Kabul", "New Delhi", "Delhi City", "Shared City");
        }

        @Test
        void citiesInRegionUnknownLocation()
        {
            assertCities(queryApp.citiesInRegion("Unknown"));
        }

        // Report 10 - Cities in a country

        @Test
        void citiesInCountryReturnsExpectedResults()
        {
            assertCities(queryApp.citiesInCountry("India"), "Mumbai", "New Delhi", "Delhi City", "Shared City");
        }

        @Test
        void citiesInCountryUnknownLocation()
        {
            assertCities(queryApp.citiesInCountry("Unknown"));
        }

        // Report 11 - Cities in a district

        @Test
        void citiesInDistrictReturnsExpectedResults()
        {
            assertCities(queryApp.citiesInDistrict("Delhi"), "New Delhi", "Delhi City", "Shared City");
        }

        @Test
        void citiesInDistrictUnknownLocation()
        {
            assertCities(queryApp.citiesInDistrict("Unknown"));
        }

        // Report 12 - Top N cities in the world

        @Test
        void topCitiesInWorldReturnsExpectedResults()
        {
            assertCities(queryApp.topCitiesInWorld(2), "Mumbai", "Paris");
        }

        @Test
        void topCitiesInWorldZeroN()
        {
            assertCities(queryApp.topCitiesInWorld(0));
        }

        @Test
        void topCitiesInWorldExceedsAvailableResults()
        {
            assertCities(queryApp.topCitiesInWorld(20), "Mumbai", "Paris", "Kabul", "New Delhi", "Delhi City", "Shared City", "Shared City");
        }

        // Report 13 - Top N cities in a continent

        @Test
        void topCitiesInContinentReturnsExpectedResults()
        {
            assertCities(queryApp.topCitiesInContinent("Asia", 2), "Mumbai", "Kabul");
        }

        @Test
        void topCitiesInContinentUnknownLocation()
        {
            assertCities(queryApp.topCitiesInContinent("Unknown", 2));
        }

        @Test
        void topCitiesInContinentZeroN()
        {
            assertCities(queryApp.topCitiesInContinent("Asia", 0));
        }

        // Report 14 - Top N cities in a region

        @Test
        void topCitiesInRegionReturnsExpectedResults()
        {
            assertCities(queryApp.topCitiesInRegion("Southern and Central Asia", 2), "Mumbai", "Kabul");
        }

        @Test
        void topCitiesInRegionUnknownLocation()
        {
            assertCities(queryApp.topCitiesInRegion("Unknown", 2));
        }

        @Test
        void topCitiesInRegionZeroN()
        {
            assertCities(queryApp.topCitiesInRegion("Southern and Central Asia", 0));
        }

        // Report 15 - Top N cities in a country

        @Test
        void topCitiesInCountryReturnsExpectedResults()
        {
            assertCities(queryApp.topCitiesInCountry("India", 2), "Mumbai", "New Delhi");
        }

        @Test
        void topCitiesInCountryUnknownLocation()
        {
            assertCities(queryApp.topCitiesInCountry("Unknown", 2));
        }

        @Test
        void topCitiesInCountryZeroN()
        {
            assertCities(queryApp.topCitiesInCountry("India", 0));
        }

        // Report 16 - Top N cities in a district

        @Test
        void topCitiesInDistrictReturnsExpectedResults()
        {
            assertCities(queryApp.topCitiesInDistrict("Delhi", 2), "New Delhi", "Delhi City");
        }

        @Test
        void topCitiesInDistrictUnknownLocation()
        {
            assertCities(queryApp.topCitiesInDistrict("Unknown", 2));
        }

        @Test
        void topCitiesInDistrictZeroN()
        {
            assertCities(queryApp.topCitiesInDistrict("Delhi", 0));
        }

        // Report 17 - All capital cities

        @Test
        void allCapitalsInWorldReturnsExpectedResults()
        {
            // Mumbai is the largest city in the fixture but is not a capital.
            assertCities(queryApp.allCapitalsInWorld(), "Paris", "Kabul", "New Delhi");
        }

        // Report 18 - Capital cities in a continent

        @Test
        void capitalsInContinentReturnsExpectedResults()
        {
            assertCities(queryApp.capitalsInContinent("Asia"), "Kabul", "New Delhi");
        }

        @Test
        void capitalsInContinentUnknownLocation()
        {
            assertCities(queryApp.capitalsInContinent("Unknown"));
        }

        // Report 19 - Capital cities in a region

        @Test
        void capitalsInRegionReturnsExpectedResults()
        {
            assertCities(queryApp.capitalsInRegion("Southern and Central Asia"), "Kabul", "New Delhi");
        }

        @Test
        void capitalsInRegionUnknownLocation()
        {
            assertCities(queryApp.capitalsInRegion("Unknown"));
        }

        // Report 20 - Top N capital cities

        @Test
        void topCapitalsInWorldReturnsExpectedResults()
        {
            assertCities(queryApp.topCapitalsInWorld(2), "Paris", "Kabul");
        }

        @Test
        void topCapitalsInWorldZeroN()
        {
            assertCities(queryApp.topCapitalsInWorld(0));
        }

        @Test
        void topCapitalsInWorldExceedsAvailableResults()
        {
            assertCities(queryApp.topCapitalsInWorld(20), "Paris", "Kabul", "New Delhi");
        }

        // Report 21 - Top N capital cities in a continent

        @Test
        void topCapitalsInContinentReturnsExpectedResults()
        {
            assertCities(queryApp.topCapitalsInContinent("Asia", 2), "Kabul", "New Delhi");
        }

        @Test
        void topCapitalsInContinentUnknownLocation()
        {
            assertCities(queryApp.topCapitalsInContinent("Unknown", 2));
        }

        @Test
        void topCapitalsInContinentZeroN()
        {
            assertCities(queryApp.topCapitalsInContinent("Asia", 0));
        }

        // Report 22 - Top N capital cities in a region

        @Test
        void topCapitalsInRegionReturnsExpectedResults()
        {
            assertCities(queryApp.topCapitalsInRegion("Southern and Central Asia", 2), "Kabul", "New Delhi");
        }

        @Test
        void topCapitalsInRegionUnknownLocation()
        {
            assertCities(queryApp.topCapitalsInRegion("Unknown", 2));
        }

        @Test
        void topCapitalsInRegionZeroN()
        {
            assertCities(queryApp.topCapitalsInRegion("Southern and Central Asia", 0));
        }

        // Report 23 - Urban and non-urban population by continent

        @Test
        void populationByContinentCalculatesTotalsAndPercentages()
        {
            List<Population> rows = queryApp.populationByContinent();
            assertNotNull(rows, "Continent population list is null");
            assertEquals(2, rows.size(), "Expected two continents");
            assertPopulation(rows.get(0), "Asia", 1036382000L, 7600000L);
            assertPopulation(rows.get(1), "Europe", 59225700L, 3200000L);
        }

        // Report 24 - Urban and non-urban population by region

        @Test
        void populationByRegionCalculatesTotalsAndPercentages()
        {
            List<Population> rows = queryApp.populationByRegion();
            assertNotNull(rows, "Region population list is null");
            assertEquals(2, rows.size(), "Expected two regions");
            assertPopulation(rows.get(0), "Southern and Central Asia", 1036382000L, 7600000L);
            assertPopulation(rows.get(1), "Western Europe", 59225700L, 3200000L);
        }

        // Report 25 - Urban and non-urban population by country

        @Test
        void populationByCountryCalculatesTotalsAndPercentages()
        {
            List<Population> rows = queryApp.populationByCountry();
            assertNotNull(rows, "Country population list is null");
            assertEquals(3, rows.size(), "Expected three countries");
            assertPopulation(rows.get(0), "Afghanistan", 22720000L, 2000000L);
            assertPopulation(rows.get(1), "France", 59225700L, 3200000L);
            assertPopulation(rows.get(2), "India", 1013662000L, 5600000L);
        }

        // Report 26 - World population

        @Test
        void worldPopulationReturnsTotal()
        {
            assertEquals(1095607700L, queryApp.worldPopulation(), "Incorrect world population");
        }

        // Report 27 - Continent population

        @Test
        void continentPopulationReturnsTotal()
        {
            assertEquals(1036382000L, queryApp.continentPopulation("Asia"), "Incorrect population for Asia");
        }

        @Test
        void continentPopulationUnknownLocation()
        {
            assertEquals(0L, queryApp.continentPopulation("Unknown"), "Unknown continent should have zero population");
        }

        // Report 28 - Region population

        @Test
        void regionPopulationReturnsTotal()
        {
            assertEquals(1036382000L, queryApp.regionPopulation("Southern and Central Asia"), "Incorrect regional population");
        }

        @Test
        void regionPopulationUnknownLocation()
        {
            assertEquals(0L, queryApp.regionPopulation("Unknown"), "Unknown region should have zero population");
        }

        // Report 29 - Country population

        @Test
        void countryPopulationReturnsTotal()
        {
            assertEquals(1013662000L, queryApp.countryPopulation("India"), "Incorrect population for India");
        }

        @Test
        void countryPopulationUnknownLocation()
        {
            assertEquals(0L, queryApp.countryPopulation("Unknown"), "Unknown country should have zero population");
        }

        // Report 30 - District population

        @Test
        void districtPopulationReturnsTotal()
        {
            assertEquals(1600000L, queryApp.districtPopulation("Delhi"), "Incorrect population for Delhi");
        }

        @Test
        void districtPopulationUnknownLocation()
        {
            assertEquals(0L, queryApp.districtPopulation("Unknown"), "Unknown district should have zero population");
        }

        // Report 31 - City population

        @Test
        void cityPopulationUniqueName()
        {
            assertEquals(Long.valueOf(3000000L), queryApp.cityPopulation("Paris"), "Incorrect population for Paris");
        }

        @Test
        void cityPopulationAmbiguousName()
        {
            // A name alone is not enough to identify either of these cities.
            assertNull(queryApp.cityPopulation("Shared City"), "Ambiguous city name should return null");
        }

        @Test
        void cityPopulationCountryAndDistrict()
        {
            assertEquals(Long.valueOf(100000L), queryApp.cityPopulation("Shared City", "IND", "Delhi"), "Incorrect population for Shared City in Delhi");
        }

        @Test
        void cityPopulationCountryOnly()
        {
            assertEquals(Long.valueOf(200000L), queryApp.cityPopulation("Shared City", "FRA", null), "Incorrect population for Shared City in France");
        }

        @Test
        void cityPopulationDistrictOnly()
        {
            assertEquals(Long.valueOf(100000L), queryApp.cityPopulation("Shared City", null, "Delhi"), "Incorrect population for Shared City in Delhi");
        }

        @Test
        void cityPopulationUnknownName()
        {
            assertNull(queryApp.cityPopulation("Unknown"), "Unknown city should return null");
        }

        @Test
        void cityPopulationWrongDistrict()
        {
            assertNull(queryApp.cityPopulation("Paris", "FRA", "Delhi"), "Wrong district should return null");
        }

        @Test
        void cityPopulationById()
        {
            assertEquals(Long.valueOf(200000L), queryApp.cityPopulation(7L), "Incorrect population for city ID 7");
        }

        @Test
        void cityPopulationUnknownId()
        {
            assertNull(queryApp.cityPopulation(999L), "Unknown city ID should return null");
        }

        // Report 32 - Language speakers

        @Test
        void languageSpeakersAggregatesOrdersAndFilters()
        {
            List<Language> rows = queryApp.languageSpeakers();
            assertNotNull(rows, "Language list is null");
            assertEquals(5, rows.size(), "Expected five languages");
            String[] names = {"Hindi", "English", "Chinese", "Spanish", "Arabic"};
            long[] speakers = {506831000L, 107288770L, 20273240L, 2961285L, 1136000L};
            for (int i = 0; i < names.length; i++)
            {
                assertEquals(names[i], rows.get(i).getLanguage(), "Incorrect language or order");
                assertEquals(speakers[i], rows.get(i).getSpeakers(), "Incorrect speaker count");
                assertEquals(100.0 * speakers[i] / 1095607700L,
                        rows.get(i).getWorldPercentage(), 0.01, "Incorrect world population percentage");
            }
        }
    }
}
