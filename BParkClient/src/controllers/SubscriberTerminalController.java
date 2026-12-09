package controllers;

import client.ChatClient;
import client.ClientUI;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import server.DBHandler;

import java.io.IOException;
import java.util.ArrayList;
/**
 * Controller class for the Subscriber Terminal Home screen in the BPARK system.
 *
 * <p>This screen is presented to subscribers who log in from a physical terminal
 * (e.g., in a parking garage kiosk). It provides quick access to terminal-only actions:</p>
 *
 * <ul>
 *     <li>Deliver vehicle using subscription code</li>
 *     <li>Deliver vehicle using reservation confirmation code</li>
 *     <li>Retrieve a parked vehicle</li>
 *     <li>Log out and return to the login screen</li>
 * </ul>
 *
 * <p>The welcome message is dynamically updated based on the known subscriber data
 * (either via subscriber code or a known username).</p>
 *
 * <p>This controller uses {@link javafx.fxml.FXMLLoader} to navigate between views,
 * communicates with the server via {@link client.ClientUI}, and uses {@link server.DBHandler}
 * to retrieve user data from the database.</p>
 */
public class SubscriberTerminalController {

    // ====== UI Components ======
	
    /** Label to display a welcome message to the subscriber */
    @FXML private Label welcomeLabel;    
    
    /** Button to deliver vehicle using a subscription code */
    @FXML private Button deliverBtn; 
    
    /** Button to deliver vehicle using a reservation confirmation code */
    @FXML private Button deliverReservationBtn; 
    
    /** Button to retrieve a parked vehicle */
    @FXML private Button retrieveBtn;  
    
    /** Button to log out of the terminal */
    @FXML private Button logoutBtn;                      

    // ====== Internal Fields ======
    /** The subscriber's username, used for display purposes */
    private String loggedInUsername;  
    
    /** Unique code identifying the logged-in subscriber */
    private int subscriberCode;                          

    // ====== Setters ======

    /**
     * Sets the subscriber code (used to identify the user session).
     * This method also queries the database for the subscriber's name and
     * updates the welcome label accordingly.
     *
     * @param code the unique subscriber code
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;

        // Fetch username from DB to show a friendly welcome
        String username = DBHandler.getSubscriberUsernameByCode(code);

        if (username != null) {
            welcomeLabel.setText("Welcome, " + username + "!");
        } else {
            welcomeLabel.setText("Welcome Subscriber #" + code);
        }
    }

    /**
     * Sets the subscriber username explicitly (if known).
     * This is useful when returning to this screen from a child screen.
     *
     * @param username the subscriber's username
     */
    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;
    }

    /**
     * Updates the welcome label dynamically based on available subscriber data.
     * Can be called after navigation to refresh the label state.
     */
    public void updateWelcomeLabel() {
        if (loggedInUsername != null && !loggedInUsername.isEmpty()) {
            welcomeLabel.setText("Welcome, " + loggedInUsername + "!");
        } else if (subscriberCode > 0) {
            welcomeLabel.setText("Welcome Subscriber #" + subscriberCode);
        } else {
            welcomeLabel.setText("Welcome!");
        }
    }

    // ====== Button Handlers ======

    /**
     * Handles click on the "Deliver by Subscription Code" button.
     * Loads the {@code DeliverBySubscription.fxml} screen and passes the subscriber code.
     */
    @FXML
    private void handleDeliverByCode() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DeliverBySubscription.fxml"));
            Parent root = loader.load();

            // Pass subscriber code to the next controller
            DeliverBySubscriptionController controller = loader.getController();
            controller.setSubscriberCode(subscriberCode);

            Stage stage = new Stage();
            stage.setTitle("Deliver Vehicle - Subscription Code");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles click on the "Deliver by Reservation" button.
     * Loads the {@code DeliverByReservation.fxml} screen, passes the subscriber data,
     * and closes the terminal window.
     */
    @FXML
    private void handleDeliverByReservation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DeliverByReservation.fxml"));
            Parent root = loader.load();

            // Pass subscriber code and name to the controller
            DeliverByReservationController controller = loader.getController();
            controller.setSubscriberCode(subscriberCode);
            controller.setSubscriberName(loggedInUsername);

            Stage stage = new Stage();
            stage.setTitle("Deliver by Reservation");
            stage.setScene(new Scene(root));
            stage.show();

            // Close current screen
            ((Stage) deliverReservationBtn.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles click on the "Retrieve Vehicle" button.
     * Loads the {@code RetrieveVehicle.fxml} screen and passes the subscriber code.
     */
    @FXML
    private void handleRetrieve() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/RetrieveVehicle.fxml"));
            Parent root = loader.load();

            // Pass subscriber code to RetrieveVehicleController
            RetrieveVehicleController controller = loader.getController();
            controller.setSubscriberCode(subscriberCode);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Retrieve Vehicle");
            stage.show();

            ((Stage) retrieveBtn.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles logout from the terminal session.
     * <ul>
     *     <li>Sends logout message to server</li>
     *     <li>Closes server connection</li>
     *     <li>Loads the login screen (Login.fxml)</li>
     * </ul>
     */
    @FXML
    private void handleLogout() {
        try {
            // Notify server about logout
            ArrayList<String> logoutMsg = new ArrayList<>();
            logoutMsg.add("logout");
            ClientUI.chat.sendMessageToServer(logoutMsg);

            // Wait to ensure message is sent
            Thread.sleep(300);

            // Close the connection
            ChatClient.getClient().closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            // Load and show login screen again
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("BPARK Login");
            stage.show();

            ((Stage) logoutBtn.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /** 
     * Button that opens the screen to view parking spot availability.
     * This is shown in the terminal interface for subscribers.
     */
    @FXML private Button viewSpotsBtn;
    
    
    /**
     * Opens the parking spot availability screen from the terminal.
     * <p>
     * This method loads the {@code GuestView.fxml} view, but configures it
     * so that the "Back" button returns the user to the terminal home screen
     * instead of the default login screen.
     * </p>
     * <p>
     * It passes along the current subscriber's code and username to ensure
     * proper welcome display when returning back.
     * </p>
     */
    @FXML
    private void handleViewSpotAvailability() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GuestView.fxml")); 
            Parent root = loader.load();

            GuestViewController controller = loader.getController();
            controller.setReturnTo("terminal"); 
            controller.setSubscriberCode(subscriberCode);
            controller.setLoggedInUsername(loggedInUsername); 
            
            Stage stage = new Stage();
            stage.setTitle("📍 Spot Availability");
            stage.setScene(new Scene(root));
            stage.show();

            // Close current terminal home screen
            ((Stage) viewSpotsBtn.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
