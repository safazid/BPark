package controllers;

import client.ChatClient;
import client.ClientUI;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.ArrayList;

/**
 * Controller for the "Forgot Code / Password" screen in the BPARK smart parking system.
 *
 * <p>Provides functionality to recover user credentials depending on the login method:</p>
 * <ul>
 *     <li><b>Terminal Mode:</b> Recovers the subscriber's code using email or phone</li>
 *     <li><b>Home Mode:</b> Recovers the subscriber's password</li>
 * </ul>
 *
 * <p>The user must enter a valid email address or phone number. Upon validation,
 * a recovery request is sent to the server, and the result is displayed based on the server's response.</p>
 *
 * <h2>Expected Server Responses:</h2>
 * <ul>
 *     <li><code>success</code> – code or password was sent successfully</li>
 *     <li><code>not_found</code> – no matching record was found in the database</li>
 *     <li><code>db_error</code> – database access failed</li>
 * </ul>
 */
public class ForgotCodeController {
	
    /** Text field where the user enters either an email or a phone number */
    @FXML private TextField inputField;
    
    /** Label used to display success, error, or info messages */
    @FXML private Label resultLabel;
    
    /** Mode of recovery: "home" = password, "terminal" = subscription code */
    private String mode;

    /**
     * Sets the recovery mode for this screen.
     *
     * @param mode a string indicating the context, either <code>"home"</code> or <code>"terminal"</code>
     */
    public void setMode(String mode) {
        this.mode = mode;
    }

    /**
     * Triggered when the user clicks the "Send" button.
     * Validates the entered input (email or phone), constructs a recovery request,
     * and sends it to the server using the {@link ClientUI#chat} connection.
     */
    @FXML
    private void handleSend() {
        String input = inputField.getText().trim();

        if (input.isEmpty()) {
            resultLabel.setText("⚠️ Please enter your email or phone number.");
            resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            return;
        }

        // Input validation: must be valid email or phone number
        boolean isEmail = input.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$");
        boolean isPhone = input.matches("^\\d{9,10}$");

        if (!isEmail && !isPhone) {
            resultLabel.setText("⚠️ Enter a valid email or phone number.");
            resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            return;
        }

        // Build message and send to server
        ArrayList<String> msg = new ArrayList<>();
        msg.add("forgot_code");
        msg.add(input);
        msg.add(mode);

        ChatClient.forgotCodeController = this;
        ClientUI.chat.sendMessageToServer(msg);
    }


    /**
     * Called by the {@link ChatClient} after receiving a response from the server
     * regarding the password/code recovery request.
     *
     * @param response a string from the server indicating the result:
     *                 <code>"success"</code>, <code>"not_found"</code>, or <code>"db_error"</code>
     */
    public void handleServerResponse(String response) {
        switch (response) {
            case "success" -> {
                resultLabel.setText("✅ Code sent successfully! Check your email.");
                resultLabel.setStyle("-fx-text-fill: #00cc00;");
            }
            case "not_found" -> {
                resultLabel.setText("❌ No matching record found.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            default -> {
                resultLabel.setText("❌ An error occurred. Please try again.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
        }
    }
}
