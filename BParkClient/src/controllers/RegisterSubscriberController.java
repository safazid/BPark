package controllers;

import client.ChatClient;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
/**
 * Controller for registering new subscribers in the BPARK smart parking system.
 *
 * <p>This controller provides the functionality for attendants or managers to register new subscribers
 * into the system. It includes:</p>
 * <ul>
 *     <li>Form field validation for username, phone number, email, and password</li>
 *     <li>Sending registration data to the server using {@link client.ChatClient}</li>
 *     <li>Receiving and displaying server responses (success or various failure reasons)</li>
 * </ul>
 *
 * <p><b>Validation Rules:</b></p>
 * <ul>
 *     <li>Phone number must start with <code>05</code> and be exactly 10 digits long</li>
 *     <li>Email must be in a valid email format (e.g., user@example.com)</li>
 *     <li>All fields are required</li>
 * </ul>
 *
 * <p>The controller automatically closes the registration window upon successful registration.</p>
 */
public class RegisterSubscriberController {

    /** Static reference to this controller (used from ChatClient)*/
    public static RegisterSubscriberController instance;

    /**
     * Initializes the controller.
     * Called automatically by JavaFX after FXML loading.
     * Sets the static instance reference for external access (e.g., from ChatClient).
     */    @FXML
    public void initialize() {
        instance = this;
    }
    // === FXML Input Fields ===
    
    /** Username input field */
    @FXML private TextField usernameField;
    
    /** Phone number input field */
    @FXML private TextField phoneField;
    
    /** Email address input field */
    @FXML private TextField emailField;
    
    /** Password input field */
    @FXML private TextField passwordField;

    /**
     * Triggered when the "Register" button is clicked.
     * <p>
     * Validates the form fields for:
     * <ul>
     *     <li>Non-empty fields</li>
     *     <li>Valid phone number format (starts with 05 and 10 digits)</li>
     *     <li>Valid email format</li>
     * </ul>
     * <p>
     * If all validations pass, a message is constructed and sent to the server
     * to register the new subscriber.
     * </p>
     */
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        // === Validation ===
        if (username.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Missing Fields", "Please fill in all fields.");
            return;
        }

        if (!phone.matches("^05\\d{8}$")) {
            showAlert(Alert.AlertType.ERROR, "Invalid Phone", "Phone number must start with 05 and be 10 digits long.");
            return;
        }

        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            showAlert(Alert.AlertType.ERROR, "Invalid Email", "Please enter a valid email address.");
            return;
        }

        // === Send registration request to server ===
        ArrayList<String> msg = new ArrayList<>();
        msg.add("add_subscriber");
        msg.add(username);
        msg.add(password);
        msg.add(phone);
        msg.add(email);
        ChatClient.getClient().sendMessageToServer(msg);
    }

    /**
     * Handles the registration response sent by the server.
     *
     * <p>Expected response values from the server:</p>
     * <ul>
     *     <li><code>"success"</code> – Registration completed successfully</li>
     *     <li><code>"username_exists"</code> – The chosen username is already taken</li>
     *     <li><code>"email_exists"</code> – The provided email address is already registered</li>
     *     <li><code>"phone_exists"</code> – The phone number is already associated with another account</li>
     *     <li><code>[any other string]</code> – Registration failed due to an unspecified server error</li>
     * </ul>
     *
     * <p>This method is called from {@link client.ChatClient} after the server processes the
     * <code>add_subscriber</code> request. Based on the response, it shows an appropriate alert
     * and closes the registration window if the registration succeeded.</p>
     *
     * @param result the response string returned from the server after registration attempt
     */
    public void handleRegistrationResponse(String result) {
        switch (result) {
            case "success" -> {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Subscriber registered successfully!");
                closeWindow();
            }
            case "username_exists" ->
                showAlert(Alert.AlertType.ERROR, "Username Taken", "This username is already in use.");
            case "email_exists" ->
                showAlert(Alert.AlertType.ERROR, "Email Taken", "This email is already in use.");
            case "phone_exists" ->
                showAlert(Alert.AlertType.ERROR, "Phone Taken", "This phone number is already in use.");
            default ->
                showAlert(Alert.AlertType.ERROR, "Error", "Registration failed: " + result);
        }
    }

    /**
     * Triggered when the user clicks the "Cancel" button.
     * Closes the registration window without saving.
     */
    @FXML
    private void handleCancel() {
        closeWindow();
    }
    /**
     * Closes the current registration window (stage).
     * Used internally by both cancel and success actions.
     */
    private void closeWindow() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    /**
     * Displays a popup alert with the specified type and message.
     *
     * @param type    the type of alert (e.g., ERROR, INFORMATION)
     * @param title   the title of the alert dialog
     * @param message the content message to show
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}