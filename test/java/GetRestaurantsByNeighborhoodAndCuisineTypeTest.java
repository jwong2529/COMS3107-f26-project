import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

public class GetRestaurantsByNeighborhoodAndCuisineTypeTest {

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_MatchesSorted() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("ZEBRA PIZZA", "10027", "Pizza", "4.5", "2"),
                        new Rating("ALPHA PIZZA", "10027", "Pizza", "4.0", "1"),
                        new Rating("HARLEM THAI", "10027", "Thai", "4.2", "2"),
                        new Rating("CHELSEA PIZZA", "10001", "Pizza", "4.8", "2")
                );
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("ZEBRA PIZZA", "MANHATTAN", "BROADWAY", "10027", "none", "N", "10", "A", "2025-01-01"),
                        new Inspection("ALPHA PIZZA", "MANHATTAN", "AMSTERDAM AVE", "10027", "none", "N", "8", "A", "2025-01-01")
                );
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Chelsea", "10001")
                );
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisineType("Harlem", "Pizza");

        assertEquals(2, results.size());
        assertEquals("ALPHA PIZZA", results.get(0).restaurant);
        assertEquals("ZEBRA PIZZA", results.get(1).restaurant);
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_CaseInsensitiveAndTrimmed() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.singletonList(
                        new Rating("JOE'S PIZZA", "10027", "Pizza", "4.5", "2")
                );
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.singletonList(
                        new ZipCode("Manhattan", "Harlem", "10027")
                );
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisineType("  hArLeM ", " pIzZa ");

        assertEquals(1, results.size());
        assertEquals("JOE'S PIZZA", results.get(0).restaurant);
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_NoCuisineMatch() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.singletonList(
                        new Rating("HARLEM THAI", "10027", "Thai", "4.2", "2")
                );
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.singletonList(
                        new ZipCode("Manhattan", "Harlem", "10027")
                );
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisineType("Harlem", "Pizza");

        assertTrue(results.isEmpty());
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_UnknownNeighborhood() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.singletonList(
                        new Rating("JOE'S PIZZA", "10027", "Pizza", "4.5", "2")
                );
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.singletonList(
                        new ZipCode("Manhattan", "Harlem", "10027")
                );
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisineType("SoHo", "Pizza");

        assertTrue(results.isEmpty());
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_NullNeighborhood() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.emptyList();
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.emptyList();
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisineType(null, "Pizza"));
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_BlankNeighborhood() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.emptyList();
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.emptyList();
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisineType("   ", "Pizza"));
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_NullCuisineType() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.emptyList();
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.emptyList();
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisineType("Harlem", null));
    }

    @Test
    public void testGetRestaurantsByNeighborhoodAndCuisineType_BlankCuisineType() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Collections.emptyList();
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Collections.emptyList();
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisineType("Harlem", "   "));
    }
}
