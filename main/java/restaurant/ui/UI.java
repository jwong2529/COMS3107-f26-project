package restaurant.ui;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.RestaurantSummary;
import restaurant.processor.RestaurantProcessor;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UI {
    private RestaurantProcessor processor;

    public UI(RestaurantProcessor rp){
        this.processor = rp;
    }

    public void doInspectionForRestaurant(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<Inspection> inspection = processor.getInspectionForRestaurant(name.toUpperCase());
        if (inspection.isEmpty()) {
            doNoDataFound();
            return;
        }
        System.out.println(inspection.get());
    }

    public void doRestaurantInfo(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<RestaurantSummary> summary = processor.getRestaurantInfo(name);
        if (summary.isEmpty()) {
            doNoDataFound();
            return;
        }
        System.out.println(summary.get());
    }

    public void doRestaurantsInNeighborhood(Scanner scanner){
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        List<RestaurantSummary> list = processor.getRestaurantsInNeighborhood(name);
        if (list.isEmpty()) {
            doNoDataFound();
            return;
        }
        list.forEach(r -> System.out.println(r));
    }

    public void doRestaurantsByNeighborhoodAndCuisine(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        System.out.println("Enter a cuisine type: ");
        String cuisineType = scanner.nextLine().trim();
        List<RestaurantSummary> list = processor.getRestaurantsByNeighborhoodAndCuisineType(name, cuisineType);
        if (list.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }
        list.forEach(r -> System.out.println(r));
    }

    public void doRestaurantsInNeighborhoodReport(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        Optional<NeighborhoodReport> report = processor.getNeighborhoodReport(name);
        if (report.isEmpty()) {
            System.out.println("No restaurants found");
            return;
        }
        System.out.println(report.get());
    }

    public void doInvalidSelection() {
        System.out.println("Invalid selection");
    }

    public void doNoDataFound() {
        System.out.println("No data found");
    }

    public void showMenu(){
        System.out.println("1: Show inspection for restaurant\n2: Show restaurant info\n3: Get restaurants in neighborhood\n4: Search by neighborhood and cuisine\n6: Neighborhood report\n0: Exit");
    }

    public void start() {

        Scanner scanner = new Scanner(System.in);
        while (true){
            showMenu();
            System.out.println("Hello! Please select an option: ");
            String option = scanner.nextLine().trim();
            if (option.equals("1")){
                doInspectionForRestaurant(scanner);
            } else if (option.equals("2")){
                doRestaurantInfo(scanner);
            } else if (option.equals("3")){
                doRestaurantsInNeighborhood(scanner);
            } else if (option.equals("4")) {
                doRestaurantsByNeighborhoodAndCuisine(scanner);
            } else if (option.equals("6")) {
                doRestaurantsInNeighborhoodReport(scanner);
            } else if (option.equals("0")){
                break;
            } else {
                doInvalidSelection();
            }
        }

    }
}

