package controllers;

import client.ChatClient;
import client.ClientUI;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;
/**
 * Controller class for the Subscriber Home screen in the BPARK system.
 *
 * <p>This screen serves as the central dashboard for logged-in subscribers.
 * It provides personalized navigation options depending on the subscriber's entry mode:</p>
 *
 * <ul>
 *     <li><b>From Home:</b> Full access to reservation, history, extension, and profile editing</li>
 *     <li><b>From Terminal:</b> Limited access (only retrieval and logout options)</li>
 * </ul>
 *
 * <p>The controller communicates with the server via {@link client.ClientUI},
 * and uses {@link javafx.fxml.FXMLLoader} to navigate between different FXML-based scenes.</p>
 *
 * <p>Features available include:</p>
 * <ul>
 *     <li>Make new reservation</li>
 *     <li>Extend active parking</li>
 *     <li>View parking history</li>
 *     <li>Edit phone and email</li>
 *     <li>Cancel existing reservation</li>
 *     <li>Logout</li>
 * </ul>
 */
public class SubscriberHomeController {

    // ====== UI Controls defined in SubscriberHome.fxml ======
    /** Label showing a welcome message to the subscriber */
	@FXML private Label welcomeLabel;
	
    /** Button to open the reservation screen */
    @FXML private Button reserveButton;
    
    /** Button to open the parking extension screen */
    @FXML private Button extendButton;
    
    /** Button to open the subscriber's parking history */
    @FXML private Button historyButton;
    
    /** Button to log out of the system */
    @FXML private Button logoutButton;
    
    /** Button to open screen for editing subscriber details */
    @FXML private Button editDetailsButton;

    // ====== Fields to store subscriber session info ======
    /** Entry type: either "home" or "terminal" */
    private String entryType;  
    
    /** Unique subscriber ID */
    private int subscriberCode;  
    
    /** Username of the subscriber */
    private String subscriberName;  

    /**
     * Sets subscriber session state (called after login).
     *
     * @param code the subscriber's ID
     * @param type the entry type ("home" or "terminal")
     * @param name the username to display
     */
    public void setSubscriberInfo(int code, String type, String name) {
        this.subscriberCode = code;
        this.entryType = type;
        this.subscriberName = name;
        updateView();  // adjust visible buttons based on entry type
    }

    /**
     * Updates visibility of buttons depending on login mode.
     * Home users see all options; terminal users see only logout.
     */
    private void updateView() {
        welcomeLabel.setText("Welcome " + subscriberName);

        boolean isHome = "home".equalsIgnoreCase(entryType);

        reserveButton.setVisible(isHome);
        extendButton.setVisible(isHome);
        historyButton.setVisible(isHome);
        editDetailsButton.setVisible(isHome);

        logoutButton.setVisible(true);  // always visible
    }

    /**
     * Navigates to the reservation creation screen.
     */
    @FXML
    private void handleReserve() {
        loadFXML("Reservation.fxml");
    }

    /**
     * Navigates to the parking time extension screen.
     */
    @FXML
    private void handleExtend() {
        loadFXML("ExtendParking.fxml");
    }

    /**
     * Opens the subscriber's parking history window and sends request to server.
     */
    @FXML
    private void handleHistory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("SubscriberHistory.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("📖 Parking History");
            stage.show();
            // Send request to server to get parking history
            ArrayList<String> msg = new ArrayList<>();
            msg.add("get_parking_history");
            msg.add(String.valueOf(subscriberCode));
            ClientUI.chat.sendMessageToServer(msg);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Logs out the subscriber and returns to the login screen.
     * Notifies the server and closes the current window.
     */
    @FXML
    private void handleLogout() {
        try {
            // Notify server about logout
            ArrayList<String> logoutMsg = new ArrayList<>();
            logoutMsg.add("logout");
            ClientUI.chat.sendMessageToServer(logoutMsg);
            Thread.sleep(300);  // short wait before closing connection
            ChatClient.getClient().closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Open login screen
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("BPARK Login");
            stage.show();

            // Close current screen
            ((Stage) logoutButton.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private String subscriberPhone;
    private String subscriberEmail;
    /**
     * Sets the current subscriber's session information after a successful login.
     *
     * <p>This method is called after the user logs in successfully as a subscriber,
     * and it stores the subscriber’s code, entry type, username, phone number, and email.
     * These values are later used to populate other screens such as the Edit Details form.</p>
     *
     * <p>After storing the values, it triggers {@link #updateView()} to adjust the UI
     * based on the subscriber’s entry type (home or terminal).</p>
     *
     * @param code   the unique subscriber code (e.g., 1009)
     * @param type   the login entry type; expected values: {@code "home"} or {@code "terminal"}
     * @param name   the username of the subscriber (e.g., "safazid")
     * @param phone  the current phone number of the subscriber (used to display/edit later)
     * @param email  the current email address of the subscriber (used to display/edit later)
     *
     * @see #updateView()
     * @see controllers.EditSubscriberController#initializeFields(String, int, String, String)
     */
    public void setSubscriberInfo(int code, String type, String name, String phone, String email) {
        this.subscriberCode = code;
        this.entryType = type;
        this.subscriberName = name;
        this.subscriberPhone = phone;
        this.subscriberEmail = email;
        updateView();
    }

    /**
     * Opens the screen to allow the subscriber to edit their phone/email.
     */
    @FXML
    private void handleEditDetails() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("EditSubscriber.fxml"));
            Parent root = loader.load();

            // Set subscriber code in the edit controller
            EditSubscriberController controller = loader.getController();
            controller.setSubscriberCode(subscriberCode);
            controller.initializeFields(subscriberName, subscriberCode, subscriberPhone, subscriberEmail);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("✏ Edit Subscriber Details");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the cancel reservation screen.
     */
    @FXML
    private void handleCancelReservation() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("CancelReservation.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("❌ Cancel Reservation");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Utility method for opening a new screen based on the provided FXML path.
     *
     * @param path the relative path of the FXML file
     */
    private void loadFXML(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("BPARK | Subscriber");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Opens the spot availability screen from the subscriber home interface.
     * <p>
     * This method loads the {@code GuestView.fxml} file and configures the
     * controller by passing a reference to this subscriber home controller.
     * This allows the "Back" button in the GuestView to return the user
     * to the Subscriber Home screen instead of the login screen.
     * </p>
     * <p>
     * The method creates a new window titled "Available Parking Spots"
     * and shows the live status of all parking spaces.
     * </p>
     */
    @FXML
    private void handleViewSpotAvailability() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GuestView.fxml"));
            Parent root = loader.load();

            GuestViewController controller = loader.getController();
            controller.setSubscriberView(this);

            Stage stage = new Stage();
            stage.setTitle("Available Parking Spots");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
  
}
