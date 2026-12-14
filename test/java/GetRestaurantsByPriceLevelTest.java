import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByPriceLevelTest {

    @Test
    void includesThresholdAndLowerPricesInDescendingOrder() {
        RestaurantProcessor processor = processor(
                rating("A Cheap", "10027", "1"),
                rating("B Threshold", "10030", "3"),
                rating("C Moderate", "10027", "2"),
                rating("D Threshold", "10027", " 3 "),
                rating("E Expensive", "10027", "4"),
                rating("Outside", "10029", "3"));

        List<RestaurantSummary> results = processor.getRestaurantsByPriceLevel("Central Harlem", 3);

        assertEquals(List.of("B Threshold", "D Threshold", "C Moderate", "A Cheap"), names(results));
        assertEquals("10030", results.get(0).zip);
        assertEquals("A", results.get(0).inspectionGrade);
    }

    @Test
    void minimumPriceIncludesOnlyLevelOne() {
        RestaurantProcessor processor = processor(
                rating("A Cheap", "10027", "1"), rating("B Moderate", "10027", "2"));

        assertEquals(List.of("A Cheap"), names(processor.getRestaurantsByPriceLevel("Central Harlem", 1)));
    }

    @Test
    void maximumPriceIncludesLevelFour() {
        RestaurantProcessor processor = processor(
                rating("A Cheap", "10027", "1"), rating("B Expensive", "10027", "4"));

        assertEquals(List.of("B Expensive", "A Cheap"),
                names(processor.getRestaurantsByPriceLevel("Central Harlem", 4)));
    }

    @Test
    void acceptsMixedCaseAndWhitespaceInNeighborhood() {
        RestaurantProcessor processor = processor(rating("A Cheap", "10027", "1"));

        assertEquals(List.of("A Cheap"),
                names(processor.getRestaurantsByPriceLevel("  cEnTrAl hArLeM  ", 2)));
    }

    @Test
    void returnsEmptyForUnknownNeighborhood() {
        RestaurantProcessor processor = processor(rating("A Cheap", "10027", "1"));

        assertTrue(processor.getRestaurantsByPriceLevel("Unknown", 4).isEmpty());
    }

    @Test
    void returnsEmptyWhenEveryRestaurantExceedsThreshold() {
        RestaurantProcessor processor = processor(rating("A Expensive", "10027", "4"));

        assertTrue(processor.getRestaurantsByPriceLevel("Central Harlem", 3).isEmpty());
    }

    @Test
    void ignoresMissingMalformedAndOutOfRangeStoredPrices() {
        RestaurantProcessor processor = processor(
                rating("A Null", "10027", null),
                rating("B Blank", "10027", " "),
                rating("C Fractional", "10027", "2.5"),
                rating("D Zero", "10027", "0"),
                rating("E Negative", "10027", "-1"),
                rating("F Above range", "10027", "5"),
                rating("G Valid", "10027", "2"));

        assertEquals(List.of("G Valid"), names(processor.getRestaurantsByPriceLevel("Central Harlem", 4)));
    }

    @Test
    void levelTwoIncludesBothLowerTiersAndExcludesHigherTiers() {
        RestaurantProcessor processor = processor(
                rating("A Cheap", "10027", "1"),
                rating("B Moderate", "10030", "2"),
                rating("C Above", "10027", "3"),
                rating("D Highest", "10030", "4"));

        assertEquals(List.of("B Moderate", "A Cheap"),
                names(processor.getRestaurantsByPriceLevel("Central Harlem", 2)));
    }

    @Test
    void rejectsPriceBelowOne() {
        assertThrows(IllegalArgumentException.class,
                () -> processor().getRestaurantsByPriceLevel("Central Harlem", 0));
    }

    @Test
    void rejectsPriceAboveFour() {
        assertThrows(IllegalArgumentException.class,
                () -> processor().getRestaurantsByPriceLevel("Central Harlem", 5));
    }

    @Test
    void rejectsNullNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor().getRestaurantsByPriceLevel(null, 2));
    }

    @Test
    void rejectsBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor().getRestaurantsByPriceLevel(" \t", 2));
    }

    private static List<String> names(List<RestaurantSummary> results) {
        return results.stream().map(summary -> summary.restaurant).collect(Collectors.toList());
    }

    private static Rating rating(String name, String zip, String price) {
        return new Rating(name, zip, "Thai", "4.5", price);
    }

    private static RestaurantProcessor processor(Rating... ratings) {
        return new RestaurantProcessor(
                new RatingReader("dummy") {
                    @Override
                    public List<Rating> readRatings() {
                        return List.of(ratings);
                    }
                },
                new InspectionReader("dummy") {
                    @Override
                    public List<Inspection> readInspections() {
                        return List.of(new Inspection("B Threshold", "MANHATTAN", "123 MAIN ST",
                                "10030", "", "", "10", "A", "2026-12-01"));
                    }
                },
                new ZipCodeReader("dummy") {
                    @Override
                    public List<ZipCode> readZipCodes() {
                        return List.of(new ZipCode("Manhattan", "Central Harlem", "10027"),
                                new ZipCode("Manhattan", "Central Harlem", "10030"),
                                new ZipCode("Manhattan", "East Harlem", "10029"));
                    }
                });
    }
}
