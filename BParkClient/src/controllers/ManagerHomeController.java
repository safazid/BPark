package controllers;

import client.ChatClient;
import client.ClientUI;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.stream.IntStream;

import javax.swing.filechooser.FileSystemView;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
/**
 * Controller for the Manager Home screen in the BPARK smart parking system.
 *
 * <p>This screen provides full access to managerial features, including:</p>
 * <ul>
 *     <li>Registering and viewing subscribers</li>
 *     <li>Viewing active reservations</li>
 *     <li>Generating parking-related reports</li>
 *     <li>Exporting reports to PDF or CSV (saved directly to the user's Desktop)</li>
 *     <li>Visualizing reports as charts</li>
 *     <li>Refreshing real-time spot status</li>
 *     <li>Logging out</li>
 * </ul>
 *
 * <p>Communication is handled via {@link client.ChatClient} and {@link client.ClientUI}.
 * Reports are displayed using a {@link javafx.scene.control.TextArea}, and exported using
 * OpenPDF (for PDF) and Java I/O (for CSV). Exported files are saved to the Desktop path
 * resolved dynamically via {@code FileSystemView}.</p>
 *
 * <p>Supported report types include:</p>
 * <ul>
 *     <li>Spot Status Report</li>
 *     <li>Parking Time Report</li>
 *     <li>Subscriber Usage Report (summary and detailed)</li>
 * </ul>
 */
public class ManagerHomeController {

    /**
     * Static reference to the current instance of {@code ManagerHomeController}.
     * <p>
     * Used to allow global access to controller methods or properties.
     * Must be initialized in the controller's {@code initialize()} method.
     * </p>
     */
    public static ManagerHomeController instance;

    @FXML private ComboBox<Integer> monthCombo;      /** Dropdown for selecting report month*/
    @FXML private ComboBox<Integer> yearCombo;       /** Dropdown for selecting report year*/
    @FXML private TextArea outputArea;               /** Text area to display report results*/

    /**
     * Initializes the controller by setting default month/year selections
     * and registering this instance in the ChatClient.
     */
    @FXML
    public void initialize() {
        instance = this;
        ChatClient.managerHomeController = this;

        // Populate month and year dropdowns
        monthCombo.getItems().addAll(IntStream.rangeClosed(1, 12).boxed().toList());
        monthCombo.setValue(6); // default month
        yearCombo.getItems().addAll(IntStream.rangeClosed(2022, 2026).boxed().toList());
        yearCombo.setValue(2025); // default year
    }

    // =================== Navigation Buttons ===================
    /**
     * Opens the Register Subscriber screen for creating a new subscriber.
     */
    @FXML
    private void goToRegister() {
        openWindow("RegisterSubscriber.fxml", "Register New Subscriber");
    }
    /**
     * Sends a request to the server to retrieve the full subscriber list.
     * Also sets the calling context to 'Manager'.
     */
    @FXML
    private void goToViewSubscribers() {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_all_subscribers");

        ChatClient.isCallerManagerForSubscribers = true;
        ChatClient.getClient().setCallerStage((Stage) outputArea.getScene().getWindow());

        ClientUI.chat.sendMessageToServer(msg);
    }
    /**
     * Requests a list of all active reservations from the server.
     * Marks the request as originating from the Manager role.
     */
    @FXML
    private void showActiveReservations() {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_active_reservations");

        ChatClient.setCalledFromManager(true);
        ChatClient.getClient().setCallerStage((Stage) outputArea.getScene().getWindow());
        ChatClient.setActiveReservationsOpen(false);

        ClientUI.chat.sendMessageToServer(msg);
    }

    // =================== Reports (Dynamic by Month/Year) ===================
    /**
     * Sends a request to fetch the parking time report for a specific month and year.
     * Displays an error if month or year is not selected.
     */
    @FXML
    private void showParkingTimeReportWithParams() {
        Integer month = monthCombo.getValue();
        Integer year = yearCombo.getValue();
        if (month == null || year == null) {
            showError("Please select both month and year.");
            return;
        }

        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_parking_time_report_for_month");
        msg.add(String.valueOf(month));
        msg.add(String.valueOf(year));

        ClientUI.chat.sendMessageToServer(msg);
    }
    /**
     * Sends a request to fetch the subscriber usage report for a specific month and year.
     * Displays an error if month or year is not selected.
     */
    @FXML
    private void showSubscriberUsageReportWithParams() {
        Integer month = monthCombo.getValue();
        Integer year = yearCombo.getValue();
        if (month == null || year == null) {
            showError("Please select both month and year.");
            return;
        }

        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_subscriber_usage_report_custom");
        msg.add(String.valueOf(month));
        msg.add(String.valueOf(year));

        ClientUI.chat.sendMessageToServer(msg);
    }

    // =================== Reports (General) ===================
    /**
     * Sends a request to the server to fetch the general (all-time) parking time report.
     */
    @FXML
    private void showParkingTimeReport() {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_parking_time_report");
        ClientUI.chat.sendMessageToServer(msg);
    }
    /**
     * Sends a request to the server to fetch the current status of all subscribers.
     */
    @FXML
    private void showSubscriberStatusReport() {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_subscriber_status_report");
        ClientUI.chat.sendMessageToServer(msg);
    }
    /**
     * Sends a request to retrieve the latest availability status of parking spots.
     */
    @FXML
    private void refreshSpotStatus() {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_available_spots");
        ClientUI.chat.sendMessageToServer(msg);
    }

    // =================== Logout ===================
    /**
     * Logs out the manager, closes the connection to the server,
     * and redirects to the login screen.
     */
    @FXML
    private void handleLogout() {
        try {
            // Inform server of logout
            ArrayList<String> logoutMsg = new ArrayList<>();
            logoutMsg.add("logout");
            ClientUI.chat.sendMessageToServer(logoutMsg);
            Thread.sleep(300);
            ChatClient.getClient().closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Login");
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) outputArea.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =================== Display and Export ===================

    /**
     * Displays the given report text in the output area.
     *
     * @param text the report content to display
     */
    public void displayOutput(String text) {
        outputArea.setText(text);
    }

    /**
     * Opens a new window based on the given FXML file path and window title.
     *
     * @param fxmlPath the path to the FXML file to load
     * @param title    the title of the new window
     */
    private void openWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Exports the report currently shown in the {@code outputArea} as a PDF file.
     *
     * <p>The report type is auto-detected based on its content and determines the PDF filename
     * (e.g., "SpotStatusReport.pdf", "ParkingTimeReport.pdf", etc.).</p>
     *
     * <p>The content is formatted using OpenPDF and saved directly to the user's Desktop,
     * using a cross-platform-compatible method based on {@code FileSystemView}.</p>
     *
     * <p>If no report is available, the export is aborted and an error alert is shown.</p>
     */
    @FXML
    private void exportReportAsPDF() {
        String report = outputArea.getText();
        if (report.isEmpty()) return;

        try {
            String fileName = "ManagerReport.pdf";
            if (report.contains("Spot")) fileName = "SpotStatusReport.pdf";
            else if (report.contains("Code=")) fileName = "ParkingTimeReport.pdf";
            else if (report.contains("Subscriber=") || report.contains("Subscriber ID:")) fileName = "SubscriberUsageReport.pdf";

            String desktopPath = FileSystemView.getFileSystemView().getHomeDirectory().getAbsolutePath();
            FileOutputStream fos = new FileOutputStream(desktopPath + File.separator + fileName);
           
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            Paragraph title = new Paragraph("📋 Manager Report\n\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            // Spot Status Table
            if (report.contains("Spot")) {
                PdfPTable table = new PdfPTable(2);
                table.addCell("Spot");
                table.addCell("Status");
                for (String line : report.split("\n")) {
                    if (line.startsWith("Spot")) {
                        String[] parts = line.split(": ");
                        if (parts.length == 2) {
                            table.addCell(parts[0].trim());
                            table.addCell(parts[1].trim());
                        }
                    }
                }
                document.add(table);
            }

            // Parking Time Table
            else if (report.contains("Code=")) {
                PdfPTable table = new PdfPTable(4);
                table.addCell("Code");
                table.addCell("Entry");
                table.addCell("Exit");
                table.addCell("Type");

                for (String line : report.split(";\n?")) {
                    String code = "", entry = "", exit = "", type = "";
                    for (String part : line.split(",")) {
                        if (part.startsWith("Code=")) code = part.substring(5);
                        else if (part.startsWith("Entry=")) entry = part.substring(6);
                        else if (part.startsWith("Exit=")) exit = part.substring(5);
                        else if (part.startsWith("Type=")) type = part.substring(5);
                    }
                    if (!code.isEmpty()) {
                        table.addCell(code);
                        table.addCell(entry);
                        table.addCell(exit);
                        table.addCell(type);
                    }
                }
                document.add(table);
            }

            // Subscriber Usage Table (summary version)
            else if (report.contains("Subscriber=")) {
                PdfPTable table = new PdfPTable(4);
                table.addCell("Subscriber ID");
                table.addCell("Name");
                table.addCell("Usage Count");
                table.addCell("Usage Types");

                for (String line : report.split(";\n?")) {
                    String id = "", name = "", count = "", types = "";
                    for (String part : line.split(", ")) {
                        if (part.startsWith("Subscriber=")) id = part.substring(11);
                        else if (part.startsWith("Name=")) name = part.substring(5);
                        else if (part.startsWith("Usage=")) {
                            int i = part.indexOf('(');
                            count = i > 0 ? part.substring(6, i).trim() : part.substring(6);
                            types = i > 0 ? part.substring(i + 1, part.length() - 1) : "";
                        }
                    }
                    table.addCell(id);
                    table.addCell(name);
                    table.addCell(count);
                    table.addCell(types);
                }
                document.add(table);
            }

            // Subscriber Usage Table (detailed version)
            else if (report.contains("Subscriber ID:")) {
                PdfPTable table = new PdfPTable(4);
                table.addCell("Subscriber ID");
                table.addCell("Username");
                table.addCell("Usage Count");
                table.addCell("Usage Types");

                String id = "", name = "", count = "", types = "";
                for (String line : report.split("\n")) {
                    if (line.contains("Subscriber ID:")) id = line.split(":")[1].trim();
                    else if (line.contains("Username:")) name = line.split(":")[1].trim();
                    else if (line.contains("Total Usage:")) count = line.split(":")[1].trim().split(" ")[0];
                    else if (line.contains("Types of Usage:")) {
                        types = line.split(":")[1].trim();
                        table.addCell(id);
                        table.addCell(name);
                        table.addCell(count);
                        table.addCell(types);
                    }
                }
                document.add(table);
            }

            document.close();
            showSuccess("PDF exported successfully as " + fileName + "!");
        } catch (Exception e) {
            e.printStackTrace();
            showError("❌ Failed to export PDF.");
        }
    }

    /**
     * Exports the report currently shown in the {@code outputArea} as a CSV file.
     * <p>
     * The report content is cleaned and transformed into comma-separated format,
     * then saved automatically to the user's Desktop using the system's file path.
     * </p>
     *
     * <p>The report type (Spot Status, Parking Time, or Subscriber Usage) is detected
     * based on the content and an appropriate filename is chosen.</p>
     *
     * <p>If no report is present, the export is aborted with an error alert.</p>
     */
    @FXML
    private void exportReportAsCSV() {
        String report = outputArea.getText();
        if (report.isEmpty()) {
            showError("❌ No data to export.");
            return;
        }

        try {
            String fileName = "ManagerReport.csv";
            String[] lines = report.split("\n");

            if (lines.length > 0) {
                if (lines[0].contains("Spot Status")) fileName = "SpotStatusReport.csv";
                else if (lines[0].contains("Subscriber") || lines[0].contains("Usage=")) fileName = "SubscriberUsageReport.csv";
                else if (lines[0].contains("Code=") && lines[0].contains("Entry=")) fileName = "ParkingTimeReport.csv";
            }
            
            String desktopPath = FileSystemView.getFileSystemView().getHomeDirectory().getAbsolutePath();
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(desktopPath + File.separator + fileName), StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    String cleanLine = line.replaceAll("[^\\x20-\\x7E]", "")  // Remove non-printables
                                           .replace(" | ", ",")
                                           .replace("=", ":")
                                           .replace(";", "")
                                           .replace("\t", ",");
                    writer.write(cleanLine + "\n");
                }
                showSuccess("✅ Report exported as CSV to: " + fileName);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("❌ Failed to export CSV.");
        }
    }

    /**
     * Opens the chart window and visualizes the current report as a graph/chart.
     * If no report is available, the operation is ignored.
     */
    @FXML
    private void showReportAsChart() {
        String data = outputArea.getText();
        if (data.isEmpty()) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ReportChart.fxml"));
            Parent root = loader.load();

            ReportChartController controller = loader.getController();
            controller.loadChart(data);

            Stage stage = new Stage();
            stage.setTitle("📊 Report Chart");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Displays a success alert dialog with the given message.
     *
     * @param msg the success message to show
     */
    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export");
        alert.setHeaderText(null);
        alert.setContentText("✅ " + msg);
        alert.showAndWait();
    }

    /**
     * Displays an error alert dialog with the given message.
     *
     * @param msg the error message to show
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText("❌ " + msg);
        alert.showAndWait();
    }
}
