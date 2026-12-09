package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Controller class for the Active Reservations screen in the BPARK system.
 * Displays both pending reservations and active deliveries that haven't been retrieved.
 *
 * Features:
 * - Dynamically populates a TableView with reservation data.
 * - Handles navigation logic depending on user role (Attendant or Manager).
 * - Provides a clear separation between UI logic and data representation via inner Reservation class.
 *
 * This controller is invoked by ChatClient when a "get_active_reservations" request is made.
 */
public class ActiveReservationsController {

    // === FXML UI components ===
    /** TableView displaying the reservations data. */
    @FXML private TableView<Reservation> reservationTable;
    
    /** Table column for subscriber names. */
    @FXML private TableColumn<Reservation, String> subscriberCol;
    
    /** Table column for reservation codes. */
    @FXML private TableColumn<Reservation, String> codeCol;
    
    /** Table column for reservation entry times. */
    @FXML private TableColumn<Reservation, String> dateCol;
    
    /** Table column for vehicle status (e.g., Delivered, Pending). */
    @FXML private TableColumn<Reservation, String> statusCol;
    
    /** Table column for expected end time. */
    @FXML private TableColumn<Reservation, String> endTimeCol;
    
    /** Table column indicating if the reservation was extended. */
    @FXML private TableColumn<Reservation, String> extensionCol;
    
    /** Table column showing total duration of reservation. */
    @FXML private TableColumn<Reservation, String> durationCol;

    /** Flag to determine if the user viewing this screen is a manager. */
    private boolean calledFromManager = false;

    /** Observable list storing the reservations to be displayed in the table. */
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();

    /**
     * Sets the source of this screen (Manager or Attendant).
     * 
     * @param value true if opened by Manager, false if opened by Attendant
     */
    public void setCalledFromManager(boolean value) {
        this.calledFromManager = value;
    }

    // === Initialization ===
    /**
     * Initializes the controller after the FXML is loaded.
     * Binds table columns to corresponding properties in the {@code Reservation} class.
     */
    public void initialize() {
        client.ChatClient.activeReservationsController = this;

        // Bind each table column to Reservation field
        subscriberCol.setCellValueFactory(new PropertyValueFactory<>("subscriberName"));
        codeCol.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("entryTime"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("vehicleStatus"));
        endTimeCol.setCellValueFactory(new PropertyValueFactory<>("endTime"));
        extensionCol.setCellValueFactory(new PropertyValueFactory<>("extension"));
        durationCol.setCellValueFactory(new PropertyValueFactory<>("duration"));

        reservationTable.setItems(reservations);
    }

    /**
     * Populates the reservations table with updated data received from the server.
     *
     * @param data A list of CSV strings, each representing a reservation with 7 fields:
     *             subscriber name, reservation code, entry time, vehicle status, end time, extension, and duration.
     */
    public void updateTable(ArrayList<String> data) {
        reservations.clear();
        for (String line : data) {
            String[] parts = line.split(",");
            // Ensure correct data structure
            if (parts.length == 7) {
                reservations.add(new Reservation(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
            }
        }
    }

    /**
     * Handles the Back button logic.
     * <p>Closes this screen and reopens the previous home screen depending on the user role:
     * Manager → ManagerHome, Attendant → AttendantHome.</p>
     */
    @FXML
    private void handleBack() {
        ((Stage) reservationTable.getScene().getWindow()).close();

        if (calledFromManager) {
            openScreen("/controllers/ManagerHome.fxml", "Manager Home");
        } else {
            if (client.ChatClient.attendantHomeStage != null) {
                client.ChatClient.attendantHomeStage.show();
                client.ChatClient.attendantHomeStage.toFront();
                client.ChatClient.attendantHomeStage = null;
            } else {
                openScreen("/controllers/AttendantHome.fxml", "Attendant Home");
            }
        }

        client.ChatClient.setCalledFromManager(false);
        client.ChatClient.setActiveReservationsOpen(false);
    }

    /**
     * Utility method to open a new screen in a new window.
     *
     * @param path  the path to the FXML file
     * @param title the title to set for the new window
     */
    private void openScreen(String path, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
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
     * Represents a single reservation entry displayed in the Active Reservations TableView.
     * Each instance holds all the relevant data for one reservation.
     */
    public static class Reservation {
        private final String subscriberName;
        private final String reservationCode;
        private final String entryTime;
        private final String vehicleStatus;
        private final String endTime;
        private final String extension;
        private final String duration;
        /**
         * Constructs a Reservation object with all required details.
         *
         * @param subscriberName  the subscriber’s full name
         * @param reservationCode the unique reservation code
         * @param entryTime       the time the reservation starts
         * @param vehicleStatus   current status (e.g., "Pending", "Delivered")
         * @param endTime         the expected end time of the reservation
         * @param extension       whether an extension was applied
         * @param duration        total duration of the reservation (e.g., "2h 30m")
         */
        public Reservation(String subscriberName, String reservationCode, String entryTime,
                           String vehicleStatus, String endTime, String extension, String duration) {
            this.subscriberName = subscriberName;
            this.reservationCode = reservationCode;
            this.entryTime = entryTime;
            this.vehicleStatus = vehicleStatus;
            this.endTime = endTime;
            this.extension = extension;
            this.duration = duration;
        }
        /** @return the subscriber's full name */
        public String getSubscriberName() { return subscriberName; }
        
        /** @return the unique reservation code */
        public String getReservationCode() { return reservationCode; }
        
        /** @return the reservation start time */
        public String getEntryTime() { return entryTime; }
        
        /** @return the current vehicle status */
        public String getVehicleStatus() { return vehicleStatus; }
        
        /** @return the expected reservation end time */
        public String getEndTime() { return endTime; }
        
        /** @return whether an extension was applied */
        public String getExtension() { return extension; }
        
        /** @return the total duration of the reservation */
        public String getDuration() { return duration; }
    }
}
