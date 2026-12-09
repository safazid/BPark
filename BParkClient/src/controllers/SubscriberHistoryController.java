package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.*;
import entities.ParkingHistory;
/**
 * Controller for displaying the parking history of a subscriber in a table format.
 *
 * <p>This controller is part of the BPARK smart parking system's Subscriber interface.
 * It provides a graphical table view of the subscriber's parking-related events, including:</p>
 *
 * <ul>
 *     <li>Reservations</li>
 *     <li>Vehicle deliveries</li>
 *     <li>Vehicle retrievals</li>
 *     <li>Time extensions</li>
 *     <li>System notifications</li>
 * </ul>
 *
 * <p>The data is provided by the server via {@link client.ChatClient}, and rendered using
 * JavaFX {@code TableView} with column bindings to {@link entities.ParkingHistory} fields.</p>
 */
public class SubscriberHistoryController {
	
    /** TableView for displaying subscriber parking history records */
    @FXML private TableView<ParkingHistory> historyTable;
  
    /** TableColumn showing the date/time of each parking event */
    @FXML private TableColumn<ParkingHistory, String> dateColumn;
   
    /** TableColumn showing the vehicle details (e.g., type or event type) */
    @FXML private TableColumn<ParkingHistory, String> vehicleColumn;
    
    /** TableColumn showing the duration of each event */
    @FXML private TableColumn<ParkingHistory, String> durationColumn;

    /** Internal tracking of the subscriber code (not used in logic directly) */
    @SuppressWarnings("unused")
    private int subscriberCode;

    /** Static reference to this controller for external access (e.g., from ChatClient) */
    public static SubscriberHistoryController instance;

    /**
     * JavaFX initialization method.
     * Binds table columns to properties of {@link ParkingHistory} and
     * sets up the controller singleton reference.
     */
    @FXML
    public void initialize() {
        instance = this;

        // Setup table column bindings for displaying ParkingHistory fields
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
        vehicleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicle()));
        durationColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDuration()));
    }

    /**
     * Optional method for debugging: logs the intent to request history.
     * Normally the history request is triggered externally from {@link client.ChatClient}.
     */
    @FXML
    private void handleHistory() {
        int code = LoginController.lastSubscriberCode;
        System.out.println("🚀 Sending parking history request for subscriber code: " + code);
        // Normally the ChatClient sends the request and sets the data
    }

    /**
     * Sets the subscriber code for use in logging or potential filtering.
     *
     * @param code the numeric subscriber code
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
        System.out.println("📌 Subscriber code set in controller: " + code);
    }

    /**
     * Populates the table with a list of {@link ParkingHistory} entries received from the server.
     * Ensures that column bindings are applied even if this method is called before `initialize()`.
     *
     * @param history a list of historical parking events to display
     */
    public void setHistoryData(ArrayList<ParkingHistory> history) {
        System.out.println("📊 Loading history into table, size = " + history.size());

        // Safety check: Make sure columns are bound (in case of late initialization)
        if (dateColumn.getCellValueFactory() == null) {
            dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
            vehicleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicle()));
            durationColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDuration()));
        }

        historyTable.getItems().setAll(history); // Fill the table
    }

    /**
     * Triggered when the user presses the "Back" button.
     * Closes the current parking history window.
     */
    @FXML
    private void handleBack() {
        Stage stage = (Stage) historyTable.getScene().getWindow();
        stage.close();
    }
}
