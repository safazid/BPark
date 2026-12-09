package controllers;

import client.ChatClient;
import client.ClientUI;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import server.DBHandler;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Controller for the BPARK Login screen.
 *
 * <p>This screen supports login for all system roles:</p>
 * <ul>
 *     <li><b>Subscriber:</b> via username/password (home) or via code/tag (terminal)</li>
 *     <li><b>Attendant:</b> via username/password</li>
 *     <li><b>Manager:</b> via username/password</li>
 * </ul>
 *
 * <p>Features include:</p>
 * <ul>
 *     <li>Dynamic field toggling based on role and entry type</li>
 *     <li>Forgot password/code handling</li>
 *     <li>Guest access</li>
 *     <li>Full server communication and role-based navigation</li>
 * </ul>
 *
 * <p>Communicates with the server via {@link client.ChatClient} and {@link client.ClientUI}.</p>
 */
public class LoginController {

    /** Stores the last subscriber code that logged in successfully */
    public static int lastSubscriberCode; 

    // === FXML UI Components ===
    @FXML private ComboBox<String> roleCombo;               // Role selection: Subscriber / Attendant / Manager
    @FXML private ComboBox<String> entryTypeCombo;          // Entry type for subscribers: From Home / From Terminal
    @FXML private HBox entryTypeBox;                        // Wrapper for entry type
    @FXML private TextField usernameField;                  // Username input
    @FXML private PasswordField passwordField;              // Password input
    @FXML private TextField subscriptionCodeField;          // Subscription code (for terminal login)
    @FXML private Hyperlink forgotLink;                     // Forgot password/code link
    @FXML private HBox methodBox;                           // Wrapper for login method (code/tag)
    @FXML private ComboBox<String> methodComboBox;          // Login method for terminal: Code / Tag ID
    @FXML private TextField tagIdField;                     // Tag reader ID field

    /** Stores subscriber entry context: "home" or "terminal" */
    private String entryMode; 

    /**
     * Initializes the login screen after FXML is loaded.
     * Sets up combo boxes, hides fields based on role selection, and attaches event handlers.
     */
    public void initialize() {
        // Populate role options
        roleCombo.setItems(FXCollections.observableArrayList("Subscriber", "Attendant", "Manager"));
        toggleFields(null);

        // Event handlers for role and entry type changes
        roleCombo.setOnAction(e -> toggleFields(roleCombo.getValue()));
        entryTypeCombo.setOnAction(e -> updateSubscriberEntryType());

        // Reference to this controller (used in ChatClient)
        ChatClient.loginController = this;

        // Hide advanced options by default
        methodBox.setVisible(false);
        tagIdField.setVisible(false);
        subscriptionCodeField.setVisible(false);

        // Setup method combo box (used when logging in from terminal)
        methodComboBox.setItems(FXCollections.observableArrayList("By Code", "By Tag ID"));
        methodComboBox.setOnAction(e -> {
            String method = methodComboBox.getValue();
            if ("By Code".equals(method)) {
                subscriptionCodeField.setVisible(true);
                tagIdField.setVisible(false);
                forgotLink.setVisible(true);
            } else if ("By Tag ID".equals(method)) {
                subscriptionCodeField.setVisible(false);
                tagIdField.setVisible(true);
                forgotLink.setVisible(false);
            }
        });
    }

    /**
     * Toggles visibility of input fields based on the selected user role.
     *
     * @param role selected role: "Subscriber", "Attendant", or "Manager"
     */
    private void toggleFields(String role) {
        // Hide all fields by default
        usernameField.setVisible(false);
        passwordField.setVisible(false);
        subscriptionCodeField.setVisible(false);
        entryTypeBox.setVisible(false);
        forgotLink.setVisible(false);

        if ("Subscriber".equals(role)) {
            // Show entry type selector
            entryTypeBox.setVisible(true);
            entryTypeCombo.setItems(FXCollections.observableArrayList("From Home", "From Terminal"));
            entryTypeCombo.getSelectionModel().clearSelection();
        } else if ("Attendant".equals(role) || "Manager".equals(role)) {
            // Show username and password
            usernameField.setVisible(true);
            passwordField.setVisible(true);
        }
    }

    /**
     * Updates the subscriber login fields based on entry type: "From Home" or "From Terminal".
     */
    private void updateSubscriberEntryType() {
        String type = entryTypeCombo.getValue();

        if ("From Home".equals(type)) {
            // Show username/password fields
            usernameField.setVisible(true);
            passwordField.setVisible(true);
            methodBox.setVisible(false);
            subscriptionCodeField.setVisible(false);
            tagIdField.setVisible(false);
            forgotLink.setVisible(true);
        } else if ("From Terminal".equals(type)) {
            // Show login method options
            usernameField.setVisible(false);
            passwordField.setVisible(false);
            forgotLink.setVisible(true);
            methodBox.setVisible(true);
            methodComboBox.getSelectionModel().clearSelection();
            subscriptionCodeField.setVisible(false);
            tagIdField.setVisible(false);
        }
    }

    /**
     * Handles login logic based on the selected user role and login method.
     * 
     * <p>This method is triggered when the user clicks the "Login" button. It performs the following steps:</p>
     * <ul>
     *   <li>Ensures a connection to the server via {@link ChatClient}</li>
     *   <li>Determines the selected role: Subscriber, Attendant, or Manager</li>
     *   <li>Constructs the appropriate login request message depending on the role and entry method</li>
     *   <li>Sends the message to the server using {@code ClientUI.chat.sendMessageToServer(msg)}</li>
     *   <li>If the subscriber logs in "From Terminal" using "By Tag ID", a simulated scanning dialog is shown with delays</li>
     * </ul>
     * 
     * <p>Message structure varies by role:</p>
     * <ul>
     *   <li><b>Subscriber from Home:</b> ["login_subscriber_home", username, password]</li>
     *   <li><b>Subscriber from Terminal by Code:</b> ["login_subscriber_terminal", subscriberCode]</li>
     *   <li><b>Subscriber from Terminal by Tag ID:</b> ["login_subscriber_tag", tagID]</li>
     *   <li><b>Attendant:</b> ["login_attendant", username, password]</li>
     *   <li><b>Manager:</b> ["login_manager", username, password]</li>
     * </ul>
     * 
     * <p>If any required field is missing or invalid, a warning dialog is displayed and the request is aborted.</p>
     * 
     * <p>Simulated tag ID login includes a scanning message that appears for 3 seconds followed by a "Tag verified"
     * message, then proceeds with sending the request to the server after a short delay.</p>
     * 
     * @implNote This method assumes that {@code roleCombo}, {@code entryTypeCombo}, {@code usernameField}, 
     *           {@code passwordField}, {@code subscriptionCodeField}, and {@code tagIdField} are properly initialized.
     */
    @FXML
    private void handleLogin() {
        // Ensure connection to server
        if (ChatClient.getClient() == null || !ChatClient.getClient().isConnected()) {
            ChatClient client = new ChatClient("localhost", 5555);
            ClientUI.chat = client;
        }

        String role = roleCombo.getValue();
        ArrayList<String> msg = new ArrayList<>();

        if ("Subscriber".equals(role)) {
            String entryType = entryTypeCombo.getValue();

            if ("From Home".equals(entryType)) {
                msg.add("login_subscriber_home");
                msg.add(usernameField.getText());
                msg.add(passwordField.getText());
                entryMode = "home";

                ClientUI.chat.sendMessageToServer(msg);

            } else if ("From Terminal".equals(entryType)) {
                String method = methodComboBox.getValue();
                if ("By Code".equals(method)) {
                    msg.add("login_subscriber_terminal");
                    msg.add(subscriptionCodeField.getText());
                    entryMode = "terminal";

                    ClientUI.chat.sendMessageToServer(msg);

                } else if ("By Tag ID".equals(method)) {
                    msg.add("login_subscriber_tag");
                    msg.add(tagIdField.getText());
                    entryMode = "terminal";

                    // Show simulated scanning message
                    Alert scanningAlert = new Alert(Alert.AlertType.INFORMATION);
                    scanningAlert.setTitle("Scanning Tag");
                    scanningAlert.setHeaderText(null);
                    scanningAlert.setContentText("Your tag ID is being scanned...");
                    scanningAlert.show();

                    // First pause: show scanning for 3 seconds
                    PauseTransition pause = new PauseTransition(Duration.seconds(3.0));
                    pause.setOnFinished(event -> {
                        scanningAlert.setContentText("Tag verified. Logging in...");

                        // Second pause: short delay before sending message
                        PauseTransition pause2 = new PauseTransition(Duration.seconds(1.5));
                        pause2.setOnFinished(e -> {
                            scanningAlert.close();
                            ClientUI.chat.sendMessageToServer(msg);
                        });
                        pause2.play();
                    });
                    pause.play();

                } else {
                    showWarning("Please select a login method (Code or Tag Reader).");
                    return;
                }

            } else {
                return;
            }

        } else if ("Attendant".equals(role)) {
            msg.add("login_attendant");
            msg.add(usernameField.getText());
            msg.add(passwordField.getText());
            ClientUI.chat.sendMessageToServer(msg);

        } else if ("Manager".equals(role)) {
            msg.add("login_manager");
            msg.add(usernameField.getText());
            msg.add(passwordField.getText());
            ClientUI.chat.sendMessageToServer(msg);

        } else {
            return;
        }
    }


    /**
     * Handles guest access by loading the guest view screen directly.
     */
    @FXML
    private void handleGuest() {
        if (ChatClient.getClient() == null || !ChatClient.getClient().isConnected()) {
            ChatClient client = new ChatClient("localhost", 5555);
            ClientUI.chat = client;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GuestView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Available Parking Spots");
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) roleCombo.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the Forgot Code/Password screen and sets the recovery mode.
     */
    @FXML
    private void handleForgot() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/forgotCode.fxml"));
            Parent root = loader.load();
            ForgotCodeController controller = loader.getController();

            // Determine mode
            String selectedEntry = entryTypeCombo.getValue();
            controller.setMode("From Terminal".equals(selectedEntry) ? "terminal" : "home");

            Stage stage = new Stage();
            stage.setTitle("🔑 Forgot Code");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Called by {@link client.ChatClient} when a login response is received from the server.
     *
     * <p>This method is responsible for handling the server's login response
     * and directing the user to the appropriate home screen based on their role and login context.</p>
     *
     * <p>The method performs the following actions:</p>
     * <ul>
     *     <li>Checks if the login was successful for a subscriber, attendant, or manager.</li>
     *     <li>In case of subscriber login, determines whether the login was from <b>home</b> or <b>terminal</b>.</li>
     *     <li>For subscriber-home logins, loads the full subscriber information including phone and email from the database,
     *         and passes them to the {@link controllers.SubscriberHomeController} using {@code setSubscriberInfo()}.</li>
     *     <li>For subscriber-terminal logins, loads only the subscriber code and username.</li>
     *     <li>In case of attendant or manager login, loads the corresponding home screen directly.</li>
     *     <li>If login fails, shows an error message to the user.</li>
     * </ul>
     *
     * @param response the response string received from the server.
     *                 Possible values:
     *                 <ul>
     *                     <li>{@code "login_response:success:1009"} – subscriber login success</li>
     *                     <li>{@code "attendant_login_response:success"} – attendant login success</li>
     *                     <li>{@code "manager_login_response:success"} – manager login success</li>
     *                     <li>Any other value – indicates login failure</li>
     *                 </ul>
     *
     * @see client.ChatClient
     * @see controllers.SubscriberHomeController
     * @see controllers.SubscriberTerminalController
     * @see controllers.LoginController#entryMode
     */
    public void handleLoginResponse(String response) {
        try {
            Parent root;

            if (response.startsWith("login_response:success:")) {
                int subCode = Integer.parseInt(response.split(":")[2]);
                lastSubscriberCode = subCode;

                if ("home".equals(entryMode)) {
                    ClientUI.loginPassword = passwordField.getText();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("SubscriberHome.fxml"));
                    root = loader.load();
                    SubscriberHomeController controller = loader.getController();
                    String username = usernameField.getText();
                    String phone = DBHandler.getPhoneOfSubscriber(subCode);
                    String email = DBHandler.getEmailOfSubscriber(subCode);
                    controller.setSubscriberInfo(subCode, "home", username, phone, email);

                    
                } else { // terminal
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("SubscriberTerminalHome.fxml"));
                    root = loader.load();
                    SubscriberTerminalController controller = loader.getController();
                    controller.setSubscriberCode(subCode);
                    controller.setLoggedInUsername(DBHandler.getSubscriberUsernameByCode(subCode));
                    controller.updateWelcomeLabel();
                }

            } else if (response.equals("attendant_login_response:success")) {
                root = FXMLLoader.load(getClass().getResource("AttendantHome.fxml"));

            } else if (response.equals("manager_login_response:success")) {
                //root = FXMLLoader.load(getClass().getResource("ManagerHome.fxml"));
            	FXMLLoader loader = new FXMLLoader(getClass().getResource("ManagerHome.fxml"));
                root = loader.load();
                ManagerHomeController controller = loader.getController();
                ManagerHomeController.instance = controller;
                ChatClient.managerHomeController = controller; 
                
            } else {
                showError("Login failed. Please check your credentials.");
                return;
            }
            Stage stage = new Stage();
            stage.setTitle("BPARK Home");
            stage.setScene(new Scene(root));
            stage.show();

            // Close login window
            ((Stage) roleCombo.getScene().getWindow()).close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Displays a warning dialog with the specified message.
     *
     * @param message the warning message to display
     */
    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    /**
     * Displays an error dialog with the specified message.
     *
     * @param message the error message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
