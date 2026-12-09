package controllers;

import client.ChatClient;
import client.ClientUI;
import entities.ParkingSpace;
import javafx.application.Platform;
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
import java.util.List;

/**
 * Controller for the Guest View screen in the BPARK smart parking system.
 *
 * <p>This screen allows guests (non-subscribers) to view a live status report of all parking spots in the system.
 * Guests can view which spots are <b>Available</b> or <b>Occupied</b>, filter the data,
 * and return to the login screen.</p>
 *
 * <h2>Main Features:</h2>
 * <ul>
 *     <li>View full list of all parking spots and their statuses</li>
 *     <li>Filter by status (All / Available / Occupied)</li>
 *     <li>Color-coded table rows for quick visual reference</li>
 *     <li>Refresh the table manually</li>
 *     <li>Return to login screen (Back)</li>
 * </ul>
 *
 * <p>Communication with the server is handled via {@link client.ChatClient} and {@link client.ClientUI}.</p>
 */
public class GuestViewController {
	
    // ================== FXML UI Components ==================
    /** Table displaying parking spots */
	@FXML private TableView<ParkingSpace> spotsTable;
	
    /** Column showing parking spot ID */
    @FXML private TableColumn<ParkingSpace, Integer> spotIdCol;
    
    /** Column showing spot status (Available / Occupied) */
    @FXML private TableColumn<ParkingSpace, String> statusCol;
    
    /** ComboBox for filtering by status */
    @FXML private ComboBox<String> filterCombo;

    // ================== Data Collections ==================
    
    /** The currently visible and filtered data */
    private final ObservableList<ParkingSpace> spotData = FXCollections.observableArrayList(); // Filtered view
    
    /** The full unfiltered list received from the server */
    private final List<ParkingSpace> fullSpotList = new ArrayList<>();                         // All data

    
    private SubscriberHomeController subscriberController = null;

    /**
     * Sets the reference to the {@link SubscriberHomeController} when this screen is
     * opened from the subscriber's home view.
     *
     * @param controller the SubscriberHomeController instance to associate with this view
     */
    public void setSubscriberView(SubscriberHomeController controller) {
     this.subscriberController = controller;
 }

    
    
    /**
     * Initializes the controller after FXML is loaded.
     * Sets up the table, populates filter options, applies row styling,
     * and sends an initial fetch request to the server.
     */
    public void initialize() {
        ChatClient.guestViewController = this;

        // Setup ComboBox filter options
        filterCombo.getItems().addAll("All", "Available", "Occupied");
        filterCombo.setValue("All");

        // Setup TableView columns
        spotIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        spotsTable.setItems(spotData);

        // Highlight rows by status color
        spotsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ParkingSpace spot, boolean empty) {
                super.updateItem(spot, empty);
                if (spot == null || empty) {
                    setStyle("");
                } else if ("available".equalsIgnoreCase(spot.getStatus())) {
                    setStyle("-fx-background-color: #d4edda;");  // Green
                } else if ("occupied".equalsIgnoreCase(spot.getStatus())) {
                    setStyle("-fx-background-color: #f8d7da;");  // Red
                } else {
                    setStyle("");
                }
            }
        });
        // Initial fetch from server
        fetchAvailableSpots();
    }

    /**
     * Sends a request to the server to retrieve all parking spot statuses.
     */
    private void fetchAvailableSpots() {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_available_spots");
        ClientUI.chat.sendMessageToServer(msg);
    }

    /**
     * Updates the TableView with data received from the server.
     * Called by {@link client.ChatClient} after server response.
     *
     * @param data ArrayList of spot entries in format: "spotId,status"
     */
    public void updateSpotTable(ArrayList<String> data) {
        Platform.runLater(() -> {
            fullSpotList.clear();
            spotData.clear();

            for (String line : data) {
                String[] parts = line.split(",");
                int id = Integer.parseInt(parts[0]);
                String status = parts[1];
                fullSpotList.add(new ParkingSpace(id, status));
            }

            applyFilter(); // Display filtered data
        });
    }

    /**
     * Applies the selected filter from the ComboBox to the parking spot data.
     * Updates the displayed table rows accordingly.
     */
    private void applyFilter() {
        String selected = filterCombo.getValue();
        spotData.clear();

        for (ParkingSpace space : fullSpotList) {
            if ("All".equalsIgnoreCase(selected) ||
                space.getStatus().equalsIgnoreCase(selected)) {
                spotData.add(space);
            }
        }
    }
    /**
     * Triggered when the user changes the ComboBox selection.
     * Applies the selected filter.
     */
    @FXML
    private void handleFilter() {
        applyFilter();
    }
    /**
     * Triggered when the user clicks the "Refresh" button.
     * Re-sends the fetch request to the server to get updated spot data.
     */
    @FXML
    private void handleRefresh() {
        fetchAvailableSpots();
    }
    
    /**
     * Triggered when the user clicks the "Back" button.
     * Closes the current window, logs out from the server, and opens the login screen.
     */
    
    
    /**
     * Indicates where the user should be redirected when pressing "Back".
     * Acceptable values: "login" (default), "terminal"
     */
    private String returnTo = "login"; // default
    
    /**
     * Sets the return path for the "Back" button.
     *
     * @param returnTo A string indicating where to return: 
     *                 "login" for guest, "terminal" for terminal subscribers.
     */
    public void setReturnTo(String returnTo) {
        this.returnTo = returnTo;
    }
    
    /** Stores the subscriber code if the viewer is a logged-in subscriber. */
    private int subscriberCode;
    
    /** Stores the subscriber's username if available. */
    private String loggedInUsername;
    
    /**
     * Sets the subscriber code to be passed when returning to terminal home.
     *
     * @param code the subscriber's numeric code (ID)
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }

    /**
     * Sets the subscriber's username to be displayed on the return screen.
     *
     * @param username the subscriber's username (used in terminal screen)
     */
    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;
    }

    /**
     * Handles the behavior when the "Back" button is clicked.
     * <p>
     * Based on the user's entry type, this method determines which screen to return to:
     * <ul>
     *   <li>If {@code subscriberController} is set, the user is a subscriber from home — it simply closes the window.</li>
     *   <li>If {@code returnTo} is "terminal", it loads the terminal home screen and restores the subscriber's state.</li>
     *   <li>Otherwise, it assumes the user is a guest and redirects to the login screen.</li>
     * </ul>
     * </p>
     */
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader;

            if (subscriberController != null) {
                // Subscriber from home
                ((Stage) spotsTable.getScene().getWindow()).close();
                return;
            } else if ("terminal".equalsIgnoreCase(returnTo)) {
                // Subscriber from terminal 
                loader = new FXMLLoader(getClass().getResource("SubscriberTerminalHome.fxml"));
                Parent root = loader.load();

                SubscriberTerminalController controller = loader.getController();

                controller.setSubscriberCode(this.subscriberCode);
                controller.setLoggedInUsername(this.loggedInUsername);
                controller.updateWelcomeLabel();

                Stage stage = new Stage();
                stage.setTitle("BPARK Terminal");
                stage.setScene(new Scene(root));
                stage.show();

                ((Stage) spotsTable.getScene().getWindow()).close();
                return;
            } else {
                //  (guest)
                loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            }

            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("BPARK");
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) spotsTable.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}