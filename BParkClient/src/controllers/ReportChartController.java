package controllers;

import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.layout.AnchorPane;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller class responsible for dynamically displaying statistical charts
 * based on textual report data in the BPARK smart parking system.
 *
 * <p>This controller is loaded by the Manager interface when the user chooses to view
 * a report as a chart. Based on the content of the report string, the controller parses the
 * text and selects one of the following visualizations:</p>
 *
 * <ul>
 *     <li><b>PieChart</b> for Spot Status Report (Available vs Occupied)</li>
 *     <li><b>BarChart</b> for Parking Time Report (duration in hours per parking code)</li>
 *     <li><b>BarChart</b> for Subscriber Usage Report (number of uses per subscriber)</li>
 * </ul>
 *
 * <p>All charts are displayed within a resizable {@link AnchorPane} layout.</p>
 */
public class ReportChartController {

    /** AnchorPane from the FXML layout where charts will be dynamically injected */
    @FXML private AnchorPane chartPane;

    /**
     * Parses the given raw report text and renders the corresponding chart inside the {@link #chartPane}.
     *
     * <p>The method detects the type of report automatically based on keywords and structures
     * the appropriate chart (PieChart or BarChart):</p>
     * <ul>
     *     <li><code>"Spot"</code>: PieChart showing available vs occupied spots</li>
     *     <li><code>"Code="</code>: BarChart showing total duration per parking code</li>
     *     <li><code>"Subscriber ID:"</code>: BarChart showing usage counts per subscriber</li>
     * </ul>
     *
     * <p>Previous charts are cleared before rendering a new one.</p>
     *
     * @param rawReport the raw textual report data received from the server
     */
    public void loadChart(String rawReport) {
        chartPane.getChildren().clear(); // clear previous chart

        // === PieChart for Spot Status Report ===
        if (rawReport.contains("Spot")) {
            PieChart pieChart = new PieChart();
            pieChart.setTitle("Spot Status");

            // Count how many spots are "Available", "Occupied", etc.
            Map<String, Integer> statusCount = new HashMap<>();
            for (String line : rawReport.split("\n")) {
                if (line.startsWith("Spot")) {
                    String[] parts = line.split(": ");
                    if (parts.length == 2) {
                        String status = parts[1].trim();
                        statusCount.put(status, statusCount.getOrDefault(status, 0) + 1);
                    }
                }
            }

            // Add each status as a slice in the pie chart
            for (Map.Entry<String, Integer> entry : statusCount.entrySet()) {
                pieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }

            // Add the chart to the pane and anchor it
            chartPane.getChildren().add(pieChart);
            AnchorPane.setTopAnchor(pieChart, 0.0);
            AnchorPane.setBottomAnchor(pieChart, 0.0);
            AnchorPane.setLeftAnchor(pieChart, 0.0);
            AnchorPane.setRightAnchor(pieChart, 0.0);
        }

        // === BarChart for Parking Time Report ===
        else if (rawReport.contains("Code=")) {
            BarChart<String, Number> barChart = createBarChart("Parking Code", "Duration (hrs)");
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            // Calculate duration per parking code
            Map<String, Long> totalDuration = new HashMap<>();
            for (String line : rawReport.split(";\n?")) {
                String code = null, entry = null, exit = null;
                for (String part : line.split(",")) {
                    if (part.startsWith("Code=")) code = part.substring(5).trim();
                    else if (part.startsWith("Entry=")) entry = part.substring(6).trim();
                    else if (part.startsWith("Exit=")) exit = part.substring(5).trim();
                }

                // Parse entry/exit and calculate total time parked (in hours)
                if (code != null && entry != null && exit != null) {
                    try {
                        LocalDateTime entryTime = LocalDateTime.parse(entry, formatter);
                        LocalDateTime exitTime = LocalDateTime.parse(exit, formatter);
                        long duration = Duration.between(entryTime, exitTime).toHours();
                        totalDuration.put(code, totalDuration.getOrDefault(code, 0L) + duration);
                    } catch (Exception ignored) {}
                }
            }

            // Add each code-duration pair to the bar chart
            for (Map.Entry<String, Long> e : totalDuration.entrySet()) {
                series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
            }

            barChart.getData().add(series);
            chartPane.getChildren().add(barChart);
            AnchorPane.setTopAnchor(barChart, 0.0);
            AnchorPane.setBottomAnchor(barChart, 0.0);
            AnchorPane.setLeftAnchor(barChart, 0.0);
            AnchorPane.setRightAnchor(barChart, 0.0);
        }

        // === BarChart for Subscriber Usage Report ===
        else if (rawReport.contains("Subscriber ID:")) {
            BarChart<String, Number> barChart = createBarChart("Subscriber", "Usage Count");
            XYChart.Series<String, Number> series = new XYChart.Series<>();

            String[] lines = rawReport.split("\n");
            String currentID = null;

            for (String line : lines) {
                line = line.trim();

                if (line.contains("Subscriber ID:")) {
                    // Extract subscriber ID from the line
                    currentID = line.split("Subscriber ID:")[1].trim();
                }
                else if (line.startsWith("• Username:") || line.startsWith("• Username")) {
                    // Skip username line (optional)
                }
                else if (line.contains("Total Usage:")) {
                    try {
                        // Parse total usage count from the line
                        String countStr = line.split("Total Usage:")[1].trim().split(" ")[0];
                        int count = Integer.parseInt(countStr);

                        // Add data point if usage exists
                        if (currentID != null && count > 0) {
                            series.getData().add(new XYChart.Data<>("ID " + currentID, count));
                        }
                    } catch (Exception e) {
                        System.err.println("❌ Failed to parse count from line: " + line);
                        e.printStackTrace();
                    }
                }
            }

            barChart.getData().add(series);
            chartPane.getChildren().add(barChart);
            AnchorPane.setTopAnchor(barChart, 0.0);
            AnchorPane.setBottomAnchor(barChart, 0.0);
            AnchorPane.setLeftAnchor(barChart, 0.0);
            AnchorPane.setRightAnchor(barChart, 0.0);
        }
    }

    /**
     * Creates a reusable {@link BarChart} instance with labeled axes and animation enabled.
     *
     * @param xLabel the label for the X-axis (category axis)
     * @param yLabel the label for the Y-axis (numeric axis)
     * @return a configured {@link BarChart} without a legend
     */
    private BarChart<String, Number> createBarChart(String xLabel, String yLabel) {
        CategoryAxis xAxis = new CategoryAxis();  // X axis (categories)
        NumberAxis yAxis = new NumberAxis();      // Y axis (numbers)

        xAxis.setLabel(xLabel);
        yAxis.setLabel(yLabel);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);   // Hide legend since we have only 1 series
        chart.setAnimated(true);         // Enable animation for smoother experience

        return chart;
    }
}
