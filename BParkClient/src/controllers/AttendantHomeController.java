package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import java.io.IOException;
import java.util.ArrayList;
import client.ChatClient;
import client.ClientUI;

/**
 * Controller class for the Attendant Home screen in the BPARK system.
 * <p>
 * This screen is used by the parking attendant to:
 * <ul>
 *     <li>Register new subscribers</li>
 *     <li>View all existing subscribers</li>
 *     <li>View active reservations</li>
 *     <li>Log out and return to the login screen</li>
 * </ul> 
 * 
 *
 * <p>
 * All navigation and server communication logic is handled here, while UI is defined in AttendantHome.fxml.
 * </p>
 */
public class AttendantHomeController {
	
    /** Button reference from FXML for future use. */
    @FXML private Button goToRegisterButton;

    /**
     * Navigates to the "Register New Subscriber" page.
     * Triggered when the attendant clicks on the "Register" button.
     *
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    private void goToRegister(javafx.event.ActionEvent event) {
        loadPage("/controllers/RegisterSubscriber.fxml", "Register New Subscriber", event);
    }

    /**
     * Sends a request to the server to fetch the list of all subscribers.
     * <p>
     * The result will be displayed in the ViewSubscribers.fxml screen,
     * which is opened by the client after receiving the response.
     * </p>
     *
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    private void goToViewSubscribers(javafx.event.ActionEvent event) {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_all_subscribers");

        // Indicates that the caller is NOT the manager
        ChatClient.isCallerManagerForSubscribers = false;

        // Save the current stage so it can be closed later after response
        ChatClient.getClient().setCallerStage((Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow());

        // Send message to server
        ChatClient.getClient().sendMessageToServer(msg);
    }

    /**
     * Logs the attendant out of the system.
     * <ul>
     *     <li>Sends a logout command to the server</li>
     *     <li>Closes the connection</li>
     *     <li>Returns to the login screen</li>
     * </ul>
     *
     * @param event the ActionEvent triggered by the "Logout" button
     */
    @FXML
    private void handleLogout(javafx.event.ActionEvent event) {
        try {
            // Notify server of logout
            ArrayList<String> logoutMsg = new ArrayList<>();
            logoutMsg.add("logout");
            ClientUI.chat.sendMessageToServer(logoutMsg);

            // Small delay to ensure message is sent before closing
            Thread.sleep(300);

            // Close client connection
            ChatClient.getClient().closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            // Return to login screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/Login.fxml"));
            Parent root = loader.load();
            Stage loginStage = new Stage();
            loginStage.setTitle("BPARK Login");
            loginStage.setScene(new Scene(root));
            loginStage.show();

            // Close current Attendant Home screen
            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            currentStage.close();

            // Clear global reference
            ChatClient.attendantHomeStage = null;

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Requests the list of active reservations from the server.
     * <p>
     * The response is handled in {@code ChatClient}, and shown using ActiveReservationsController.
     * </p>
     *
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    private void goToActiveReservations(javafx.event.ActionEvent event) {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_active_reservations");

        // Set source of request to "attendant" (not manager)
        ChatClient.setCalledFromManager(false);

        // Save the current stage (for later reopening if needed)
        ChatClient.attendantHomeStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        ChatClient.getClient().setCallerStage(ChatClient.attendantHomeStage);

        // Allow ActiveReservations window to open (fresh request)
        ChatClient.setActiveReservationsOpen(false);

        // Send request
        ChatClient.getClient().sendMessageToServer(msg);
    }

    /**
     * Generic utility method to open a new screen and close the current one.
     *
     * @param fxmlPath path to the target FXML file
     * @param title    title of the new window
     * @param event    the action event that triggered this navigation
     */
    private void loadPage(String fxmlPath, String title, javafx.event.ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage newStage = new Stage();
            newStage.setTitle(title);
            newStage.setScene(new Scene(root));
            newStage.show();

            // Close the previous screen after the new one is shown
            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            newStage.setOnShown(e -> currentStage.close());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Handles the action of navigating to the Parking Events screen.
     *
     * <p>This method is triggered when the user clicks the "📋 Parking Events Log" button
     * in the Attendant interface. It sends a request to the server to retrieve all parking-related
     * events (e.g., delivery, retrieval, extension, late exits), and opens a new window to display
     * the data in a table.</p>
     *
     * <p>The method also stores the current window's stage so it can be closed once the
     * parking events screen is opened.</p>
     *
     * @param event the {@link javafx.event.ActionEvent} triggered by the button click
     */
    @FXML
    private void goToParkingEvents(javafx.event.ActionEvent event) {
        ArrayList<String> msg = new ArrayList<>();
        msg.add("get_all_parking_events");
        ChatClient.getClient().setCallerStage((Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow());
        ChatClient.getClient().sendMessageToServer(msg);
    }

}
