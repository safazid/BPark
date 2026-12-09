package controllers;

import client.ClientUI;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
/**
 * Controller class for the "Cancel Reservation" screen in the BPARK system.
 * <p>
 * Allows subscribers to cancel a reservation using its confirmation code.
 * </p>
 *
 * <p>Responsibilities include:</p>
 * <ul>
 *     <li>Validating user input (reservation code)</li>
 *     <li>Sending a cancellation request to the server</li>
 *     <li>Displaying a confirmation or error message based on server response</li>
 *     <li>Allowing the user to close the window and return</li>
 * </ul>
 *
 * <p>
 * This controller is linked to CancelReservation.fxml and is invoked from within the subscriber or terminal flow.
 * </p>
 */
public class CancelReservationController {
	
    /** TextField for entering the reservation code. */
    @FXML private TextField codeField;
    
    /** Label used to display success or error messages to the user. */
    @FXML private Label messageLabel;

    /**
     * Static reference to this controller instance.
     * Used by {@link client.ChatClient} to update the UI after receiving a cancellation response.
     */
    public static CancelReservationController instance;

    /**
     * Initializes the controller and sets the static instance.
     * Called automatically by JavaFX after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        instance = this;
    }

    /**
     * Triggered when the user clicks the "Cancel Reservation" button.
     * <p>
     * Validates the reservation code input, builds a cancellation request,
     * and sends it to the server via {@link client.ClientUI#chat}.
     * </p>
     */
    @FXML
    private void handleCancelReservation() {
        String code = codeField.getText().trim();

        // Validate: code must not be empty
        if (code.isEmpty()) {
            messageLabel.setText("⛔ Please enter a reservation code.");
            return;
        }

        // Prepare message and send to server
        ArrayList<String> msg = new ArrayList<>();
        msg.add("cancel_reservation");
        msg.add(code);
        ClientUI.chat.sendMessageToServer(msg);
    }

    /**
     * Called by the client upon receiving a cancellation response from the server.
     * Updates the UI with a success or error message.
     *
     * @param status the response status from the server ("success" or any other string indicating failure)
     */
    public void showCancelResult(String status) {
        if ("success".equals(status)) {
            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("✅ Reservation cancelled.");
        } else {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("❌ Failed to cancel reservation, incorrect code.");
        }
    }
    
    /**
     * Closes the current Cancel Reservation window.
     * Triggered when the user clicks the "Back" or "Close" button.
     */
    @FXML
    private void handleBack() {
        Stage stage = (Stage) codeField.getScene().getWindow();
        stage.close();
    }
}