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

class GetBestRestaurantsByCuisineInNeighborhoodTest {

    @Test
    void selectsHighestNumericRatingForEachCuisineAcrossNeighborhoodZipCodes() {
        RestaurantProcessor processor = processor(
                rating("A First", "10027", "Thai", "3.9"),
                rating("B Winner", "10030", "Thai", " 4.7 "),
                rating("C Lower", "10027", "Thai", "4.2"),
                rating("D Italian", "10027", "Italian", "4.1"),
                rating("Outside", "10029", "Thai", "5.0"));

        List<RestaurantSummary> results = processor.getBestRestaurantsByCuisineInNeighborhood("Central Harlem");

        assertEquals(List.of("D Italian", "B Winner"), names(results));
        assertEquals("10030", results.get(1).zip);
        assertEquals("A", results.get(1).inspectionGrade);
    }

    @Test
    void keepsAllTopTiesAndDiscardsEarlierTiesAtLowerRating() {
        RestaurantProcessor processor = processor(
                rating("A Lower", "10027", "Thai", "4.0"),
                rating("B Lower", "10027", "Thai", "4"),
                rating("C Winner", "10027", "Thai", "4.8"),
                rating("D Winner", "10030", " thai ", "4.80"));

        assertEquals(List.of("C Winner", "D Winner"),
                names(processor.getBestRestaurantsByCuisineInNeighborhood("Central Harlem")));
    }

    @Test
    void acceptsMixedCaseAndWhitespaceInNeighborhood() {
        RestaurantProcessor processor = processor(rating("A Thai", "10027", "Thai", "4.0"));

        assertEquals(List.of("A Thai"),
                names(processor.getBestRestaurantsByCuisineInNeighborhood("  cEnTrAl hArLeM  ")));
    }

    @Test
    void returnsEmptyForUnknownNeighborhood() {
        RestaurantProcessor processor = processor(rating("A Thai", "10027", "Thai", "4.0"));

        assertTrue(processor.getBestRestaurantsByCuisineInNeighborhood("Unknown").isEmpty());
    }

    @Test
    void returnsEmptyForKnownNeighborhoodWithoutRestaurants() {
        RestaurantProcessor processor = processor(rating("A Thai", "10027", "Thai", "4.0"));

        assertTrue(processor.getBestRestaurantsByCuisineInNeighborhood("East Harlem").isEmpty());
    }

    @Test
    void ignoresMissingCuisineAndUnusableRatings() {
        RestaurantProcessor processor = processor(
                rating("A No cuisine", "10027", null, "5.0"),
                rating("B Blank cuisine", "10027", " ", "5.0"),
                rating("C No rating", "10027", "Thai", null),
                rating("D Blank rating", "10027", "Thai", " "),
                rating("E Invalid rating", "10027", "Thai", "unknown"),
                rating("F Infinite rating", "10027", "Thai", "Infinity"),
                rating("G NaN rating", "10027", "Thai", "NaN"),
                rating("H Valid", "10027", "Thai", "0.0"));

        assertEquals(List.of("H Valid"),
                names(processor.getBestRestaurantsByCuisineInNeighborhood("Central Harlem")));
    }

    @Test
    void returnsEmptyWhenAllRatingsAreUnusable() {
        RestaurantProcessor processor = processor(
                rating("A Thai", "10027", "Thai", "Infinity"),
                rating("B Bakery", "10030", "Bakery", "unknown"));

        assertTrue(processor.getBestRestaurantsByCuisineInNeighborhood("Central Harlem").isEmpty());
    }

    @Test
    void selectsWinnerWithoutAnInspectionRecord() {
        RestaurantProcessor processor = processor(
                rating("A Winner", "10027", "Thai", "4.9"),
                rating("B Winner", "10030", "Thai", "4.2"));

        List<RestaurantSummary> results = processor.getBestRestaurantsByCuisineInNeighborhood("Central Harlem");

        assertEquals(List.of("A Winner"), names(results));
        assertEquals("N/A", results.get(0).inspectionGrade);
    }

    @Test
    void rejectsNullNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor().getBestRestaurantsByCuisineInNeighborhood(null));
    }

    @Test
    void rejectsBlankNeighborhood() {
        assertThrows(IllegalArgumentException.class,
                () -> processor().getBestRestaurantsByCuisineInNeighborhood(" \t"));
    }

    private static List<String> names(List<RestaurantSummary> results) {
        return results.stream().map(summary -> summary.restaurant).collect(Collectors.toList());
    }

    private static Rating rating(String name, String zip, String cuisine, String rating) {
        return new Rating(name, zip, cuisine, rating, "2");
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
                        return List.of(new Inspection("B Winner", "MANHATTAN", "123 MAIN ST",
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
