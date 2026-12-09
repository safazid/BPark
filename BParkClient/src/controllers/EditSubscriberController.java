package controllers;

import client.ClientUI;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;

/**
 * Controller class for the "Edit Subscriber Details" screen in the BPARK system.
 *
 * <p>This screen allows a logged-in subscriber to update their personal details,
 * specifically their phone number and/or email address.</p>
 *
 * <h2>Features:</h2>
 * <ul>
 *     <li>Validates phone format (must start with 05 and contain exactly 10 digits)</li>
 *     <li>Validates email format using a regex pattern</li>
 *     <li>Allows partial updates (phone or email independently)</li>
 *     <li>Displays success/failure result based on server response</li>
 * </ul>
 *
 * <p>This controller is used only in the subscriber interface.</p>
 */
public class EditSubscriberController {
   
	/**  Displays the username (login name) of the subscriber.*/
	@FXML private TextField usernameField;
	
	/** Displays the unique subscriber code (ID) assigned to the user.*/
	@FXML private TextField codeField;
	
	/** Displays the subscriber's current phone number as stored in the database.*/
	@FXML private TextField currentPhoneField;
	
	/** Displays the subscriber's current email address as stored in the database.*/
	@FXML private TextField currentEmailField;

	
    /** Input field for the new phone number */
    @FXML private TextField phoneField;
    
    /** Input field for the new email address */
    @FXML private TextField emailField;
    
    /** Label to display update status or validation errors */
    @FXML private Label resultLabel;

    /** Unique code of the currently logged-in subscriber */
    private int subscriberCode;
    
    /** Static reference to this controller, used by ChatClient */
    public static EditSubscriberController instance;

    /**
     * JavaFX initialization method.
     * <p>
     * This method is automatically invoked by the JavaFX framework after the FXML elements
     * are loaded and injected. It performs the following actions:
     * </p>
     * <ul>
     *   <li>Sets this controller instance to a static reference {@code instance} for external access.</li>
     *   <li>Marks specific TextFields (username, subscriber code, current phone, current email)
     *       as non-editable to prevent modification.</li>
     *   <li>Applies a reduced opacity style to readonly fields to visually indicate they cannot be edited.</li>
     * </ul>
     *
     * <p>This ensures the UI clearly separates between reference-only fields and editable ones.</p>
     */
    @FXML
    public void initialize() {
        instance = this;
        
        // Make fixed fields uneditable
        usernameField.setEditable(false);
        codeField.setEditable(false);
        currentPhoneField.setEditable(false);
        currentEmailField.setEditable(false);
        
        // Reduce opacity to visually indicate they are readonly
        usernameField.setStyle("-fx-opacity: 0.7;");
        codeField.setStyle("-fx-opacity: 0.7;");
        currentPhoneField.setStyle("-fx-opacity: 0.7;");
        currentEmailField.setStyle("-fx-opacity: 0.7;");
    }

    /**
     * Initializes the fields in the Edit Subscriber Details screen with the current subscriber's information.
     *
     * <p>This method is called after login to pre-fill the non-editable fields with the subscriber's
     * current username, code, phone number, and email address.</p>
     *
     * <p>These values are displayed in gray fields for reference, while editable fields are left empty
     * to allow the subscriber to enter new values if needed.</p>
     *
     * @param username the subscriber's username (e.g., "safazid")
     * @param code     the unique subscriber code (e.g., 1009)
     * @param phone    the current phone number to show in the read-only field (e.g., "0523214569")
     * @param email    the current email address to show in the read-only field (e.g., "safa.zedan.2003@gmail.com")
     */
    public void initializeFields(String username, int code, String phone, String email) {
        usernameField.setText(username);
        codeField.setText(String.valueOf(code));
        currentPhoneField.setText(phone);
        currentEmailField.setText(email);
        subscriberCode = code;
    }


    /**
     * Sets the subscriber code for the current session.
     *
     * @param code the subscriber’s unique ID
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }

    /**
     * Triggered when the user clicks the "Update" button.
     * Validates input fields and sends a request to update subscriber details to the server.
     */
    @FXML
    private void handleUpdate() {
        String newPhone = phoneField.getText().trim();
        String newEmail = emailField.getText().trim();

        // Ensure at least one field is filled
        if (newPhone.isEmpty() && newEmail.isEmpty()) {
            showAlert("Please fill in at least one field to update.");
            return;
        }

        // Validate phone number format: starts with 05 and exactly 10 digits
        if (!newPhone.isEmpty() && !newPhone.matches("^05\\d{8}$")) {
            showAlert("Phone number must start with 05 and contain exactly 10 digits.");
            return;
        }

        // Validate email format
        if (!newEmail.isEmpty() && !newEmail.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showAlert("Invalid email address format.");
            return;
        }

        // Build and send message to server
        ArrayList<String> msg = new ArrayList<>();
        msg.add("update_subscriber_details");
        msg.add(String.valueOf(subscriberCode));
        msg.add(newPhone.isEmpty() ? "null" : newPhone);
        msg.add(newEmail.isEmpty() ? "null" : newEmail);

        ClientUI.chat.sendMessageToServer(msg);

        // Show success message (temporary until server confirms)
        resultLabel.setText("✅ Update request sent.");
        resultLabel.setStyle("-fx-text-fill: #00cc00;");
    }

    /**
     * Displays the result of a subscriber update request based on the server's response.
     * <p>
     * The message shown and the text color vary depending on the result:
     * </p>
     * <ul>
     *   <li><code>"success"</code> – displays a green success message</li>
     *   <li><code>"same_phone"</code> – shows an orange warning that the phone is unchanged</li>
     *   <li><code>"same_email"</code> – shows an orange warning that the email is unchanged</li>
     *   <li><code>any other value</code> – displays a red error message indicating failure</li>
     * </ul>
     * <p>
     * After 3 seconds, the result label and the input fields are cleared automatically.
     * </p>
     *
     * @param result a string result code returned from the server
     *               (expected values: "success", "same_phone", "same_email", or other error codes)
     */
    public void showUpdateResult(String result) {
        switch (result) {
            case "success" -> {
                resultLabel.setText("Details updated successfully.");
                resultLabel.setStyle("-fx-text-fill: #00cc00;");
            }
            case "same_phone" -> {
                resultLabel.setText("This is already your current phone number.");
                resultLabel.setStyle("-fx-text-fill: orange;");
            }
            case "same_email" -> {
                resultLabel.setText("This is already your current email address.");
                resultLabel.setStyle("-fx-text-fill: orange;");
            }
            default -> {
                resultLabel.setText("Update failed. Please try again.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
        }
     // ⏳ Pause for 3 seconds, then clear label and fields
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> {
            resultLabel.setText("");
            phoneField.clear();
            emailField.clear();
        });
        pause.play();
    }

    /**
     * Closes the Edit Subscriber Details window.
     */
    @FXML
    private void handleBack() {
        Stage stage = (Stage) phoneField.getScene().getWindow();
        stage.close();
    }

    /**
     * Utility method to display an error alert dialog.
     *
     * @param msg the message to display in the alert
     */
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}