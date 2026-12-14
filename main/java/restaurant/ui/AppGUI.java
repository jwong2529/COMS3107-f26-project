package restaurant.ui;

import restaurant.common.Inspection;
import restaurant.common.NeighborhoodReport;
import restaurant.common.RestaurantSummary;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class AppGUI extends JFrame {

    private final RestaurantProcessor processor;
    private final JTextArea outputArea;

    public AppGUI(RestaurantProcessor processor) {
        this.processor = processor;
        this.outputArea = new JTextArea();

        setTitle("NYC Restaurant Explorer");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inspection", createSingleInputPanel("Restaurant Name:", "Search", this::handleInspection));
        tabs.addTab("Restaurant Info", createSingleInputPanel("Restaurant Name:", "Search", this::handleRestaurantInfo));
        tabs.addTab("Neighborhood", createSingleInputPanel("Neighborhood:", "Search", this::handleNeighborhood));
        tabs.addTab("Neighborhood & Cuisine", createNeighborhoodAndCuisinePanel());
        tabs.addTab("Best by Cuisine",
                createSingleInputPanel("Neighborhood:", "Search", this::handleBestByCuisine));
        tabs.addTab("Neighborhood Report", createSingleInputPanel("Neighborhood:", "Generate Report", this::handleNeighborhoodReport));
        tabs.addTab("By Price", createPricePanel());

        outputArea.setEditable(false);
        outputArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setMargin(new Insets(10, 10, 10, 10));

        add(tabs, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
    }

    private JPanel createSingleInputPanel(String labelText, String buttonText, Consumer<String> onSubmit) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JTextField inputField = new JTextField(24);
        JButton submitButton = new JButton(buttonText);

        submitButton.addActionListener(e -> runAction(() -> onSubmit.accept(inputField.getText())));
        inputField.addActionListener(e -> submitButton.doClick());

        panel.add(new JLabel(labelText));
        panel.add(inputField);
        panel.add(submitButton);
        return panel;
    }

    private JPanel createNeighborhoodAndCuisinePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JTextField neighborhoodField = new JTextField(16);
        JTextField cuisineField = new JTextField(16);
        JButton searchButton = new JButton("Search");

        searchButton.addActionListener(e -> runAction(() ->
                handleNeighborhoodAndCuisine(neighborhoodField.getText(), cuisineField.getText())));
        cuisineField.addActionListener(e -> searchButton.doClick());

        panel.add(new JLabel("Neighborhood:"));
        panel.add(neighborhoodField);
        panel.add(new JLabel("Cuisine:"));
        panel.add(cuisineField);
        panel.add(searchButton);
        return panel;
    }

    private JPanel createPricePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JTextField neighborhoodField = new JTextField(16);
        JTextField priceField = new JTextField(4);
        JButton searchButton = new JButton("Search");

        JLabel neighborhoodLabel = new JLabel("Neighborhood:");
        neighborhoodLabel.setLabelFor(neighborhoodField);
        JLabel priceLabel = new JLabel("Maximum price level (1–4):");
        priceLabel.setLabelFor(priceField);

        searchButton.addActionListener(e -> runAction(() -> {
            int maxPriceLevel;
            try {
                maxPriceLevel = Integer.parseInt(priceField.getText().trim());
            } catch (NumberFormatException ex) {
                showInvalidPrice(priceField);
                return;
            }
            if (maxPriceLevel < 1 || maxPriceLevel > 4) {
                showInvalidPrice(priceField);
                return;
            }
            displaySummaryList(processor.getRestaurantsByPriceLevel(
                    neighborhoodField.getText(), maxPriceLevel), "No restaurants found");
        }));
        neighborhoodField.addActionListener(e -> priceField.requestFocusInWindow());
        priceField.addActionListener(e -> searchButton.doClick());

        panel.add(neighborhoodLabel);
        panel.add(neighborhoodField);
        panel.add(priceLabel);
        panel.add(priceField);
        panel.add(searchButton);
        return panel;
    }

    private void showInvalidPrice(JTextField priceField) {
        outputArea.setText("Invalid selection");
        priceField.requestFocusInWindow();
        priceField.selectAll();
    }

    private void handleInspection(String restaurantName) {
        Optional<Inspection> inspection = processor.getInspectionForRestaurant(restaurantName.trim().toUpperCase());
        if (inspection.isEmpty()) {
            outputArea.setText("No data found");
            return;
        }
        outputArea.setText(inspection.get().toString());
    }

    private void handleRestaurantInfo(String restaurantName) {
        Optional<RestaurantSummary> summary = processor.getRestaurantInfo(restaurantName.trim());
        if (summary.isEmpty()) {
            outputArea.setText("No data found");
            return;
        }
        outputArea.setText(formatSummary(summary.get()));
    }

    private void handleNeighborhood(String neighborhood) {
        List<RestaurantSummary> list = processor.getRestaurantsInNeighborhood(neighborhood.trim());
        displaySummaryList(list, "No data found");
    }

    private void handleNeighborhoodAndCuisine(String neighborhood, String cuisineType) {
        List<RestaurantSummary> list = processor.getRestaurantsByNeighborhoodAndCuisineType(
                neighborhood.trim(), cuisineType.trim());
        displaySummaryList(list, "No restaurants found");
    }

    private void handleBestByCuisine(String neighborhood) {
        displaySummaryList(processor.getBestRestaurantsByCuisineInNeighborhood(neighborhood),
                "No restaurants found");
    }

    private void handleNeighborhoodReport(String neighborhood) {
        Optional<NeighborhoodReport> report = processor.getNeighborhoodReport(neighborhood.trim());
        if (report.isEmpty()) {
            outputArea.setText("No restaurants found");
            return;
        }
        outputArea.setText(report.get().toString());
    }

    private void displaySummaryList(List<RestaurantSummary> list, String emptyMessage) {
        if (list.isEmpty()) {
            outputArea.setText(emptyMessage);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Found ").append(list.size()).append(" restaurant(s):\n\n");
        for (int i = 0; i < list.size(); i++) {
            sb.append(i + 1).append(". ").append(formatSummary(list.get(i))).append("\n\n");
        }
        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);
    }

    private String formatSummary(RestaurantSummary s) {
        return s.restaurant + " (" + s.street + ", " + s.zip + ")\n"
                + "   Cuisine: " + s.cuisine
                + " | Rating: " + s.rating
                + " | Price: " + s.priceLevel
                + " | Grade: " + s.inspectionGrade + " (Score: " + s.inspectionScore + ")";
    }

    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            outputArea.setText(e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                InspectionReader ir = new InspectionReader("inspections.csv");
                RatingReader rr = new RatingReader("ratings.csv");
                ZipCodeReader zcr = new ZipCodeReader("nyc-zip-codes.csv");
                RestaurantProcessor processor = new RestaurantProcessor(rr, ir, zcr);
                new AppGUI(processor).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Failed to load data: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
