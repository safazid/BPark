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
 * Controller class for displaying the list of all subscribers in a TableView.
 *
 * <p>This screen is accessible by both <b>Attendant</b> and <b>Manager</b> roles
 * in the BPARK system. It displays subscriber details such as:</p>
 * <ul>
 *     <li>Subscription code</li>
 *     <li>Full name</li>
 *     <li>Phone number</li>
 *     <li>Email address</li>
 * </ul>
 *
 * <p>The data is received from the server in the form of CSV-formatted strings,
 * then parsed and displayed in a JavaFX {@link TableView}.</p>
 *
 * <p>Depending on who opened the screen (Attendant or Manager),
 * the Back button will return the user to the correct home screen.</p>
 */
public class ViewSubscribersController {

    // === UI Components ===
   
    /** TableView displaying the list of subscribers */
	@FXML private TableView<Subscriber> subscriberTable;
   
    /** Column for displaying subscriber code */
	@FXML private TableColumn<Subscriber, String> codeCol;
	
    /** Column for displaying subscriber name */
    @FXML private TableColumn<Subscriber, String> nameCol;
    
    /** Column for displaying subscriber phone number */
    @FXML private TableColumn<Subscriber, String> phoneCol;
  
    /** Column for displaying subscriber email address */
    @FXML private TableColumn<Subscriber, String> emailCol;

    // === Internal State ===

    /** True if the screen was opened by the Manager; false if by Attendant */
    private boolean calledFromManager = false;

    /**
     * Sets the context in which this screen was opened (by manager or attendant).
     *
     * @param fromManager {@code true} if opened by a Manager; {@code false} if by an Attendant
     */
    public void setCalledFromManager(boolean fromManager) {
        this.calledFromManager = fromManager;
    }

    /** Observable list holding subscriber data shown in the table */
    private final ObservableList<Subscriber> subscriberData = FXCollections.observableArrayList();

    /**
     * Initializes the table columns and binds them to {@link Subscriber} properties.
     * Automatically invoked by JavaFX when the controller is loaded.
     */
    public void initialize() {
        // Match column names to Subscriber properties
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Bind the list to the table
        subscriberTable.setItems(subscriberData);
    }
    /**
     * Updates the TableView with subscriber data received from the server.
     *
     * @param data A list of subscriber records as strings, each in format:
     *             {@code "code,name,phone,email"}
     */
    public void updateSubscribers(ArrayList<String> data) {
        subscriberData.clear(); // Clear old data before loading new
        for (String row : data) {
            String[] parts = row.split(",");
            if (parts.length >= 4) {
                // Create a new Subscriber object from each row and add to table
                subscriberData.add(new Subscriber(parts[0], parts[1], parts[2], parts[3]));
            }
        }
    }
    /**
     * Navigates back to the appropriate home screen based on who opened the view.
     * Loads either {@code AttendantHome.fxml} or {@code ManagerHome.fxml}.
     */
    @FXML
    private void handleBack() {
        try {
            // Close current window
            Stage currentStage = (Stage) subscriberTable.getScene().getWindow();
            currentStage.close();

            // Determine which screen to go back to
            String fxmlToLoad = calledFromManager
                                ? "/controllers/ManagerHome.fxml"
                                : "/controllers/AttendantHome.fxml";

            // Load and show the correct home screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlToLoad));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("BPARK Home");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // ======================= Inner Class: Subscriber =======================

    /**
     * Inner class representing a single subscriber entity.
     * Used to populate rows in the {@link TableView}.
     */
    public static class Subscriber {
        private final String code;
        private final String name;
        private final String phone;
        private final String email;
        /**
         * Constructs a new Subscriber with the given data fields.
         *
         * @param code  the subscriber's code
         * @param name  the subscriber's name
         * @param phone the subscriber's phone number
         * @param email the subscriber's email address
         */
        public Subscriber(String code, String name, String phone, String email) {
            this.code = code;
            this.name = name;
            this.phone = phone;
            this.email = email;
        }
        /**
         * Gets the subscriber's code.
         * @return the subscriber code as a string
         */
        public String getCode() { return code; }
        
        /**
         * Gets the subscriber's name.
         * @return the subscriber's full name
         */
        public String getName() { return name; }
       
        /**
         * Gets the subscriber's phone number.
         * @return the subscriber's phone number
         */
        public String getPhone() { return phone; }
       
        /**
         * Gets the subscriber's email address.
         * @return the subscriber's email address
         */ 
        public String getEmail() { return email; }
    }

}
