package controllers;

import client.ClientUI;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controller for handling parking reservation requests by subscribers in the BPARK smart parking system.
 *
 * <p>This controller provides the graphical interface and business logic for:</p>
 * <ul>
 *     <li>Selecting a reservation date, time, and duration</li>
 *     <li>Validating user input (date/time/duration constraints)</li>
 *     <li>Sending a reservation request to the server using {@link client.ClientUI}</li>
 *     <li>Receiving and displaying success/failure responses</li>
 * </ul>
 *
 * <p>Duration must be between 15 and 240 minutes (4 hours max). Time selection is restricted to
 * 15-minute intervals to match system rules.</p>
 *
 * <p>This controller is accessible via static reference {@code ReservationController.instance} for use
 * in the {@link client.ChatClient} response handler.</p>
 */
public class ReservationController {

    // === UI components ===
	
    /** Date picker to choose reservation day */
    @FXML private DatePicker reservationDate;
    
    /** Label for showing reservation results (success or error) */
    @FXML private Label resultLabel;
    
    /** ComboBox for selecting hour (00–23) */
    @FXML private ComboBox<String> hourComboBox;
    
    /** ComboBox for selecting minute (00, 15, 30, 45) */
    @FXML private ComboBox<String> minuteComboBox;
    
    /** ComboBox for selecting reservation duration (hours) */
    @FXML private ComboBox<Integer> durationHoursComboBox;
    
    /** ComboBox for selecting reservation duration (minutes) */
    @FXML private ComboBox<Integer> durationMinutesComboBox;
    
    /** The unique code of the logged-in subscriber */
    private int subscriberCode;

    /** Static reference for global access (used in ChatClient) */
    public static ReservationController instance;

    /**
     * Sets the subscriber code for the current reservation session.
     *
     * @param code the subscriber's unique ID
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }

    /**
     * Initializes the reservation screen components.
     * Populates all combo boxes with allowed values and disables manual typing in date picker.
     * Sets static {@code instance} reference for external access.
     */
    @FXML
    public void initialize() {
        instance = this;
        subscriberCode = LoginController.lastSubscriberCode;

        // Disable typing inside date picker
        reservationDate.setEditable(false); 

        // Fill hour combo box (00 to 23)
        for (int i = 0; i < 24; i++) {
            hourComboBox.getItems().add(String.format("%02d", i)); 
        }

        // Fill minute combo box (in 15-minute intervals)
        for (int i = 0; i < 60; i += 15) {
            minuteComboBox.getItems().add(String.format("%02d", i));
        }

        // Duration hours: from 0 to 4
        for (int i = 0; i <= 4; i++) {
            durationHoursComboBox.getItems().add(i);
        }

        // Duration minutes: 0 to 45 by 15
        for (int i = 0; i <= 45; i += 15) {
            durationMinutesComboBox.getItems().add(i);
        }
    }
    /**
     * Handles the reservation request triggered by the user.
     * Validates inputs and sends a reservation message to the server using {@link client.ClientUI}.
     * Shows immediate UI feedback while waiting for server response.
     */
    @FXML
    private void handleReservation() {
        LocalDate date = reservationDate.getValue();
        String hour = hourComboBox.getValue();
        String minute = minuteComboBox.getValue();
        Integer hours = durationHoursComboBox.getValue();
        Integer minutes = durationMinutesComboBox.getValue();

        // Check required date and time
        if (date == null || hour == null || minute == null) {
            showError("Please select both date and hour.");
            return;
        }

        // Check duration is selected
        if (hours == null || minutes == null) {
            resultLabel.setText("⛔ Please select a valid duration (hours and minutes).");
            resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            return;
        }

        // Convert total time to minutes and validate
        int totalMinutes = hours * 60 + minutes;
        if (totalMinutes < 15 || totalMinutes > 240) {
            resultLabel.setText("⛔ Duration must be between 15 minutes and 4 hours.");
            resultLabel.setStyle("-fx-text-fill: #FF3B3B;"); 
            return;
        }

        // Format date and time as a string for the server
        String dateTime = date.toString() + " " + hour + ":" + minute + ":00";

        // Build the message to send
        ArrayList<String> msg = new ArrayList<>();
        msg.add("make_reservation");
        msg.add(String.valueOf(subscriberCode));
        msg.add(dateTime);
        msg.add(String.valueOf(totalMinutes));

        // Send to server
        ClientUI.chat.sendMessageToServer(msg);

        // Show temporary message while waiting
        resultLabel.setText("⏳ Sending reservation...");
        resultLabel.setStyle("-fx-text-fill: orange;");

    }


    /**
     * Displays the result of a reservation request after receiving the server's response.
     *
     * <p>This method updates the UI based on the result of the reservation attempt.</p>
     *
     * <p>It handles the following server response scenarios:</p>
     * <ul>
     *     <li><b>Success:</b> Displays the reservation code in green.</li>
     *     <li><b>Logical failure:</b> If the server returns a failure reason (e.g., already reserved today,
     *         invalid duration), it is shown as an error in red.</li>
     *     <li><b>Failure:</b> Any other server error is displayed in red with a failure message.</li>
     * </ul>
     *
     * @param status         "success" or "fail"
     * @param codeOrMessage  Reservation code if successful, or an error message otherwise
     */
    public void showReservationResult(String status, String codeOrMessage) {
    	    if ("success".equals(status)) {
    	        if (codeOrMessage.toLowerCase().contains("not enough") ||
    	            codeOrMessage.toLowerCase().contains("already_reserved") ||
    	            codeOrMessage.toLowerCase().contains("must be between")) {

    	            resultLabel.setText("⛔ " + codeOrMessage);
    	            resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
    	        } else {
    	            resultLabel.setText("✅ Reservation approved!\n    Code: " + codeOrMessage);
    	            resultLabel.setStyle("-fx-text-fill: #28A745;");
    	        }

    	    } else {
    	        resultLabel.setText("⛔ Reservation failed: " + codeOrMessage);
    	        resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
    	    }
    	}
    /**
     * Shows a blocking error popup with the given message.
     * Used for critical input validation failures.
     *
     * @param msg the error message to show
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    /**
     * Closes the reservation window when the user clicks the back button.
     */
    @FXML
    private void handleBack() {
        Stage stage = (Stage) reservationDate.getScene().getWindow();
        stage.close();
    }
}