package server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;

/**
 * EchoServer is the main server class responsible for handling client connections and requests.
 * It extends AbstractServer and manages communication using the OCSF framework.
 *
 * Responsibilities include:
 * - Receiving and processing commands from clients.
 * - Delegating commands to appropriate handler methods.
 * - Managing auto-cleanup of outdated reservations.
 * - Scheduling periodic checks for late vehicle retrievals.
 */
public class EchoServer extends AbstractServer {
   
	/** Default port number the server listens on if no custom port is specified*/
    public static final int DEFAULT_PORT = 5555;
   
    /**
     * ReservationCleaner is a helper class responsible for periodically
     * canceling late reservations.
     * 
     * It runs a background thread that checks every 60 seconds and
     * calls DBHandler.cancelLateReservations().
     */
    private static class ReservationCleaner {
        /**
         * Starts the auto-cleanup background thread that cancels outdated reservations.
         */
        public static void startAutoCleanup() {
            // Create a task to run in a background thread
            Runnable task = () -> {
                while (true) {
                    try {
                        // Cancel any reservations that are considered late
                        DBHandler.cancelLateReservations();
                        // Wait for 60 seconds before checking again
                        Thread.sleep(60000);
                    } catch (InterruptedException e) {
                        // Thread was interrupted, exit the loop
                        break;
                    } catch (Exception ex) {
                        // Print any unexpected exception during cleanup
                        ex.printStackTrace();
                    }
                }
            };
            // Run the task as a daemon thread so it doesn't prevent JVM shutdown
            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        }
    }
    /**
     * Constructs a new EchoServer on the specified port.
     * Initializes periodic reservation cleanup and late retrieval checking.
     *
     * @param port the port number to listen on
     */
    public EchoServer(int port) {
        super(port);  // Initialize the AbstractServer with the given port

        // Start background thread that periodically cancels outdated reservations
        ReservationCleaner.startAutoCleanup();

        // Create a scheduler to periodically check for late vehicle retrievals
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        // Schedule a task to run every 1 minute that sends notifications for late deliveries
        scheduler.scheduleAtFixedRate(DBHandler::notifyLateDeliveriesFromParkingEvents, 0, 1, TimeUnit.MINUTES);

        // Log message indicating that the late-checking system has started
        System.out.println("Auto-check for late retrievals started...");
    }


    /**
     * Receives messages from clients and delegates them to specific handler methods.
     *
     * @param msg    the message received from the client
     * @param client the client connection that sent the message
     */
    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        // Automatically cancel outdated reservations upon any client interaction
    	DBHandler.cancelLateReservations();
        // Check if the message is an ArrayList (as expected for commands)
        if (msg instanceof ArrayList<?>) {
            @SuppressWarnings("unchecked")
			ArrayList<String> list = (ArrayList<String>) msg;
            // First element is the command name
            String command = list.get(0);
            try {
                // Handle command based on its type using enhanced switch-case
                switch (command) {
                    case "login_subscriber_home" -> handleSubscriberHomeLogin(list, client);// Login from home
                    case "login_subscriber_terminal" -> handleSubscriberTerminalLogin(list, client);// Terminal login by code
                    case "login_attendant" -> handleAttendantLogin(list, client);// Attendant login
                    case "login_manager" -> handleManagerLogin(list, client); // Manager login
                    case "add_subscriber" -> handleAddSubscriber(list, client);// Register new subscriber
                    case "make_reservation" -> handleMakeReservation(list, client);// Make new reservation
                    case "retrieve_vehicle" -> handleRetrieveVehicle(list, client);// Handle vehicle retrieval
                    case "forgot_code" -> handleForgotCode(list, client);// Forgot password/code request
                    case "extend_parking" -> handleExtendParking(list, client);// Request to extend reservation
                    case "get_available_spots" -> handleGetAvailableSpots(client);// Request for current parking spot availability
                    case "update_subscriber_details" -> handleUpdateSubscriberDetails(list, client);// Subscriber updates phone/email
                    case "get_parking_history" -> handleParkingHistory(list, client); // Fetch subscriber's activity history
                    case "check_late_exit" -> handleCheckLateExit(client);// Trigger late-exit check
                    case "get_active_reservations" -> handleActiveReservations(client);// Retrieve active reservations list
                    case "get_parking_time_report_for_month" -> handleParkingTimeReport(list, client);// Request parking time report
                    case "get_subscriber_usage_report_custom" -> handleSubscriberUsageReport(list, client);// Monthly subscriber usage report
                    case "deliver_by_confirmation" -> handleDeliverByConfirmation(list, client);// Terminal delivery using confirmation code
                    case "get_all_subscribers" -> handleGetAllSubscribers(client);// Fetch list of all subscribers
                    case "cancel_reservation" -> handleCancelReservation(list, client);// Cancel an existing reservation
                    case "deliver_with_duration" -> handleDeliverWithDuration(list, client);// Deliver with selected duration
                    case "send_parking_code_email" -> handleSendParkingCodeEmail(list, client);// Send parking code to email
                    case "send_fake_sms" -> handleSendFakeSms(list, client);// Simulate SMS message with parking code
                    case "login_subscriber_tag" -> handleLoginByTag(list, client);// Login via tag reader
                    case "logout" -> handleLogout(client); // Client requested logout
                    case "get_all_parking_events" -> handleGetAllParkingEvents(client);//Event Logging: Return all parking activity records (for Attendant view) 
                    default -> client.sendToClient("error:unknown_command");// Unrecognized command
                }
            } catch (Exception e) {
                // If any exception occurs, notify client and print the stack trace
                try {
                    client.sendToClient("error:server_exception");
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
                e.printStackTrace();
            }
        }
    }

    /**
     * Handles the server-side logic for the "get_all_parking_events" request.
     *
     * <p>This method queries all parking-related events from the database using
     * {@link DBHandler#getAllParkingEvents()}, then sends the results as an
     * {@code ArrayList<String>} back to the requesting client.</p>
     *
     * <p>The response is intended to be parsed by the client and displayed
     * in a TableView (e.g., in {@code ParkingEventsController}).</p>
     *
     * @param client the {@link ConnectionToClient} instance that made the request
     * @throws IOException if an I/O error occurs while sending the response
     */
    private void handleGetAllParkingEvents(ConnectionToClient client) throws IOException {
        ArrayList<String> events = DBHandler.getAllParkingEvents(); 
        client.sendToClient(events);
    }

    /**
     * Handles subscriber login when logging in from home using username and password.
     *
     * @param msg    the message from client (contains command, username, and password)
     * @param client the client connection to respond to
     * @throws IOException if sending response to client fails
     */
    private void handleSubscriberHomeLogin(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Extract the username and password from the message
        String username = msg.get(1);
        String password = msg.get(2);

        // Verify the credentials against the database
        boolean exists = DBHandler.verifySubscriberLogin(username, password);

        // If valid, fetch the subscriber code and send a success response
        if (exists) {
            int code = DBHandler.getSubscriberCode(username);
            client.sendToClient("login_response:success:" + code);
        } else {
            // Otherwise, notify client that login failed
            client.sendToClient("login_response:fail");
        }
    }

    /**
     * Handles subscriber login from a terminal using the subscriber code.
     *
     * @param msg    the message from client (contains command and subscriber code)
     * @param client the client connection to respond to
     * @throws IOException if sending response to client fails
     */
     private void handleSubscriberTerminalLogin(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Try to parse subscriber code, any invalid input is treated as failure
        int code;

        try {
            code = Integer.parseInt(msg.get(1));
        } catch (NumberFormatException e) {
            client.sendToClient("login_response:fail");
            return;
        }

        // Check if subscriber exists
        boolean exists = DBHandler.verifySubscriberCode(code);

        if (exists) {
            String name = DBHandler.getSubscriberUsernameByCode(code);
            client.sendToClient("login_response:success:" + code + ":" + name);
        } else {
            client.sendToClient("login_response:fail");
        }
    }   
     
    /**
     * Handles login for an attendant .
     * Verifies the username and password against the database.
     *
     * @param msg    the message received from client (expected: ["login_attendant", username, password])
     * @param client the connection to the client who sent the login request
     * @throws IOException if sending response to client fails
     */
    private void handleAttendantLogin(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Validate the attendant's credentials (username and password) using DBHandler
        boolean valid = DBHandler.verifyAttendantLogin(msg.get(1), msg.get(2));

        // Respond back to the client with success or failure
        client.sendToClient("attendant_login_response:" + (valid ? "success" : "fail"));
    }
    /**
     * Handles login for a manager.
     * Verifies the provided username and password using the database.
     *
     * @param msg    the message from client (expected: ["login_manager", username, password])
     * @param client the client connection attempting to log in
     * @throws IOException if an error occurs while sending a response to the client
     */
    private void handleManagerLogin(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Check if the provided manager credentials are valid
        boolean valid = DBHandler.verifyManagerLogin(msg.get(1), msg.get(2));

        // Send the login response back to the client: "success" if valid, "fail" otherwise
        client.sendToClient("manager_login_response:" + (valid ? "success" : "fail"));
    }

    /**
     * Handles a request to add a new subscriber.
     * The request includes subscriber details (username, password, phone, email),
     * and the server checks for duplicates before inserting.
     *
     * @param msg    the message from the client (expected: ["add_subscriber", username, password, phone, email])
     * @param client the client connection requesting to add a new subscriber
     * @throws IOException if there's an error while sending the response
     */
    private void handleAddSubscriber(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Call the database handler to add the subscriber, with uniqueness checks (username, phone, email)
        String result = DBHandler.addSubscriberWithCheck(msg.get(1), msg.get(2), msg.get(3), msg.get(4));

        // Send the result back to the client, wrapped with the response header
        // Result can be: "success", "duplicate_username", "duplicate_email", "duplicate_phone", etc.
        client.sendToClient("subscriber_added_response:" + result);
    }

    /**
     * Handles the reservation request from a subscriber.
     * The request includes subscriber code, selected datetime, and desired duration.
     * The method attempts to make a reservation and sends the result back to the client.
     *
     * @param msg    ArrayList containing the reservation command and its parameters
     *               Format: ["make_reservation", subscriberCode, datetime, durationInMinutes]
     * @param client the client connection making the request
     * @throws IOException if there's an error while sending the response
     */
    private void handleMakeReservation(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Parse subscriber code from the message
        int subCode = Integer.parseInt(msg.get(1));

        // Parse the desired reservation datetime (e.g., "2025-06-27 14:30:00")
        String date = msg.get(2);

        // Parse the reservation duration in minutes (between 15 and 240)
        int minutes = Integer.parseInt(msg.get(3));

        // Attempt to create the reservation in the database
        String code = DBHandler.makeReservation(subCode, date, minutes);

        // Send back the result:
        // If success → send confirmation code with "success" prefix
        // If failure → send the failure message directly
        client.sendToClient(code != null && !code.startsWith("fail")
            ? "reservation_response:success:" + code
            : "reservation_response:" + code);
    }

    /**
     * Handles a request from the client to retrieve a parked vehicle.
     * The client provides the parking code and subscriber code.
     * The method delegates the logic to DBHandler and returns the result.
     *
     * @param msg    ArrayList containing: ["retrieve_vehicle", parkingCode, subscriberCode]
     * @param client the client requesting the vehicle retrieval
     * @throws IOException if sending a response to the client fails
     */
    private void handleRetrieveVehicle(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Extract parking code from message (e.g., "PC123456")
        String parkingCode = msg.get(1);

        // Extract subscriber code and convert it to an integer
        int subscriberCode = Integer.parseInt(msg.get(2));

        // Call DBHandler to perform retrieval logic and return a result string
        // The result may be "success:<spotId>", or various failure reasons like "not_found"
        String result = DBHandler.handleVehicleRetrieval(parkingCode, subscriberCode);

        // Send the response back to the client with the retrieval result
        client.sendToClient("retrieval_response:" + result);
    }

    /**
     * Handles the "forgot code/password" request from the client.
     * Depending on entry type (home/terminal), it retrieves either password or subscriber code.
     * Sends a recovery email to the user and notifies the client of the result.
     *
     * @param msg    ArrayList containing: ["forgot_code", input, entryType (optional)]
     * @param client the client that sent the request
     * @throws IOException if communication with the client fails
     */
    private void handleForgotCode(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Extract the username or subscriber code input from client
        String input = msg.get(1);

        // Check if entry type ("home" or "terminal") is provided; default to "home"
        String entryType = msg.size() > 2 ? msg.get(2) : "home";

        try {
            // Get recovery info from DB based on entry type and input
            // For "home": returns "password;email"
            // For "terminal": returns "subscriber_code;email"
            String result = DBHandler.getRecoveryInfo(input, entryType);

            if (result != null) {
                // Split result into [value, email]
                String[] parts = result.split(";");
                String email = parts[1];

                // Compose email content based on entry type
                String body = entryType.equalsIgnoreCase("terminal")
                        ? "Your subscriber code is: " + parts[0]
                        : "Your password is: " + parts[0];

                // Attempt to send the recovery email
                boolean success = EmailSender.sendEmail(email, "BPARK Recovery", body);

                // Notify client of success/failure
                client.sendToClient("forgot_code_response:" + (success ? "success" : "fail"));
            } else {
                // No matching user found for the given input
                client.sendToClient("forgot_code_response:not_found");
            }
        } catch (Exception e) {
            // Handle any exceptions during the process and notify client
            e.printStackTrace();
            client.sendToClient("forgot_code_response:fail");
        }
    }

    /**
     * Handles a request to extend the parking duration of a reservation.
     * It verifies the subscriber using the provided password and attempts to extend the reservation.
     *
     * Expected input format:
     * ["extend_parking", parkingCode, durationInMinutes, subscriberPassword]
     *
     * @param msg    The list of message components from the client
     * @param client The client that sent the message
     * @throws IOException If sending the response to the client fails
     */
    private void handleExtendParking(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Extract the parking code from the message
        String code = msg.get(1);

        // Parse the requested extension duration in minutes
        int mins = Integer.parseInt(msg.get(2));

        // Lookup the subscriber code based on the password (used as identity confirmation)
        int subCode = DBHandler.getSubscriberCodeByPassword(msg.get(3));

        // If subscriber is valid, try to extend the reservation; otherwise return failure
        String result = (subCode != -1)
                ? DBHandler.extendReservation(code, subCode, mins)  // Attempt the extension
                : "fail:not_found";  // Invalid password or subscriber not found

        // Send the result back to the client with a proper response prefix
        client.sendToClient("extend_parking_response:" + result);
    }

    /**
     * Handles the request to retrieve the current status of all parking spots.
     * Sends the spot status data to the requesting client.
     *
     * Format of the response:
     * "spot_data:spotId1,status1;spotId2,status2;..."
     *
     * @param client The client requesting the spot availability data
     * @throws IOException If sending the data to the client fails
     */
    private void handleGetAvailableSpots(ConnectionToClient client) throws IOException {
        // Calls DBHandler to get the status of all parking spots,
        // then sends it to the client with the "spot_data:" prefix
        client.sendToClient("spot_data:" + DBHandler.getSpotStatus());
    }

    /**
     * Handles a request to update a subscriber's personal details (phone number and/or email).
     *
     * <p>Expected message format:</p>
     * <pre>
     * ["update_subscriber_details", subscriberCode, newPhone, newEmail]
     * </pre>
     *
     * <p>Delegates the update logic to {@code DBHandler.updateSubscriberDetails()} which handles
     * duplicate checks, empty fields, and unchanged values.</p>
     *
     * <p>Sends one of the following responses back to the client:</p>
     * <ul>
     *   <li>{@code "update_response:success"} – update completed successfully</li>
     *   <li>{@code "update_response:same_phone"} – phone number is the same as current</li>
     *   <li>{@code "update_response:same_email"} – email address is the same as current</li>
     *   <li>{@code "update_response:no_changes"} – no valid new values provided</li>
     *   <li>{@code "update_response:fail"} – update failed in database</li>
     *   <li>{@code "update_response:error"} – an SQL error occurred</li>
     * </ul>
     *
     * @param msg    the message from the client, containing subscriber code, phone, and email
     * @param client the client connection to send the response to
     * @throws IOException if sending the response fails
     */
    private void handleUpdateSubscriberDetails(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Attempts to update the subscriber's phone and email using DBHandler.
        // msg.get(1): subscriber code (as String), to be parsed to int
        // msg.get(2): new phone number
        // msg.get(3): new email address
    	String updateResult = DBHandler.updateSubscriberDetails(
    		    Integer.parseInt(msg.get(1)), msg.get(2), msg.get(3));
    		client.sendToClient(updateResult);
    }	


    /**
     * Handles a request to fetch the parking history of a specific subscriber.
     *
     * Expected message format:
     * ["get_parking_history", subscriberCode]
     *
     * The method fetches the parking history from the database using the subscriber code
     * and sends it back to the client as a response string.
     *
     * @param msg    The message received from the client (ArrayList<String>)
     * @param client The client that sent the request
     * @throws IOException If sending the response to the client fails
     */
    private void handleParkingHistory(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Parse the subscriber code from the message
        int subscriberCode = Integer.parseInt(msg.get(1));

        // Fetch parking history from the database
        String result = DBHandler.getParkingHistory(subscriberCode);

        // Send the parking history back to the client
        client.sendToClient("parking_history_response:" + result);
    }

    /**
     * Handles the request to manually trigger a check for late vehicle retrievals.
     *
     * This method forces the server to run the logic that identifies any deliveries
     * where the vehicle has not been retrieved on time and may require late fee processing.
     *
     * It sends a confirmation response back to the client once the check is done.
     *
     * @param client The client that sent the request
     * @throws IOException If sending the response to the client fails
     */
    private void handleCheckLateExit(ConnectionToClient client) throws IOException {
        // Trigger the logic that checks for late vehicle retrievals
        DBHandler.notifyLateDeliveriesFromParkingEvents();

        // Notify the client that the check has been completed
        client.sendToClient("late_exit_response:checked");
    }

    /**
     * Handles a request from the client to fetch all currently active reservations.
     *
     * This method retrieves a list of active reservations from the database via DBHandler,
     * and sends the result back to the requesting client.
     *
     * The response is expected to be formatted appropriately for the client's UI.
     *
     * @param client The client requesting the active reservations
     * @throws IOException If an error occurs while sending data to the client
     */
    private void handleActiveReservations(ConnectionToClient client) throws IOException {
        // Fetch active reservations from the database and send to the client
        client.sendToClient(DBHandler.getActiveReservations());
    }

    /**
     * Handles a request from the client to retrieve the monthly parking time report.
     *
     * The message is expected to contain the month and year parameters used to filter the report.
     * The report data is fetched using DBHandler and sent back to the client in a formatted string.
     *
     * @param msg    ArrayList containing the command name, month, and year
     * @param client The client requesting the report
     * @throws IOException If an error occurs while sending the report to the client
     */
    private void handleParkingTimeReport(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        String report = DBHandler.getMonthlyParkingTimeReport(
                Integer.parseInt(msg.get(1)), // month
                Integer.parseInt(msg.get(2))  // year
        );
        client.sendToClient("parking_time_report_response:" + report);
    }


    /**
     * Handles a request from the client to generate a subscriber usage report for a specific month and year.
     *
     * Expects the message to contain:
     * - msg.get(1): the month (as an integer)
     * - msg.get(2): the year (as an integer)
     *
     * Calls the DBHandler to fetch the report data and sends it back to the client with a response prefix.
     *
     * @param msg    ArrayList containing the command and parameters
     * @param client The client requesting the report
     * @throws IOException If sending the report to the client fails
     */
    private void handleSubscriberUsageReport(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        String report = DBHandler.getSubscriberStatusReport(
                Integer.parseInt(msg.get(1)),  // Month
                Integer.parseInt(msg.get(2))   // Year
        );
        client.sendToClient("subscriber_status_report_response:" + report);
    }

    /**
     * Handles the delivery of a vehicle using a reservation confirmation code.
     *
     * Expects the message to contain:
     * - msg.get(1): the reservation confirmation code.
     *
     * Delegates the operation to DBHandler.deliverByConfirmationCode(...) and sends the result
     * back to the client prefixed with "confirmation_deliver_response:".
     *
     * @param msg    the message from the client, containing the confirmation code
     * @param client the client requesting to deliver the vehicle
     * @throws IOException if an error occurs while sending the response
     */
    private void handleDeliverByConfirmation(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        String result = DBHandler.deliverByConfirmationCode(msg.get(1));
        client.sendToClient("confirmation_deliver_response:" + result);
    }
    /**
     * Handles the request to fetch all subscribers from the database.
     *
     * Retrieves the list of subscribers from the DBHandler, joins them into a single
     * semicolon-separated string, and sends the result back to the client prefixed with
     * "subscribers_list:".
     *
     * @param client the client requesting the subscriber list
     * @throws IOException if an error occurs while sending the response
     */
    private void handleGetAllSubscribers(ConnectionToClient client) throws IOException {
        client.sendToClient("subscribers_list:" + String.join(";", DBHandler.getAllSubscribers()));
    }
    /**
     * Handles a request from the client to cancel a reservation by its approval code.
     *
     * Delegates the cancellation logic to DBHandler by calling cancelReservationByCode().
     * Then sends back a response to the client indicating whether the cancellation succeeded or failed.
     *
     * @param msg    the message received from the client, where msg.get(1) is the approval code
     * @param client the client that sent the request
     * @throws IOException if an error occurs while sending the response
     */
    private void handleCancelReservation(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        boolean success = DBHandler.cancelReservationByCode(msg.get(1));
        client.sendToClient("cancel_reservation_response:" + (success ? "success" : "fail"));
    }
    /**
     * Handles vehicle delivery with a specific duration request.
     *
     * Expects the subscriber code and duration (in minutes) from the client message.
     * Calls DBHandler.deliverWithDuration() with the subscriber code and duration.
     * The remaining parameters are passed as empty strings (placeholders for optional fields).
     *
     * Sends the delivery result back to the client with a "deliver_duration_response" prefix.
     *
     * @param msg    the client message, where:
     *               msg.get(1) = subscriber code (int),
     *               msg.get(2) = duration in minutes (int)
     * @param client the connection to the client
     * @throws IOException if sending the response to the client fails
     */
    private void handleDeliverWithDuration(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        String result = DBHandler.deliverWithDuration(
                Integer.parseInt(msg.get(1)),  // Subscriber code
                Integer.parseInt(msg.get(2)),  // Duration in minutes
                "", "", ""                     // Empty placeholders for future optional parameters
        );
        client.sendToClient("deliver_duration_response:" + result);
    }
    /**
     * Handles a request to send the current parking code to the subscriber's email.
     *
     * Retrieves the subscriber's email and active parking code using their subscriber code.
     * If both are available, sends the code via email and informs the client of the result.
     *
     * Message format:
     *   msg.get(1) = subscriberCode (int)
     *
     * Server Response to Client:
     *   - "send_parking_code_email_response:success" if the email was sent successfully
     *   - "send_parking_code_email_response:fail" if there was an error or data was not found
     *
     * @param msg    the message from the client (expected to contain subscriber code)
     * @param client the client connection to send the response to
     * @throws IOException if communication with the client fails
     */
    private void handleSendParkingCodeEmail(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Get email and parking code (if subscriber is currently parked)
        String[] result = DBHandler.getEmailAndParkingCodeIfInParking(Integer.parseInt(msg.get(1)));

        if (result != null) {
            // Send email with parking code
            boolean sent = EmailSender.sendEmail(
                    result[0], // recipient email
                    "Your BPARK Parking Code", // email subject
                    "Hello,\n\nYour current parking code is: " + result[1] + "\n\nThanks for using BPARK." // email body
            );
            // Notify client of success/failure
            client.sendToClient("send_parking_code_email_response:" + (sent ? "success" : "fail"));
        } else {
            // No active parking or email info found
            client.sendToClient("send_parking_code_email_response:fail");
        }
    }
    /**
     * Handles a request to simulate sending an SMS containing the parking code.
     *
     * This is a mock/simulated feature for demonstration purposes only.
     * It checks if the subscriber is currently in delivery (parked),
     * and if so, returns the parking code to the client as if it was sent via SMS.
     *
     * Message format:
     *   msg.get(1) = subscriberCode (int)
     *
     * Server Response to Client:
     *   - "fake_sms_response:success:{parkingCode}" if the subscriber is currently parked
     *   - "fake_sms_response:fail" if the subscriber is not in delivery or no data was found
     *
     * @param msg    the message from the client (subscriber code)
     * @param client the client to respond to
     * @throws IOException if communication with the client fails
     */
    private void handleSendFakeSms(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Retrieve parking code if subscriber has an active delivery session
        String[] result = DBHandler.getParkingCodeIfInDelivery(Integer.parseInt(msg.get(1)));

        if (result != null) {
            @SuppressWarnings("unused")
            String phone = DBHandler.getPhoneOfSubscriber(Integer.parseInt(msg.get(1))); // (Optional use)
            
            // Send success response with the fake parking code
            client.sendToClient("fake_sms_response:success:" + result[0]);
        } else {
            // No delivery found — send failure response
            client.sendToClient("fake_sms_response:fail");
        }
    }
    /**
     * Handles login for a subscriber using a Tag ID (e.g., RFID card).
     *
     * Message format:
     *   msg.get(1) = tagID (String)
     *
     * Server queries the database to find the subscriber associated with this tag ID.
     * If a valid subscriber is found, the server responds with the subscriber code.
     * Otherwise, it returns a failure response.
     *
     * Server Response to Client:
     *   - "login_response:success:{subscriberCode}" if tag is recognized
     *   - "login_response:fail" if tag is invalid or not linked to any subscriber
     *
     * @param msg    the message from the client (containing the tag ID)
     * @param client the client who sent the login request
     * @throws IOException if communication with the client fails
     */
    private void handleLoginByTag(ArrayList<String> msg, ConnectionToClient client) throws IOException {
        // Look up the subscriber code using the tag ID from the message
        int code = DBHandler.getSubscriberCodeByTagID(msg.get(1));

        // Respond with success if code is valid, otherwise respond with failure
        client.sendToClient(code != -1 ? "login_response:success:" + code : "login_response:fail");
    }
    /**
     * Handles a logout request from a connected client.
     *
     * This method logs the client's address (if available), then closes the connection
     * to disconnect the client from the server.
     *
     * @param client the client who sent the logout request
     * @throws IOException if an error occurs while closing the connection
     */
    private void handleLogout(ConnectionToClient client) throws IOException {
        // Log the logout request along with the client's IP address (or 'unknown' if unavailable)
        System.out.println("Client requested logout: " +
                (client.getInetAddress() != null ? client.getInetAddress() : "unknown"));

        // Close the client's connection to the server
        client.close();
    }
    /**
     * Called automatically when a new client successfully connects to the server.
     *
     * @param client the newly connected client
     */
    @Override
    protected void clientConnected(ConnectionToClient client) {
        // Compose a message with the client's IP address
        String msg = "Client connected: " + client.getInetAddress();

        // Print the message to the server console
        System.out.println(msg);

        // If the GUI controller is available, display the client info in the GUI
        if (guiserver.ServerUIController.instance != null) {
            guiserver.ServerUIController.instance.showClientInfo(msg);
        }
    }

    /**
     * Called automatically when a client disconnects from the server.
     *
     * @param client the client that has disconnected
     */
    @Override
    protected void clientDisconnected(ConnectionToClient client) {
        String address;
        try {
            // Try to get the IP address of the disconnected client
            address = (client != null && client.getInetAddress() != null)
                    ? client.getInetAddress().toString()
                    : "";
        } catch (Exception e) {
            // Fallback in case of error retrieving IP
            address = "";
        }

        // Log the disconnection message
        String msg = "Client disconnected " + address;
        System.out.println(msg);

        // If the server UI is available, update its log and clear client info
        if (guiserver.ServerUIController.instance != null) {
            guiserver.ServerUIController.instance.appendToLog(msg);
            guiserver.ServerUIController.instance.clearClientInfo();
        }
    }
}