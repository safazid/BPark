package controllers;

import client.ClientUI;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.ArrayList;

/**
 * Controller class for the "Extend Parking" screen in the BPARK terminal system.
 *
 * <p>Allows a subscriber to extend an existing parking session by submitting their parking code
 * and selecting an additional duration (in hours and minutes). Validates input and communicates
 * with the server to apply the extension.</p>
 *
 * <h2>Core Functionalities:</h2>
 * <ul>
 *     <li>Input validation for duration and parking code</li>
 *     <li>Enforces total extension limit of 240 minutes (4 hours)</li>
 *     <li>Sends request to the server with subscriber verification</li>
 *     <li>Displays success/failure messages based on server response</li>
 * </ul>
 *
 * <p>This controller is used by subscribers through the terminal interface only.</p>
 */
public class ExtendParkingController {

    /** Text field where the subscriber enters their parking code */
    @FXML private TextField parkingCodeField;       
    
    /** ComboBox for selecting the number of hours to extend (0–4) */
    @FXML private ComboBox<Integer> hoursComboBox;  
    
    /** ComboBox for selecting the number of minutes to extend (0, 15, 30, 45) */
    @FXML private ComboBox<Integer> minutesComboBox;
    
    /** Label used to display result messages (success or error) */
    @FXML private Label resultLabel;                

 
    /**
     * Initializes the controller by populating the hour and minute selection boxes.
     * Runs automatically when the FXML is loaded.
     */
    @FXML
    private void initialize() {
        for (int i = 0; i <= 4; i++) {
            hoursComboBox.getItems().add(i);        // 0 to 4 hours
        }
        for (int i = 0; i <= 45; i += 15) {
            minutesComboBox.getItems().add(i);      // 0, 15, 30, 45 minutes
        }
    }

    /**
     * Displays a result message (from the server) indicating whether the extension succeeded or failed.
     *
     * @param result the result string returned by the server
     */
    public void handleExtensionResult(String result) {
        switch (result) {
            case "success" -> {
                resultLabel.setText("✅ Extension successful!");
                resultLabel.setStyle("-fx-text-fill: #00cc00;");
            }
            case "fail:not_approved" -> {
                resultLabel.setText("⛔ Only approved reservations can be extended.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            case "fail:too_long" -> {
                resultLabel.setText("⛔ Total extension time cannot exceed 4 hours.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            case "fail:not_found" -> {
                resultLabel.setText("⛔ Reservation not found.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            case "fail:not_in_parking" -> {
                resultLabel.setText("⛔ Vehicle is not currently in parking.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            default -> {
                resultLabel.setText("❌ Extension failed. Try again.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
        }
    }

    /**
     * Triggered when the user clicks the "Extend" button.
     * Validates input values, constructs the server message, and sends the request.
     */
    @FXML
    private void handleExtend() {
        String code = parkingCodeField.getText();
        Integer hours = hoursComboBox.getValue();
        Integer minutes = minutesComboBox.getValue();

        // Validate input
        if (code.isEmpty() || hours == null || minutes == null) {
            showError("Please fill in the code and select duration.");
            return;
        }

        int totalMinutes = hours * 60 + minutes;
        if (totalMinutes <= 0) {
            showError("Extension must be at least 15 minutes.");
            return;
        }

        if (totalMinutes > 240) {
            showError("Extension cannot exceed 4 hours.");
            return;
        }

        // Build message and send to server
        ArrayList<String> msg = new ArrayList<>();
        msg.add("extend_parking");
        msg.add(code);
        msg.add(String.valueOf(totalMinutes));
        msg.add(ClientUI.loginPassword);  // used to verify ownership (server side)

        ClientUI.chat.sendMessageToServer(msg);
        resultLabel.setText("⏳ Extension request sent...");
        resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
       
    }

    /**
     * Displays an alert pop-up with an error message.
     *
     * @param msg the message to show in the alert dialog
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    /**
     * Handles the "Back" button action. Closes the current window.
     */
    @FXML
    private void handleBack() {
        Stage stage = (Stage) parkingCodeField.getScene().getWindow();
        stage.close();
    }
}