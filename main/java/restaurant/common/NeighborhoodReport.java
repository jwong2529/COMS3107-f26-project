package restaurant.common;

import java.util.Collections;
import java.util.List;

public class NeighborhoodReport {
    public final int restaurantCount;
    public final double averageRating;
    public final double averageInspectionScore;
    public final double averagePriceLevel;
    public final List<String> mostCommonCuisines;

    public NeighborhoodReport(int restaurantCount,
                              double averageRating,
                              double averageInspectionScore,
                              double averagePriceLevel,
                              List<String> mostCommonCuisines) {
        this.restaurantCount = restaurantCount;
        this.averageRating = averageRating;
        this.averageInspectionScore = averageInspectionScore;
        this.averagePriceLevel = averagePriceLevel;
        this.mostCommonCuisines = Collections.unmodifiableList(mostCommonCuisines);
    }

    @Override
    public String toString() {
        String ratingStr = Double.isNaN(averageRating) ? "N/A" : String.format("%.2f", averageRating);
        String scoreStr = Double.isNaN(averageInspectionScore) ? "N/A" : String.format("%.2f", averageInspectionScore);
        String priceStr = Double.isNaN(averagePriceLevel) ? "N/A" : String.format("%.2f", averagePriceLevel);
        String cuisinesStr = mostCommonCuisines.isEmpty() ? "N/A" : String.join(", ", mostCommonCuisines);

        return "Number of restaurants: " + restaurantCount + "\n"
                + "Average review rating: " + ratingStr + "\n"
                + "Average inspection score: " + scoreStr + "\n"
                + "Average price level: " + priceStr + "\n"
                + "Most common cuisine: " + cuisinesStr;
    }
}
