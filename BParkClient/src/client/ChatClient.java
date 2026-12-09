package client;

import controllers.*;
import entities.ParkingHistory;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import ocsf.client.AbstractClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The ChatClient class represents the active connection between the BPARK client and the server.
 * <p>
 * It extends {@link ocsf.client.AbstractClient} and acts as the central message handler for all server responses.
 * The class interprets both string-based commands and structured ArrayList data, and dispatches actions
 * to the corresponding JavaFX controllers (e.g., login, reservations, reports).
 * </p>
 *
 * <p>
 * Responsibilities include:
 * <ul>
 *     <li>Handling login responses and role-based redirections</li>
 *     <li>Routing reservation and delivery results to the appropriate controller</li>
 *     <li>Displaying UI alerts based on server validation</li>
 *     <li>Managing one-time screens such as Active Reservations</li>
 * </ul>
 *
 *
 * <p>
 * This class follows a Singleton pattern via the static {@code instance} field
 * and maintains references to active stages and controllers to support smooth navigation.
 * </p>
 */

public class ChatClient extends AbstractClient {

    // ====== Controllers ======
	/** Reference to the LoginController, used to update the login screen after server responses. */
    public static LoginController loginController;
    
    /** Reference to the ForgotCodeController, used to show forgot password/code results. */
    public static ForgotCodeController forgotCodeController;
    
    /** Reference to the GuestViewController, used to display parking spot status for guests. */
    public static GuestViewController guestViewController;
    
    /** Reference to the ActiveReservationsController, used for displaying active reservation data. */
    public static ActiveReservationsController activeReservationsController;
   
    /** Reference to the ManagerHomeController, used to display reports and manager-related responses. */
    public static ManagerHomeController managerHomeController;
    
    // ====== Instance & Caller Info ======

/**
 * Singleton instance of ChatClient.
 * Used to access the client from anywhere in the application.
 */
    public static ChatClient instance;
    
    /**
     * Reference to the currently opened Attendant home screen stage.
     * Used to control window transitions when the attendant views subscribers or reservations.
     */
    public static Stage attendantHomeStage;
    
    /**
     * Reference to the window that initiated the current request (e.g., manager or attendant).
     * Used to close the previous screen when a new one is opened.
     */
    private Stage callerStage;
  
    // ====== Flags ======
    /**
     * Flag to track whether the Active Reservations screen is currently open.
     * Prevents multiple instances of the screen from being opened simultaneously.
     */
    private static boolean isActiveReservationsOpen = false;
    
    /**
     * Flag to track whether the Active Reservations view was opened by a Manager.
     * Used to adjust behavior or navigation upon closing.
     */
    private static boolean calledFromManagerForActiveReservations = false;
    
    /**
     * Flag to indicate whether the subscribers view was opened by the Manager (vs Attendant).
     */
    public static boolean isCallerManagerForSubscribers = false;
    // ====== Constructor ======
    
    /**
     * Constructs a new ChatClient with the given server host and port.
     * Attempts to open a connection immediately upon creation.
     *
     * @param host the server host (usually "localhost")
     * @param port the port number the server is listening on
     */
    public ChatClient(String host, int port) {
        super(host, port);
        instance = this;
        try {
            openConnection();
            System.out.println("Connected to server successfully.");
        } catch (IOException e) {
            System.out.println("Failed to connect to server.");
        }
    }
    // ====== Setters / Getters ======
    
    /**
     * Returns the singleton instance of the ChatClient.
     *
     * @return the active ChatClient instance
     */
    public static ChatClient getClient() { return instance;}
    
    /**
     * Sets the stage that initiated the current action (e.g., Manager or Attendant screen),
     * so that it can be closed after the next screen is loaded.
     *
     * @param stage the initiating Stage to track
     */
    public void setCallerStage(Stage stage) { this.callerStage = stage;}
   
    /**
     * Sets whether the Active Reservations window is currently open.
     *
     * @param value true if the window is open, false otherwise
     */
    public static void setActiveReservationsOpen(boolean value) {isActiveReservationsOpen = value;}
    
    /**
     * Sets whether the Active Reservations view was opened by a Manager.
     *
     * @param isManager true if opened by Manager, false if by Attendant
     */
    public static void setCalledFromManager(boolean isManager) {calledFromManagerForActiveReservations = isManager;}
  
    /**
     * Overrides the AbstractClient method to handle messages received from the server.
     *
     * <p>This method acts as the main message router in the BPARK system. It checks the type of the received
     * message and delegates the response to the appropriate handler method based on its prefix.</p>
     *
     * <p>Supported message types include:
     * <ul>
     *     <li>String-based messages (e.g., login responses, delivery status, reports)</li>
     *     <li>ArrayList of Strings (e.g., active reservations list)</li>
     * </ul>
     * </p>
     *
     * <p>The response prefixes are used to identify and dispatch to methods such as:
     * <ul>
     *     <li>{@code handleLoginResponse}</li>
     *     <li>{@code handleReservationResponse}</li>
     *     <li>{@code handleSubscribersList}</li>
     *     <li>...and many others</li>
     * </ul>
     * </p>
     *
     * <p>All UI updates are dispatched to the JavaFX Application Thread using {@link javafx.application.Platform#runLater}.</p>
     *
     * @param msg The message received from the server. Can be a {@code String} or an {@code ArrayList<String>}.
     */
    @Override
    protected void handleMessageFromServer(Object msg) {
        // Check if the received message is a String (typical response from the server)
        if (msg instanceof String response) {
            System.out.println("Message from server: " + response);
            // === Routing logic based on message prefix ===

            // Handle different types of login responses (subscriber, attendant, manager)
            if (response.startsWith("login_response") || response.startsWith("attendant_login_response") || response.equals("manager_login_response:success") || response.equals("role_mismatch")) {
                handleLoginResponse(response);
            }        
            // Handle forgot password/code response
            else if (response.startsWith("forgot_code_response:")) {
                handleForgotCode(response);
            } 
            // Handle cancel reservation response
            else if (response.startsWith("cancel_reservation_response:")) {
                handleCancelReservation(response);
            }
            // Handle response related to delivery using subscription
            else if (response.startsWith("deliver_duration_response:")) {
                handleDeliverDuration(response);
            } 
            // Handle delivery using confirmation code response
            else if (response.startsWith("confirmation_deliver_response:")) {
                handleConfirmationDelivery(response);
            } 
            // Handle server response with the list of subscribers
            else if (response.startsWith("subscribers_list:")) {
                handleSubscribersList(response);
            }
            // Handle result of reservation attempt
            else if (response.startsWith("reservation_response:")) {
                handleReservationResponse(response);
            } 
            // Handle result of registering a new subscriber
            else if (response.startsWith("subscriber_added_response:")) {
                handleSubscriberAdded(response);
            } 
            // Handle vehicle retrieval response
            else if (response.startsWith("retrieval_response:")) {
                handleRetrievalResponse(response);
            } 
           // Handle lost code (parking or subscriber) request response
            else if (response.startsWith("lost_code_response:")) {
                handleLostCode(response);
            } 
           // Handle request to extend parking time
            else if (response.startsWith("extend_parking_response:")) {
                handleExtendParking(response);
            } 
           // Handle result of editing subscriber details
            else if (response.startsWith("update_response:")) {
                handleUpdateSubscriber(response);
            } 
           // Handle terminal delivery attempt response
            else if (response.startsWith("terminal_deliver_response:")) {
                handleTerminalDelivery(response);
            } 
           // Handle full parking history response (Subscriber side)
            else if (response.startsWith("parking_history_response:")) {
                handleParkingHistory(response);
            }
           // Handle monthly parking time report (Manager report)
            else if (response.startsWith("parking_time_report_response:")) {
                handleParkingTimeReport(response);
            } 
            // Handle manager's subscriber status report
            else if (response.startsWith("subscriber_status_report_response:")) {
                handleSubscriberStatusReport(response);
            } 
            // Handle available/occupied spot status info
            else if (response.startsWith("spot_data:")) {
                handleSpotData(response);
                //to check log
                System.out.println("✉️ Received spot_data from server");
                System.out.println("managerHomeController = " + managerHomeController); 
            }
            // Handle response about late vehicle exit
            else if (response.startsWith("late_exit_response:")) {
                handleLateExit(response);
            } 
           // Handle response after attempting to send parking code by email
            else if (response.startsWith("send_parking_code_email_response:")) {
                handleSendParkingCodeEmail(response);
            } 
           // Handle response after attempting to send fake SMS (used in terminal)
            else if (response.startsWith("fake_sms_response:")) {
                handleFakeSMS(response);
            } 
           // Catch-all for unknown/unexpected message formats
            else {
                System.out.println("Unknown message received: " + response);
            }
        }     
        // If the received message is an ArrayList (used for dynamic table content), delegate to handler
        else if (msg instanceof ArrayList<?> listMsg) {
            handleArrayListFromServer(listMsg);
        }
    }
    /**
     * Handles the login response message received from the server.
     *
     * <p>This method checks whether a {@link controllers.LoginController} instance is active,
     * and if so, delegates the response string to it for further processing.</p>
     *
     * <p>Since this method interacts with the UI, the call to {@code loginController.handleLoginResponse()}
     * is wrapped inside {@code Platform.runLater()} to ensure it runs on the JavaFX Application Thread.</p>
     *
     * @param response the response string from the server, expected to start with
     *                 {@code login_response}, {@code attendant_login_response}, or similar
     */
    private void handleLoginResponse(String response) {
    	// Check if the loginController instance exists
        if (loginController != null) {
            // Ensure UI update happens on the JavaFX Application Thread
            Platform.runLater(() -> loginController.handleLoginResponse(response));
        }
    }
    
    /**
     * Handles the server response for a "forgot code" request (subscriber forgot password or subscription code).
     *
     * <p>This method extracts the actual result from the response string
     * and forwards it to the {@link controllers.ForgotCodeController} to update the UI accordingly.</p>
     *
     * <p>The update is wrapped in {@code Platform.runLater()} to ensure it runs on the JavaFX Application Thread,
     * since it modifies UI components.</p>
     *
     * @param response the full response string from the server, expected to start with
     *                 {@code "forgot_code_response:"} followed by a result message
     */
    private void handleForgotCode(String response) {
        // Extract the actual result after the "forgot_code_response:" prefix
    	String result = response.substring("forgot_code_response:".length());
        // Ensure any UI update happens on the JavaFX Application Thread
    	Platform.runLater(() -> {
            // If the ForgotCodeController is available, pass the result to it
            if (forgotCodeController != null) {
                forgotCodeController.handleServerResponse(result);
            }
        });
    }
    /**
     * Handles the server response for a reservation cancellation request.
     *
     * <p>This method extracts the cancellation status from the response and forwards it to the
     * {@link controllers.CancelReservationController} to update the UI with the result.</p>
     *
     * <p>The UI update is performed inside {@code Platform.runLater()} to ensure it runs on the JavaFX Application Thread.</p>
     *
     * @param response the full server response string, expected to start with
     *                 {@code "cancel_reservation_response:"} followed by the status (e.g., {@code success}, {@code fail})
     */
    private void handleCancelReservation(String response) {
        // Extract the status value from the response (remove the prefix)
        String status = response.substring("cancel_reservation_response:".length());

        // Run UI updates on the JavaFX Application Thread
        Platform.runLater(() -> {
            // If the CancelReservationController is active, show the cancellation result
            if (CancelReservationController.instance != null) {
                CancelReservationController.instance.showCancelResult(status);
            }
        });
    }

    /**
     * Handles the server response for a vehicle delivery attempt using a subscriber's subscription code.
     *
     * <p>This method is part of the terminal workflow and is responsible for interpreting the delivery response.
     * It distinguishes between success and failure responses, and updates the terminal UI accordingly
     * via the {@link controllers.DeliverBySubscriptionController} singleton instance.</p>
     *
     * <p>On success, the method extracts the generated parking code and triggers a visual delivery simulation.
     * On failure, it maps known error codes (e.g., {@code fail:no_spot}, {@code fail:already_inside})
     * to user-friendly error messages and displays them to the user.</p>
     *
     * <p>All UI operations are dispatched to the JavaFX Application Thread using {@code Platform.runLater()}.</p>
     *
     * @param response the full server response string, expected to start with
     *                 {@code "deliver_duration_response:"} followed by a success or failure message
     */
    private void handleDeliverDuration(String response) {
        // Extract the actual result string after the prefix
        String result = response.substring("deliver_duration_response:".length());

        // Run UI updates on the JavaFX Application Thread
        Platform.runLater(() -> {
            // Get the singleton instance of the DeliverBySubscriptionController
            DeliverBySubscriptionController controller = DeliverBySubscriptionController.instance;

            // Ensure the controller is not null
            if (controller == null) {
                System.out.println("❗ DeliverBySubscriptionController instance is null");
                return;
            }

            // If the response indicates success
            if (result.startsWith("success:")) {
                // Extract the generated parking code
                String code = result.substring("success:".length());

                // Call method to simulate delivery with visual feedback
                controller.showSimulationProgressDeliver(code);
            } else {
                // If response indicates failure, determine the specific message
                String message;
                boolean success = false;

                // Match known failure reasons
                switch (result) {
                    case "fail:no_spot" -> message = "❌ No available parking spots.";
                    case "fail:invalid_subscriber" -> message = "❌ Invalid subscriber code.";
                    case "fail:already_inside" -> message = "🚫 You're already parked.";
                    default -> message = "❌ An unknown error occurred.";
                }

                // Show the result on the UI with failure status
                controller.showResult(message, success);
            }
        });
    }

    /**
     * Handles the server response after a vehicle delivery attempt using a reservation confirmation code.
     *
     * <p>This method parses the response into a status and message:
     * <ul>
     *     <li>If {@code success}, it triggers a delivery simulation using the generated parking code.</li>
     *     <li>If {@code fail}, it displays an appropriate error message to the user based on the failure reason
     *         (e.g., {@code invalid_code}, {@code late_arrival}, {@code already_inside}).</li>
     * </ul>
     * </p>
     *
     * <p>All interactions with the UI are routed through the {@link controllers.DeliverByReservationController}
     * and are executed on the JavaFX Application Thread via {@code Platform.runLater()}.</p>
     *
     * @param response the full server response string, expected in the format:
     *                 {@code "confirmation_deliver_response:success:<code>"} or
     *                 {@code "confirmation_deliver_response:fail:<reason>"}
     */
    private void handleConfirmationDelivery(String response) {
        // Split the response into 3 parts: "confirmation_deliver_response", "status", and "data"
        String[] parts = response.split(":", 3);
        
        // Ensure we have all required parts
        if (parts.length < 3) return;

        String status = parts[1]; // either "success" or "fail"
        String data = parts[2];   // success → code, fail → reason

        // All UI updates must run on the JavaFX Application Thread
        Platform.runLater(() -> {
            // Ensure controller is initialized before calling methods
            if (DeliverByReservationController.instance == null) return;

            // Handle successful delivery
            if ("success".equals(status)) {
                // Simulate vehicle delivery progress with the returned parking code
                DeliverByReservationController.instance.showSimulationProgressDeliver(data);
            } 
            // Handle failure cases
            else {
                String mssg;          // message to show
                boolean success = false; // always false for failure

                // Determine failure reason and corresponding message
                switch (data) {
                    case "invalid_code" -> mssg = "❌ Confirmation code is invalid.";
                    case "late_arrival" -> mssg = "⚠ You were late. Reservation was cancelled.";
                    case "already_inside" -> mssg = "🚗 You already entered.";
                    case "your reservation has been cancelled" -> mssg = "❌ Your reservation was already cancelled.";
                    case "too_early" -> mssg = "⏱️ You cannot enter before the reservation start time.";
                    default -> mssg = "❌ Unknown error occurred.";
                }

                // Show the result message on the screen via controller
                DeliverByReservationController.instance.showResult(mssg, success);
            }
        });
    }
    /**
     * Handles the server response that contains the full list of subscribers.
     *
     * <p>This method extracts subscriber entries from the response, loads the
     * {@code ViewSubscribers.fxml} screen, and displays the data in a table view
     * using {@link controllers.ViewSubscribersController}.</p>
     *
     * <p>The method:
     * <ul>
     *     <li>Parses the response into a list of subscriber records (CSV rows)</li>
     *     <li>Loads the appropriate FXML and controller</li>
     *     <li>Passes the data to the controller for display</li>
     *     <li>Closes the previous caller stage (Manager or Attendant)</li>
     *     <li>Opens a new window to show the subscribers table</li>
     * </ul>
     * </p>
     *
     * <p>All UI actions are performed on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
     *
     * @param response the full server response string, expected to start with
     *                 {@code "subscribers_list:"} followed by semicolon-separated subscriber rows (e.g., {@code "code,name,phone,email;..."})
     */
    private void handleSubscribersList(String response) {
        // Extract the part after the prefix and split it by ';' to get individual subscriber lines
        String[] rows = response.substring("subscribers_list:".length()).split(";");
        
        // Convert the array to an ArrayList for easier processing in the controller
        ArrayList<String> subscriberLines = new ArrayList<>(List.of(rows));

        // Run all UI updates on the JavaFX Application Thread
        Platform.runLater(() -> {
            try {
                // Load the FXML file for viewing subscribers
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/ViewSubscribers.fxml"));
                Parent root = loader.load();

                // Get the controller and pass the data to it
                ViewSubscribersController controller = loader.getController();
                controller.updateSubscribers(subscriberLines); // Update table with parsed list
                controller.setCalledFromManager(isCallerManagerForSubscribers); // Track who opened the view

                // Close the previous caller stage if it exists
                if (callerStage != null) {
                    callerStage.close();
                    callerStage = null;
                }

                // Create and display a new window with the subscriber table
                Stage stage = new Stage();
                stage.setTitle("\uD83D\uDCCB All Subscribers");
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                // Print stack trace if any error occurs during FXML loading
                e.printStackTrace();
            }
        });
    }

    /**
     * Handles the server response to a reservation request made by a subscriber.
     *
     * <p>This method extracts the reservation result from the response string and determines
     * whether it represents a success or a failure. In case of success, it retrieves the generated
     * reservation approval code. In case of failure, it keeps the provided error message.</p>
     *
     * <p>The result is then forwarded to the {@link controllers.ReservationController} via its
     * singleton instance, which updates the UI accordingly. All updates are dispatched on the
     * JavaFX Application Thread using {@code Platform.runLater()}.</p>
     *
     * @param response the full server response string, expected in the format:
     *                 {@code "reservation_response:success:<code>"} or
     *                 {@code "reservation_response:<error_message>"}
     */
    private void handleReservationResponse(String response) {
        // Remove the "reservation_response:" prefix to isolate the actual result content
        String result = response.substring("reservation_response:".length());

        // If the result starts with "success:", extract the approval code; otherwise keep the error message
        String code = result.startsWith("success:") ? result.substring("success:".length()) : result;

        // Determine the status based on the result prefix
        String status = result.startsWith("success:") ? "success" : "fail";

        // Execute the following on the JavaFX Application Thread to safely update UI
        Platform.runLater(() -> {
            // Forward the result to the ReservationController if it's already loaded
            if (ReservationController.instance != null) {
                ReservationController.instance.showReservationResult(status, code);
            }
        });
    }

    /**
     * Handles the server response after attempting to add a new subscriber.
     *
     * <p>This method is triggered when a message of the form
     * <code>"subscriber_added_response:..."</code> is received from the server.</p>
     *
     * <p>It extracts the actual result from the response, strips the <code>"fail:"</code> prefix
     * if present, and then forwards the normalized result to the active
     * {@link controllers.RegisterSubscriberController} instance using the JavaFX thread.</p>
     *
     * <p>This method ensures UI updates are performed on the JavaFX Application Thread using
     * {@link javafx.application.Platform#runLater(Runnable)}.</p>
     *
     * @param response the raw server message, expected to start with <code>"subscriber_added_response:"</code>
     */
    private void handleSubscriberAdded(String response) {
        // Remove the prefix
        String rawResult = response.substring("subscriber_added_response:".length());

        // Normalize result (remove "fail:" if present)
        String finalResult = rawResult.startsWith("fail:") ? rawResult.substring("fail:".length()) : rawResult;

        // Use inside Platform.runLater
        Platform.runLater(() -> {
            if (RegisterSubscriberController.instance != null) {
                RegisterSubscriberController.instance.handleRegistrationResponse(finalResult);
            }
        });
    }

     /**
      * Handles the server response regarding a vehicle retrieval attempt.
      *
      * <p>The method expects a response in the format:
      * {@code "retrieval_response:success:<spot_number>"} or
      * {@code "retrieval_response:fail:<error_code>"}.</p>
      *
      * <p>If the retrieval is successful, it triggers a visual simulation in
      * {@link controllers.RetrieveVehicleController} and, after a delay, displays
      * a confirmation alert showing the released spot number.</p>
      *
      * <p>If the retrieval fails, the method displays an error alert with a specific
      * message depending on the failure reason (e.g., {@code not_found}, {@code db_error}).</p>
      *
      * <p>All UI-related actions are executed on the JavaFX Application Thread using
      * {@code Platform.runLater()}, and the delay is handled via a background thread.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "retrieval_response:"}, followed by a status and additional data
      */
     private void handleRetrievalResponse(String response) {
         // Split the response into parts: prefix, status, and data
         String[] parts = response.split(":", 3);
         if (parts.length < 3) return; // Invalid format, exit early

         String status = parts[1]; // Either "success" or "fail"
         String data = parts[2];   // Additional info, like spot number or error code

         // If success and the controller instance exists, show simulation progress
         if ("success".equals(status) && RetrieveVehicleController.instance != null) {
             Platform.runLater(() -> RetrieveVehicleController.instance.showSimulationProgress());
         }

         // Start a background thread to simulate a delay before showing final alert
         new Thread(() -> {
             try {
                 Thread.sleep(5000); // Simulate a delay (e.g., vehicle being brought)
             } catch (InterruptedException e) {
                 e.printStackTrace();
             }

             // Return to JavaFX thread to show the alert
             Platform.runLater(() -> {
                 Alert alert = new Alert(Alert.AlertType.INFORMATION); // Default to information type
                 alert.setHeaderText("Vehicle Retrieval");

                 if ("success".equals(status)) {
                     // Show success message and spot released
                     alert.setContentText("✅ Vehicle retrieved successfully.\nSpot released: " + data);
                 } else {
                     // Determine error message based on failure reason
                     String message = switch (data) {
                         case "not_found" -> "❌ No matching delivery found.";
                         case "event_update_fail" -> "❌ Failed to update event in database.";
                         case "spot_update_fail" -> "❌ Failed to release the parking spot.";
                         case "db_error" -> "❌ A database error occurred.";
                         default -> "❌ Unknown error occurred.";
                     };
                     alert.setContentText(message);
                 }

                 // Show the result alert
                 alert.showAndWait();
             });
         }).start(); // Start the delay thread
     }

     /**
      * Handles the server response to a lost code request submitted by a subscriber.
      *
      * <p>This response typically indicates whether the request to recover a lost subscription code
      * or parking code was processed successfully by the server.</p>
      *
      * <p>The method extracts the result status from the response string (either {@code "success"}
      * or {@code "fail"}) and displays a corresponding alert dialog to the user.</p>
      *
      * <p>All UI operations are executed on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "lost_code_response:"} followed by the status keyword
      */
     private void handleLostCode(String response) {
         // Extract the result status from the response string
         String status = response.substring("lost_code_response:".length());

         // Switch to JavaFX application thread to update UI components
         Platform.runLater(() -> {
             // Determine the alert type based on the status
             Alert alert = new Alert(
                 status.equalsIgnoreCase("success") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR
             );

             // Set title of the alert window
             alert.setTitle("Lost Code Request");

             // Set header based on whether the request succeeded or failed
             alert.setHeaderText(status.equalsIgnoreCase("success") ? "Request Submitted" : "Request Failed");

             // Set detailed message to display in the alert dialog
             alert.setContentText(
                 status.equalsIgnoreCase("success")
                     ? "Your request has been received."
                     : "There was a problem processing your request."
             );

             // Show the alert dialog and wait for user to dismiss
             alert.showAndWait();
         });
     }

     /**
      * Handles the server's response to a parking time extension request.
      *
      * <p>This method interprets the result of a subscriber's attempt to extend a parking reservation.
      * It supports both success and various failure scenarios, each producing a corresponding
      * message in a JavaFX alert dialog.</p>
      *
      * <p>The possible server results include:
      * <ul>
      *     <li>{@code success} – the extension was successful</li>
      *     <li>{@code fail:not_approved} – reservation is not yet approved</li>
      *     <li>{@code fail:too_long} – requested extension exceeds 4-hour limit</li>
      *     <li>{@code fail:not_found} – reservation code does not exist</li>
      *     <li>{@code fail:not_in_parking} – vehicle is not currently parked</li>
      *     <li>{@code fail:no_events} – no active parking events found</li>
      * </ul>
      * </p>
      *
      * <p>The result is displayed via an {@link javafx.scene.control.Alert}, and all UI updates
      * are dispatched to the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "extend_parking_response:"} followed by the result keyword
      */
     private void handleExtendParking(String response) {
         // Extract only the result part after the known prefix
         String result = response.substring("extend_parking_response:".length());

         // Execute UI logic on the JavaFX Application Thread
         Platform.runLater(() -> {
             // Determine alert type based on success/failure
             Alert.AlertType type = result.equals("success") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR;
             String header, message;

             // Decide what header and message to show based on the server result
             switch (result) {
                 case "success" -> {
                     header = "✅ Extension Successful";
                     message = "Parking time extended successfully!";
                 }
                 case "fail:not_approved" -> {
                     header = "❌ Extension Denied";
                     message = "You can only extend an approved reservation.";
                 }
                 case "fail:too_long" -> {
                     header = "❌ Limit Reached";
                     message = "Total extension time cannot exceed 4 hours.";
                 }
                 case "fail:not_found" -> {
                     header = "❌ Reservation Not Found";
                     message = "The reservation code entered does not exist.";
                 }
                 case "fail:not_in_parking" -> {
                     header = "❌ Cannot Extend";
                     message = "The vehicle is not currently parked.";
                 }
                 case "fail:no_events" -> {
                     header = "❌ Cannot Extend";
                     message = "No parking events found for this reservation.";
                 }
                 default -> {
                     header = "❌ Extension Failed";
                     message = "An unknown error occurred.";
                 }
             }

             // Build and show the alert dialog with the chosen values
             Alert alert = new Alert(type);
             alert.setTitle("Extend Parking");
             alert.setHeaderText(header);
             alert.setContentText(message);
             alert.showAndWait();
         });
     }

     /**
      * Handles the server's response to a subscriber profile update request.
      *
      * <p>This method extracts the result message (e.g., {@code success} or an error code)
      * and forwards it to the {@link controllers.EditSubscriberController} singleton instance
      * for UI display.</p>
      *
      * <p>The result typically reflects whether the update (such as email or phone number)
      * was successfully applied or rejected due to validation or server issues.</p>
      *
      * <p>UI updates are performed on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "update_response:"} followed by the result message
      */
     private void handleUpdateSubscriber(String response) {
         // Extract only the result part of the response (after the prefix)
         String result = response.substring("update_response:".length());

         // If the EditSubscriberController is loaded and active
         if (EditSubscriberController.instance != null) {
             // Run UI-related logic on the JavaFX application thread
             Platform.runLater(() -> EditSubscriberController.instance.showUpdateResult(result));
         }
     }

     /**
      * Handles the server response for a terminal vehicle delivery request using a subscription code.
      *
      * <p>This method interprets the result of a delivery attempt initiated from a terminal device.
      * Based on the result, it shows a user-facing {@link javafx.scene.control.Alert} dialog with the appropriate message:</p>
      *
      * <ul>
      *     <li>If {@code success:<parking_code>}, the method displays the generated parking code.</li>
      *     <li>If {@code fail:no_spot}, it notifies the user that no parking spots are available.</li>
      *     <li>For all other errors, a generic error message is displayed.</li>
      * </ul>
      *
      * <p>All UI interactions are executed on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "terminal_deliver_response:"} followed by a status indicator
      */
     private void handleTerminalDelivery(String response) {
         // Remove the prefix and extract the actual result
         String result = response.substring("terminal_deliver_response:".length());

         // Run UI-related updates on the JavaFX Application Thread
         Platform.runLater(() -> {
             Alert alert;  // Alert to display feedback to the user

             // Successful delivery: extract parking code and show info alert
             if (result.startsWith("success:")) {
                 String parkingCode = result.substring("success:".length());
                 alert = new Alert(Alert.AlertType.INFORMATION);
                 alert.setTitle("\uD83D\uDE97 Delivery Successful"); // Car emoji in title
                 alert.setContentText("Your parking code: " + parkingCode);
             }

             // Failure: no available parking spots
             else if (result.equals("fail:no_spot")) {
                 alert = new Alert(Alert.AlertType.WARNING);
                 alert.setContentText("\u26A0\uFE0F No parking spot is currently available."); // Warning emoji
             }

             // Generic failure fallback for unknown cases
             else {
                 alert = new Alert(Alert.AlertType.ERROR);
                 alert.setContentText("\u274C Something went wrong during terminal delivery."); // Red cross emoji
             }

             // Show the alert to the user
             alert.showAndWait();
         });
     }

     /**
      * Handles the server response containing a subscriber's full parking history.
      *
      * <p>This method parses the received data (expected in CSV format per row) into a list of
      * {@link entities.ParkingHistory} objects, where each row represents a historical event
      * (e.g., reservation, delivery, extension, retrieval).</p>
      *
      * <p>Each record is expected to contain exactly three comma-separated values:
      * <ul>
      *     <li>Date/time of the event</li>
      *     <li>Event description (e.g., "Vehicle Delivered", "Extended by 30 mins")</li>
      *     <li>Event type (e.g., {@code reservation}, {@code extension}, {@code retrieval})</li>
      * </ul>
      * </p>
      *
      * <p>Once parsed, the result is forwarded to the {@link controllers.SubscriberHistoryController}
      * to populate the history TableView UI. All UI updates are dispatched via {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "parking_history_response:"} followed by semicolon-separated records
      */
     private void handleParkingHistory(String response) {
         // Extract the raw data string after the prefix
         String rawData = response.substring("parking_history_response:".length());

         // Each record is separated by semicolon
         String[] rows = rawData.split(";");

         // Create a list to store parsed ParkingHistory objects
         ArrayList<ParkingHistory> history = new ArrayList<>();

         // Loop over each row and parse it
         for (String row : rows) {
             // Each row has 3 fields: date, info, type
             String[] parts = row.split(",");

             // Only add valid entries with exactly 3 parts
             if (parts.length == 3) {
                 history.add(new ParkingHistory(parts[0], parts[1], parts[2]));
             }
         }

         // Update the UI table on the JavaFX thread
         Platform.runLater(() -> {
             // Check if the controller is ready
             if (SubscriberHistoryController.instance != null) {
                 // Load the parsed data into the table
                 SubscriberHistoryController.instance.setHistoryData(history);
             } else {
                 // Controller not initialized yet
                 System.out.println("⚠ History window not ready yet.");
             }
         });
     }

     /**
      * Handles the server response for the monthly parking time report.
      *
      * <p>This method extracts the textual content of the report from the response string
      * and forwards it to the {@link controllers.ManagerHomeController} to be displayed
      * in the manager's output area.</p>
      *
      * <p>The report includes summarized information such as total hours parked per subscriber
      * or per vehicle across the selected month. The display is triggered via
      * {@code managerHomeController.displayOutput(...)}, and the UI update is executed
      * on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "parking_time_report_response:"} followed by the formatted report content
      */
     private void handleParkingTimeReport(String response) {
         // Remove the prefix to get only the actual report content
         String report = response.substring("parking_time_report_response:".length());

         // Check if the manager's home controller is initialized
         if (managerHomeController != null) {
             // Ensure the UI update runs on the JavaFX Application Thread
             Platform.runLater(() -> managerHomeController.displayOutput(report));
         }
     }

     /**
      * Handles the server response for the Subscriber Status Report.
      * Extracts the report data and sends it to the Manager UI to be displayed.
      *
      * @param response The full response string from the server, expected to begin with "subscriber_status_report_response:"
      */
     private void handleSubscriberStatusReport(String response) {
         // Extract the actual report content by removing the response prefix
         String data = response.substring("subscriber_status_report_response:".length());

         // Ensure the UI update occurs on the JavaFX Application Thread
         Platform.runLater(() -> {
             // If the manager's home controller is available, display the report in the output area
             if (managerHomeController != null) {
                 managerHomeController.displayOutput(data);
             }
         });
     }

     /**
      * Handles the server response containing the current status of all parking spots.
      *
      * <p>The response data includes spot identifiers and their statuses (e.g., {@code available}, {@code occupied}),
      * formatted as {@code "spotId,status"} and separated by semicolons. Example:
      * {@code "1,available;2,occupied;3,available"}.</p>
      *
      * <p>This method adapts its display based on the user's role:
      * <ul>
      *     <li><b>Guest view</b>: populates a {@code TableView} using {@link controllers.GuestViewController}.</li>
      *     <li><b>Manager view</b>: formats the data into a textual report with visual symbols
      *         and displays it using {@link controllers.ManagerHomeController}.</li>
      * </ul>
      * </p>
      *
      * <p>All UI updates are safely executed on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "spot_data:"} followed by semicolon-separated entries in {@code "spotId,status"} format
      */
     private void handleSpotData(String response) {
         // Remove the "spot_data:" prefix and split the response into rows based on semicolon delimiter
         String[] rows = response.substring("spot_data:".length()).split(";");

         // Convert the array of rows into a list for easier iteration or display
         ArrayList<String> spotLines = new ArrayList<>(List.of(rows));

         // Ensure all UI updates are performed on the JavaFX Application Thread
         Platform.runLater(() -> {
        	 // Case 1: If the guest view is active, update the table with the spot data
               if (guestViewController != null) {
                   guestViewController.updateSpotTable(spotLines);
               }
        	// Build the report string
        	 StringBuilder output = new StringBuilder("📊 Spot Status:\n\n");
        	 for (String line : spotLines) {
        	     String[] parts = line.split(",");
        	     if (parts.length == 2) {
        	         String status = parts[1].equals("available") ? "🟢 Available" : "🔴 Occupied";
        	         output.append("Spot ").append(parts[0]).append(": ").append(status).append("\n");
        	     }
        	 }

        	 // Always try both references
        	 ManagerHomeController controller = (managerHomeController != null)
        	         ? managerHomeController
        	         : ManagerHomeController.instance;

        	 if (controller != null) {
        	     controller.displayOutput(output.toString());
        	 } else {
        	     System.out.println("⚠️ No active ManagerHomeController. Output:");
        	     System.out.println(output.toString());
        	 }

         });
            
             }
     /**
      * Handles the server response indicating whether a vehicle retrieval was recorded as late.
      *
      * <p>If the server returns {@code "late_exit_response:recorded"}, this method triggers a warning
      * alert dialog notifying the user that their car was retrieved late and that a penalty may apply.</p>
      *
      * <p>All UI operations are dispatched on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to be in the format
      *                 {@code "late_exit_response:recorded"} if the exit was late
      */
     private void handleLateExit(String response) {
         // Extract the actual result by removing the "late_exit_response:" prefix
         String result = response.substring("late_exit_response:".length());

         // Ensure UI operations are executed on the JavaFX Application Thread
         Platform.runLater(() -> {
             // If the server recorded the exit as late
             if (result.equals("recorded")) {
                 // Show a warning dialog to the user notifying them of the late exit
                 Alert alert = new Alert(Alert.AlertType.WARNING);
                 alert.setTitle("Late Exit");
                 alert.setHeaderText(null);
                 alert.setContentText("⚠ You were late retrieving your car. A late fee may apply.");
                 alert.showAndWait();
             }
         });
     }

     /**
      * Handles the server response after requesting to send the subscriber's parking code via email.
      *
      * <p>This method parses the result from the server and displays an appropriate
      * {@link javafx.scene.control.Alert} message to inform the user whether the code was
      * successfully sent or the request failed.</p>
      *
      * <p>Expected response format:
      * <ul>
      *     <li>{@code send_parking_code_email_response:success} — email sent successfully</li>
      *     <li>{@code send_parking_code_email_response:fail} — sending failed due to a backend error or invalid data</li>
      * </ul>
      * </p>
      *
      * <p>All UI updates are executed on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full response string from the server, expected to start with
      *                 {@code "send_parking_code_email_response:"} followed by the result keyword
      */
     private void handleSendParkingCodeEmail(String response) {
         // Extract the actual result by removing the prefix
         String result = response.substring("send_parking_code_email_response:".length());

         // Ensure UI updates are run on the JavaFX Application Thread
         Platform.runLater(() -> {
             // Determine alert type based on success or failure
             Alert alert = new Alert(
                 result.equals("success") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR
             );

             // Set the alert title
             alert.setTitle("Send Parking Code");

             // No header text needed
             alert.setHeaderText(null);

             // Set appropriate content message based on the result
             alert.setContentText(result.equals("success") ?
                 "📧 Parking code sent to your email!" :
                 "❌ Failed to send parking code."
             );

             // Show the alert dialog to the user
             alert.showAndWait();
         });
     }

     /**
      * Handles the server's response after a request to send a simulated (fake) SMS
      * containing the parking code to the subscriber.
      *
      * <p>This method is typically used in the terminal context as an alternative way to
      * remind the user of their current parking code.</p>
      *
      * <p>Expected server response format:
      * <ul>
      *     <li>{@code fake_sms_response:success:<parking_code>} — message was sent successfully</li>
      *     <li>{@code fake_sms_response:fail:<reason>} — failed due to invalid ownership or prior retrieval</li>
      * </ul>
      * </p>
      *
      * <p>The method shows an alert with a success message including the parking code,
      * or an error alert with an explanation for the failure.</p>
      *
      * <p>All UI interactions are dispatched on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * @param response the full server response string, expected to start with
      *                 {@code "fake_sms_response:"} followed by the status and message/code
      */
     private void handleFakeSMS(String response) {
         // Split the response string into parts using ":" delimiter
         // Expected format: fake_sms_response:status:message_or_code
         String[] parts = response.split(":", 3);

         // Run UI updates on the JavaFX Application Thread
         Platform.runLater(() -> {
             // Determine the alert type based on the status part (parts[1])
             Alert alert = new Alert(
                 parts[1].equals("success") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR
             );

             // Set title of the alert window
             alert.setTitle("Fake SMS");

             if (parts[1].equals("success")) {
                 // Success case: show the sent parking code
                 alert.setHeaderText(null); // no header
                 alert.setContentText("📱 Fake SMS sent!\nYour parking code is: " + parts[2]);
             } else {
                 // Failure case: general error message
                 alert.setContentText("❌ You do not own this code or you've already retrieved this reservation's parking code.");
             }

             // Display the alert
             alert.showAndWait();
         });
     }

     /**
      * Handles dynamic ArrayList-based messages received from the server.
      *
      * <p>This method is responsible for interpreting server responses that are sent
      * as {@code ArrayList<String>} objects, where each entry is a CSV-formatted row
      * representing structured data (e.g., reservations or parking events).</p>
      *
      * <p>The method determines the type of data based on the number of comma-separated
      * values in the first row of the list:</p>
      *
      * <ul>
      *     <li><b>7 columns</b>: Active Reservations — opens {@code ActiveReservations.fxml} and displays reservation details.</li>
      *     <li><b>9 columns</b>: Parking Events — opens {@code ParkingEvents.fxml} and displays delivery, retrieval, and extension logs.</li>
      * </ul>
      *
      * <p>Each case loads the appropriate FXML screen, passes the data to its controller,
      * and ensures UI updates run on the JavaFX Application Thread using {@code Platform.runLater()}.</p>
      *
      * <p>If a previous window (the one that triggered the request) is tracked via {@code callerStage},
      * it is closed automatically after the new screen is shown.</p>
      *
      * @param listMsg the message received from the server, expected to be a non-empty
      *                {@code ArrayList<String>} of CSV-formatted rows
      */
     @SuppressWarnings("unchecked")
     private void handleArrayListFromServer(ArrayList<?> listMsg) {
         // Debug print for received message
         System.out.println("Received ArrayList from server: " + listMsg);

         // Do nothing if the list is empty
         if (listMsg.isEmpty()) return;

         // Determine column count from the first row (assuming CSV format: "val1,val2,...")
         String firstRow = listMsg.get(0).toString();
         int columnCount = firstRow.split(",").length;

         // Handle case where the ArrayList contains 7-column rows → Active Reservations
         if (columnCount == 7) {

             // Prevent reopening if already open
             if (isActiveReservationsOpen) return;

             // Load the ActiveReservations.fxml screen on the JavaFX Application Thread
             Platform.runLater(() -> {
                 try {
                     // Load FXML and controller
                     FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/ActiveReservations.fxml"));
                     Parent root = loader.load();

                     // Get controller and pass data
                     ActiveReservationsController controller = loader.getController();
                     controller.updateTable((ArrayList<String>) listMsg);  // Fill the table
                     controller.setCalledFromManager(calledFromManagerForActiveReservations); // Set caller context

                     // Create and show new stage
                     Stage stage = new Stage();
                     stage.setTitle("Active Reservations");
                     stage.setScene(new Scene(root));

                     // When user closes this window, reset the open flag
                     stage.setOnCloseRequest(e -> setActiveReservationsOpen(false));
                     stage.show();

                     // Close the calling stage if defined (e.g., from Manager or Attendant)
                     if (callerStage != null) {
                         callerStage.close();
                         callerStage = null;
                     }

                     // Set flag to indicate this screen is currently open
                     isActiveReservationsOpen = true;

                 } catch (IOException e) {
                     e.printStackTrace();  // Log FXML load failure
                 }
             });
         }
      // Handle case where the ArrayList contains 9-column rows → Parking Events
         else if (columnCount == 9) {
             Platform.runLater(() -> {
                 try {
                     FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/ParkingEvents.fxml"));
                     Parent root = loader.load();

                     controllers.ParkingEventsController controller = loader.getController();
                     controller.updateTable((ArrayList<String>) listMsg);

                     Stage stage = new Stage();
                     stage.setTitle("📋 Parking Events Log");
                     stage.setScene(new Scene(root));
                     stage.show();

                     if (callerStage != null) {
                         callerStage.close();
                         callerStage = null;
                     }

                 } catch (IOException e) {
                     e.printStackTrace();
                 }
             });
         }

     }
     /**
      * Sends a structured message to the server over the OCSF (Object Client-Server Framework) connection.
      *
      * <p>This method is typically used to transmit client commands and data to the server
      * in the form of a {@code ArrayList<String>}, where each index represents a distinct parameter
      * in a predefined protocol. For example:</p>
      *
      * <pre>
      *     ["make_reservation", "1234", "2025-06-30 10:00:00", "120"]
      *     ["retrieve_vehicle", "PC123456", "1234"]
      * </pre>
      *
      * <p>If the message fails to send, an error is logged to the standard error stream.</p>
      *
      * @param msg the message to send to the server, represented as an {@code ArrayList<String>}
      *            following the system's protocol structure
      */
     public void sendMessageToServer(ArrayList<String> msg) {
         try {
             sendToServer(msg); // Send the message using OCSF framework method
         } catch (IOException e) {
             System.err.println("❌ Failed to send message to server.");
             e.printStackTrace(); // Print the error for debugging
         }
     }
     /**
      * Gracefully disconnects the client from the server.
      *
      * <p>This method first sends a {@code "logout"} command to the server to notify it
      * that the client is ending the session, and then closes the underlying socket connection
      * using the OCSF framework's {@code closeConnection()} method.</p>
      *
      * <p>This should be called when the user logs out or the client application is closing,
      * to ensure proper cleanup of network resources and to avoid leaving dangling connections
      * on the server side.</p>
      *
      * <p>If an {@link IOException} occurs during the process, an error message is printed
      * to the standard error stream.</p>
      */
     public void disconnectClientProperly() {
         try {
             sendToServer("logout");   // 🔌 Notify the server that the client is logging out
             closeConnection();        // 🔒 Properly close the socket connection
             System.out.println("🔌 Client disconnected properly.");
         } catch (IOException e) {
             System.err.println("❌ Error while disconnecting client.");
             e.printStackTrace(); // Log the error for debugging purposes
         }
     }
}