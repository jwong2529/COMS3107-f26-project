import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.Rating;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

public class GetNeighborhoodReportTest {

    @Test
    public void testGetNeighborhoodReport_SingleMostCommonCuisine() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("HARLEM PIZZA 1", "10027", "Pizza", "4.0", "2"),
                        new Rating("HARLEM PIZZA 2", "10027", "Pizza", "5.0", "4"),
                        new Rating("HARLEM THAI", "10027", "Thai", "3.0", "3"),
                        new Rating("CHELSEA CAFE", "10001", "Cafe", "1.0", "1")
                );
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Arrays.asList(
                        new Inspection("HARLEM PIZZA 1", "MANHATTAN", "BROADWAY", "10027", "none", "N", "10", "A", "2025-01-01"),
                        new Inspection("HARLEM PIZZA 2", "MANHATTAN", "AMSTERDAM AVE", "10027", "none", "N", "20", "B", "2025-01-01"),
                        new Inspection("HARLEM THAI", "MANHATTAN", "125TH ST", "10027", "none", "N", "30", "C", "2025-01-01")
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
        Optional<NeighborhoodReport> result = processor.getNeighborhoodReport("Harlem");

        assertTrue(result.isPresent());
        NeighborhoodReport report = result.get();
        assertEquals(3, report.restaurantCount);
        assertEquals(4.0, report.averageRating, 0.001);
        assertEquals(20.0, report.averageInspectionScore, 0.001);
        assertEquals(3.0, report.averagePriceLevel, 0.001);
        assertEquals(Collections.singletonList("Pizza"), report.mostCommonCuisines);
    }

    @Test
    public void testGetNeighborhoodReport_TieForMostCommonCuisine() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("R1", "10027", "Thai", "4.0", "2"),
                        new Rating("R2", "10027", "Pizza", "4.0", "2"),
                        new Rating("R3", "10027", "Cafe", "4.0", "2"),
                        new Rating("R4", "10027", "Thai", "4.0", "2"),
                        new Rating("R5", "10027", "Pizza", "4.0", "2")
                );
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.singletonList(
                        new Inspection("R1", "MANHATTAN", "BROADWAY", "10027", "none", "N", "12", "A", "2025-01-01")
                );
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
        Optional<NeighborhoodReport> result = processor.getNeighborhoodReport("Harlem");

        assertTrue(result.isPresent());
        assertEquals(Arrays.asList("Pizza", "Thai"), result.get().mostCommonCuisines);
    }

    @Test
    public void testGetNeighborhoodReport_CaseInsensitiveAndTrimmed() {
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
                return Collections.singletonList(
                        new Inspection("JOE'S PIZZA", "MANHATTAN", "BROADWAY", "10027", "none", "N", "8", "A", "2025-01-01")
                );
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
        Optional<NeighborhoodReport> result = processor.getNeighborhoodReport("  hArLeM ");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().restaurantCount);
        assertEquals(4.5, result.get().averageRating, 0.001);
        assertEquals(8.0, result.get().averageInspectionScore, 0.001);
        assertEquals(2.0, result.get().averagePriceLevel, 0.001);
        assertEquals(Collections.singletonList("Pizza"), result.get().mostCommonCuisines);
    }

    @Test
    public void testGetNeighborhoodReport_MissingInspectionAndNonNumericValues() {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("R1", "10027", "Pizza", null, "2"),
                        new Rating("R2", "10027", "", "bad", "")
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
        Optional<NeighborhoodReport> result = processor.getNeighborhoodReport("Harlem");

        assertTrue(result.isPresent());
        NeighborhoodReport report = result.get();
        assertEquals(2, report.restaurantCount);
        assertTrue(Double.isNaN(report.averageRating));
        assertTrue(Double.isNaN(report.averageInspectionScore));
        assertEquals(2.0, report.averagePriceLevel, 0.001);
        assertEquals(Collections.singletonList("Pizza"), report.mostCommonCuisines);
    }

    @Test
    public void testGetNeighborhoodReport_NoRestaurantsFound() {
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
        Optional<NeighborhoodReport> result = processor.getNeighborhoodReport("SoHo");

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetNeighborhoodReport_NullNeighborhood() {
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
                () -> processor.getNeighborhoodReport(null));
    }

    @Test
    public void testGetNeighborhoodReport_BlankNeighborhood() {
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
                () -> processor.getNeighborhoodReport("   "));
    }
}
