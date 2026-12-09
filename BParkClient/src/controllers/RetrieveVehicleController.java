package controllers;

import client.ClientUI;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
/**
 * Controller for handling vehicle retrieval and parking time extension
 * in the BPARK smart parking terminal.
 *
 * <p>This controller is used in the terminal interface by subscribers to:</p>
 * <ul>
 *     <li>Retrieve their vehicle using a parking code</li>
 *     <li>Extend the parking duration within allowed limits</li>
 *     <li>Request parking code reminders via email or simulated SMS</li>
 *     <li>Return to the terminal home screen</li>
 * </ul>
 *
 * <p>The retrieval process sends two server messages: one for initiating vehicle retrieval,
 * and another for checking whether the vehicle was picked up late.</p>
 *
 * <p>Direct interaction with the server is done via {@link client.ClientUI},
 * and local validation logic uses {@code server.DBHandler}.</p>
 */
public class RetrieveVehicleController {

    /** Progress bar used during simulated vehicle retrieval */
    @FXML private ProgressBar progressBar;
  
    /** Label showing the current simulation status */
    @FXML private Label simulationLabel;
    
    /** Input field for the user's parking code */
    @FXML private TextField parkingCodeField;
    
    /** Label to show the result of operations */
    @FXML private Label resultLabel;
    
    /** Input field for entering minutes to extend parking */
    @FXML private TextField minutesField;

    /** Singleton instance of this controller */
    public static RetrieveVehicleController instance;
    
    /** Subscriber code of the currently logged-in user */
    private int subscriberCode;

    /**
     * Sets the subscriber code of the currently logged-in subscriber.
     *
     * @param code the unique code of the subscriber
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }
    
    /** Optional: Subscriber name for internal tracking */
    @SuppressWarnings("unused")
    private String subscriberName;

    /**
     * Sets the subscriber name (not displayed in the UI but stored internally).
     *
     * @param name subscriber's full name
     */
    public void setSubscriberName(String name) {
        this.subscriberName = name;
    }

    /**
     * Handles the action of extending a current parking reservation.
     * <ul>
     *     <li>Validates input fields (code and minutes)</li>
     *     <li>Sends the request directly to {@link server.DBHandler}</li>
     *     <li>Displays the result to the user</li>
     * </ul>
     */
    @FXML
    private void handleExtend() {
        String code = parkingCodeField.getText().trim();
        String minutesText = minutesField.getText().trim();

        if (code.isEmpty()) {
            resultLabel.setText("Please enter the parking code.");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        int newMinutes;
        try {
            newMinutes = Integer.parseInt(minutesText);
            if (newMinutes <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            resultLabel.setText("Please enter a valid number of minutes.");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Direct DB call (only used in terminal context)
        String result = server.DBHandler.extendReservation(code, subscriberCode, newMinutes);

        switch (result) {
            case "success" -> {
                resultLabel.setText("✅ Parking extended by " + newMinutes + " minutes.");
                resultLabel.setStyle("-fx-text-fill: #00cc00;");
            }
            case "fail:not_in_parking" -> {
                resultLabel.setText("❌ Vehicle not currently in parking.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            case "fail:too_long" -> {
                resultLabel.setText("❌ Maximum extension time exceeded.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
            default -> {
                resultLabel.setText("❌ Extension failed.");
                resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            }
        }

        parkingCodeField.clear();
        minutesField.clear();
    }

    /**
     * Handles the vehicle retrieval process.
     * <ul>
     *     <li>Validates ownership of the parking code</li>
     *     <li>Sends a retrieval request to the server</li>
     *     <li>Triggers a second request to check for late pickup</li>
     *     <li>Simulates progress with a loading delay</li>
     * </ul>
     */
    @FXML
    private void handleRetrieve() {
        System.out.println("Logged in subscriberCode = " + subscriberCode);
        String code = parkingCodeField.getText().trim();

        if (code.isEmpty()) {
            resultLabel.setText("Please enter the parking code.");
            resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            return;
        }

        // Local DB validation before sending request
        if (!server.DBHandler.isParkingCodeOwnedBySubscriber(code, subscriberCode)) {
            resultLabel.setText("You do not own this parking code.");
            resultLabel.setStyle("-fx-text-fill: #FF3B3B;");
            return;
        }

        // Send main retrieval message
        ArrayList<String> retrieveMsg = new ArrayList<>();
        retrieveMsg.add("retrieve_vehicle");
        retrieveMsg.add(code);
        retrieveMsg.add(String.valueOf(subscriberCode));
        ClientUI.chat.sendMessageToServer(retrieveMsg);

        // Send late exit check message
        ArrayList<String> checkLateMsg = new ArrayList<>();
        checkLateMsg.add("check_late_exit");
        checkLateMsg.add(code);
        ClientUI.chat.sendMessageToServer(checkLateMsg);

        simulationLabel.setText("🔄 Retrieving vehicle, please wait...");
        resultLabel.setText("");

        // Simulated delay (UX purpose)
        new Thread(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            Platform.runLater(() -> {
                simulationLabel.setText("✅ Vehicle is ready for pickup!");
                resultLabel.setText("Retrieval request sent.");
                resultLabel.setStyle("-fx-text-fill: #00cc00;");
            });
        }).start();

        parkingCodeField.clear();
    }


    /**
     * Navigates back to the Subscriber Terminal home screen.
     */
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/SubscriberTerminalHome.fxml"));
            Parent root = loader.load();
            SubscriberTerminalController controller = loader.getController();
            controller.setSubscriberCode(subscriberCode);

            Stage stage = new Stage();
            stage.setTitle("BPARK Terminal");
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) parkingCodeField.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends the parking code to the subscriber’s registered email.
     */
    @FXML
    private void handleSendMail() {
        System.out.println("📤 handleSendMail triggered!");
        ArrayList<String> msg = new ArrayList<>();
        msg.add("send_parking_code_email");
        msg.add(String.valueOf(subscriberCode));
        ClientUI.chat.sendMessageToServer(msg);
    }

    /**
     * Sends a simulated SMS with the parking code (used for demo purposes).
     */
    @FXML
    private void handlefakesms() {
        System.out.println("📱 handlefakesms triggered for subscriber: " + subscriberCode);
        if (subscriberCode <= 0) {
            System.out.println("⚠️ subscriberCode not set or invalid.");
            return;
        }
        ArrayList<String> msg = new ArrayList<>();
        msg.add("send_fake_sms");
        msg.add(String.valueOf(subscriberCode));
        ClientUI.chat.sendMessageToServer(msg);
    }

    /**
     * Displays a simulated "vehicle on the way" progress label.
     * This is called from {@link client.ChatClient} after retrieval is confirmed.
     */
    public void showSimulationProgress() {
        resultLabel.setText("⏳ Vehicle is on the way...");
        resultLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
    }

    /**
     * Utility method to display a blocking error alert dialog.
     *
     * @param msg the error message to display
     */
    @SuppressWarnings("unused")
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
