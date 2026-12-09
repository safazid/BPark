package controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import client.ClientUI;

import java.util.ArrayList;

/**
 * Controller for handling vehicle delivery using a subscriber code in the terminal interface of BPARK.
 *
 * <p>This screen allows the subscriber to select a custom parking duration,
 * submit a delivery request, and receive their parking code if approved.</p>
 *
 * <h2>Main Functionalities:</h2>
 * <ul>
 *     <li>Duration selection (hours and minutes) via combo boxes</li>
 *     <li>Validation of selected duration (between 15 and 240 minutes)</li>
 *     <li>Sending delivery request to the server</li>
 *     <li>Displaying animated progress for vehicle delivery</li>
 *     <li>Showing result message or generated parking code</li>
 * </ul>
 *
 * <p>This controller is used only within the **terminal flow** (not from home access).</p>
 */
public class DeliverBySubscriptionController {
    /** ComboBox for selecting delivery duration hours (0–4 hours) */
    @FXML private ComboBox<Integer> hoursBox;
    
    /** ComboBox for selecting delivery duration minutes (0, 15, 30, 45) */
    @FXML private ComboBox<Integer> minutesBox;
    
    /** Label for showing validation or error messages */
    @FXML private Label errorLabel;
    
    /** ProgressBar shown during simulated vehicle delivery */
    @FXML private ProgressBar progressBar;
    
    /** Label showing delivery progress messages */
    @FXML private Label simulationLabel;
    
    /** TextFlow area for showing result messages or parking code */
    @FXML private TextFlow resultTextFlow;
    
    /** The subscriber code of the logged-in user */
    private int subscriberCode;

    /** Static reference used by {@link client.ChatClient} to access controller methods */
    public static DeliverBySubscriptionController instance;

    /**
     * Sets the subscriber code for this session.
     *
     * @param code the subscriber's unique numeric code
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }
    /**
     * JavaFX initialization method.
     * Populates the ComboBoxes and sets the controller's static instance.
     */
    @FXML
    public void initialize() {
        instance = this;

        // Populate hours (0 to 4)
        for (int i = 0; i <= 4; i++) hoursBox.getItems().add(i);

        // Populate minutes (0, 15, 30, 45)
        for (int i = 0; i <= 59; i += 15) minutesBox.getItems().add(i);
    }

    /**
     * Triggered when the user clicks the "Submit" button.
     * Validates input and sends a delivery request to the server if valid.
     */
    @FXML
    private void handleSubmit() {
        Integer hours = hoursBox.getValue();
        Integer minutes = minutesBox.getValue();

        if (hours == null || minutes == null) {
            showResult("❌ Please select both hours and minutes.", false);
            return;
        }

        int totalMinutes = hours * 60 + minutes;

        if (totalMinutes < 15 || totalMinutes > 240) {
            showResult("❌ Duration must be between 15 and 240 minutes.", false);
            return;
        }

        // Construct message and send to server
        ArrayList<String> msg = new ArrayList<>();
        msg.add("deliver_with_duration");
        msg.add(String.valueOf(subscriberCode));
        msg.add(String.valueOf(totalMinutes));

        ClientUI.chat.sendMessageToServer(msg);
    }
    /**
     * Displays a result message (success or error) in the {@code resultTextFlow} area.
     *
     * @param message the message to display
     * @param success whether the message is a success (true) or failure (false)
     */
    public void showResult(String message, boolean success) {
        Platform.runLater(() -> {
            resultTextFlow.getChildren().clear();
            Text txt = new Text(message);
            txt.setStyle("-fx-fill: " + (success ? "#00cc00" : "#FF3B3B") + "; -fx-font-size: 14px; -fx-font-weight: bold;");
            resultTextFlow.getChildren().add(txt);
        });
    }
    /**
     * Simulates a delivery animation and displays the parking code at the end.
     *
     * <p>This method is called by the {@link client.ChatClient} after a successful
     * server response to the delivery request.</p>
     *
     * @param parkingCode the generated parking code returned by the server
     */
    public void showSimulationProgressDeliver(String parkingCode) {
        Platform.runLater(() -> {
            resultTextFlow.getChildren().clear();
            errorLabel.setText("");
            simulationLabel.setText("⏳ Processing your delivery request...");
            simulationLabel.setVisible(true);
            progressBar.setVisible(true);
            simulationLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
        });

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                Platform.runLater(() -> simulationLabel.setText("🚗 Delivering your vehicle... Please wait to receive your code"));

                Thread.sleep(5000);
                Platform.runLater(() -> {
                    simulationLabel.setText("");
                    progressBar.setVisible(false);
                    resultTextFlow.getChildren().clear();

                    Text line1 = new Text("✅ Vehicle delivered. You're done!\n");
                    line1.setStyle("-fx-fill: #00cc00; -fx-font-weight: bold; -fx-font-size: 14px;");
                    Text line2 = new Text("✅ Your parking code: " + parkingCode);
                    line2.setStyle("-fx-fill: yellow; -fx-font-weight: bold; -fx-font-size: 14px;");
                    resultTextFlow.getChildren().addAll(line1, line2);
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
