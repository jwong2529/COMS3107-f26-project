package restaurant.processor;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;

import java.util.*;


public class RestaurantProcessor {

    protected final List<Rating> ratings;
    protected final List<Inspection> inspections;
    protected final List<ZipCode> zipCodes;

    public RestaurantProcessor(RatingReader ratingReader,
                               InspectionReader inspectionReader,
                               ZipCodeReader zipCodeReader) {
        Objects.requireNonNull(ratingReader, "ratingReader must not be null");
        Objects.requireNonNull(inspectionReader, "inspectionReader must not be null");
        Objects.requireNonNull(zipCodeReader, "zipCodeReader must not be null");

        // Load each file once; unmodifiable so callers can't change our data.
        this.ratings = Collections.unmodifiableList(ratingReader.readRatings());
        this.inspections = Collections.unmodifiableList(inspectionReader.readInspections());
        this.zipCodes = Collections.unmodifiableList(zipCodeReader.readZipCodes());
    }



    public Optional<Inspection> getInspectionForRestaurant(String dba) {
        requireNonBlank(dba, "Restaurant name");
        for (Inspection inspection : inspections) {
            if (sameText(inspection.restaurant, dba)) {
                return Optional.of(inspection);
            }
        }
        return Optional.empty();
    }


    public List<RestaurantSummary> getRestaurantsInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode z : zipCodes) {
            // System.out.println(z.neighborhood);
            if (sameText(z.neighborhood, neighborhood)) {
                zipsInNeighborhood.add(z.zip.trim());
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.zip != null && zipsInNeighborhood.contains(r.zip.trim())) {
                results.add(buildSummary(r));
            }
        }

        results.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));
        return results;
    }

    public List<RestaurantSummary> getRestaurantsByNeighborhoodAndCuisineType(String neighborhood, String cuisineType) {
        requireNonBlank(neighborhood, "Neighborhood");
        requireNonBlank(cuisineType, "Cuisine type");

        List<RestaurantSummary> restaurantsByNeighborhood = getRestaurantsInNeighborhood(neighborhood);

        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary summary : restaurantsByNeighborhood) {
            if (sameText(summary.cuisine, cuisineType)) {
                results.add(summary);
            }    
        }
        return results;
    }

    public Optional<RestaurantSummary> getRestaurantInfo(String name) {
        requireNonBlank(name, "Name");
        Optional<RestaurantSummary> summary = Optional.empty();
        for (Rating r : ratings) {
            if (sameText(r.restaurant, name)) {
                summary = Optional.of(buildSummary(r));
                break;
            }
        }
        return summary;
    }

    public List<RestaurantSummary> getBestRestaurantsByCuisineInNeighborhood(String neighborhood) {
        List<RestaurantSummary> restaurants = getRestaurantsInNeighborhood(neighborhood);
        Map<String, List<RestaurantSummary>> bestByCuisine = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (RestaurantSummary summary : restaurants) {
            Double rating = parseDoubleOrNull(summary.rating);
            if (summary.cuisine == null || summary.cuisine.isBlank()
                    || rating == null || !Double.isFinite(rating)) {
                continue;
            }

            String cuisine = summary.cuisine.trim();
            List<RestaurantSummary> best = bestByCuisine.get(cuisine);
            if (best == null) {
                best = new ArrayList<>();
                best.add(summary);
                bestByCuisine.put(cuisine, best);
                continue;
            }

            double bestRating = Double.parseDouble(best.get(0).rating.trim());
            if (rating > bestRating) {
                best.clear();
                best.add(summary);
            } else if (rating == bestRating) {
                best.add(summary);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (List<RestaurantSummary> best : bestByCuisine.values()) {
            results.addAll(best);
        }
        return results;
    }

    public List<RestaurantSummary> getRestaurantsByPriceLevel(String neighborhood, int maxPriceLevel) {
        requireNonBlank(neighborhood, "Neighborhood");
        if (maxPriceLevel < 1 || maxPriceLevel > 4) {
            throw new IllegalArgumentException("Price level must be between 1 and 4.");
        }

        List<RestaurantSummary> restaurants = getRestaurantsInNeighborhood(neighborhood);
        List<List<RestaurantSummary>> byPriceLevel = new ArrayList<>();
        for (int level = 1; level <= maxPriceLevel; level++) {
            byPriceLevel.add(new ArrayList<>());
        }
        for (RestaurantSummary summary : restaurants) {
            if (summary.priceLevel == null) {
                continue;
            }

            int level;
            try {
                level = Integer.parseInt(summary.priceLevel.trim());
            } catch (NumberFormatException e) {
                continue;
            }
            if (level >= 1 && level <= maxPriceLevel) {
                byPriceLevel.get(level - 1).add(summary);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (int level = maxPriceLevel; level >= 1; level--) {
            results.addAll(byPriceLevel.get(level - 1));
        }
        return results;
    }

    public Optional<NeighborhoodReport> getNeighborhoodReport(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        List<RestaurantSummary> restaurants = getRestaurantsInNeighborhood(neighborhood);
        if (restaurants.isEmpty()) {
            return Optional.empty();
        }

        double ratingSum = 0;
        int ratingCount = 0;
        double scoreSum = 0;
        int scoreCount = 0;
        double priceSum = 0;
        int priceCount = 0;
        Map<String, Integer> cuisineCounts = new HashMap<>();

        for (RestaurantSummary summary : restaurants) {
            Double rating = parseDoubleOrNull(summary.rating);
            if (rating != null) {
                ratingSum += rating;
                ratingCount++;
            }

            Double score = parseDoubleOrNull(summary.inspectionScore);
            if (score != null) {
                scoreSum += score;
                scoreCount++;
            }

            Double price = parseDoubleOrNull(summary.priceLevel);
            if (price != null) {
                priceSum += price;
                priceCount++;
            }

            if (summary.cuisine != null && !summary.cuisine.isBlank()) {
                String cuisine = summary.cuisine.trim();
                cuisineCounts.put(cuisine, cuisineCounts.getOrDefault(cuisine, 0) + 1);
            }
        }

        int maxCount = 0;
        for (int count : cuisineCounts.values()) {
            if (count > maxCount) {
                maxCount = count;
            }
        }

        List<String> mostCommonCuisines = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : cuisineCounts.entrySet()) {
            if (entry.getValue() == maxCount) {
                mostCommonCuisines.add(entry.getKey());
            }
        }
        mostCommonCuisines.sort(String::compareToIgnoreCase);

        double averageRating = ratingCount == 0 ? Double.NaN : ratingSum / ratingCount;
        double averageScore = scoreCount == 0 ? Double.NaN : scoreSum / scoreCount;
        double averagePrice = priceCount == 0 ? Double.NaN : priceSum / priceCount;

        return Optional.of(new NeighborhoodReport(
                restaurants.size(),
                averageRating,
                averageScore,
                averagePrice,
                mostCommonCuisines
        ));
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Joins a rating with its inspection (matched by restaurant name). */
    RestaurantSummary buildSummary(Rating r) {
        Optional<Inspection> inspection = Optional.empty();//findInspection(r.restaurant);
        for (Inspection in : inspections) {
            if (sameText(in.restaurant, r.restaurant)) {
                inspection = Optional.of(in);
                break;
            }
        }

        // A restaurant in ratings.csv might still be missing from inspections.csv.
        String street = inspection.map(i -> i.street).orElse("N/A");
        String grade = inspection.map(i -> i.grade).orElse("N/A");
        String score = inspection.map(i -> i.score).orElse("N/A");

        return new RestaurantSummary(
                r.restaurant, street, r.zip, r.cuisine, r.rating, r.priceLevel, grade, score);
    }

    static boolean sameText(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static Double parseDoubleOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
    }
}
