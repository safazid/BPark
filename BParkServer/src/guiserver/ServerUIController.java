package guiserver;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import server.EchoServer;
/**
 * GUI Controller for the server interface in the BPARK system.
 * <p>
 * Provides controls for starting/stopping the server, viewing logs,
 * and displaying connected client information in real-time.
 * </p>
 *
 * <p>This controller interacts with {@link server.EchoServer} to manage
 * server lifecycle and client connections.</p>
 */
public class ServerUIController {

    // === UI Components from FXML ===
    @FXML private TextField txtPort;           /** Input field for server port*/
    @FXML private Button btnStart;             /** Button to start the server*/
    @FXML private Button btnStop;              /** Button to stop the server*/
    @FXML private Label lblStatus;             /** Label showing server status*/
    @FXML private TextArea txtLog;             /** Text area for server logs*/
    @FXML private TextArea txtClientInfo;      /** Text area showing connected clients info*/

    private EchoServer server;                 /** Instance of the server*/
    public static ServerUIController instance; /** Static instance for global access*/

    /**
     * Constructs a new instance of the controller and sets the singleton reference.
     */
    public ServerUIController() {
        instance = this;
    }

    /**
     * Initializes the controller after the FXML is loaded.
     * Sets the controller instance and logs the UI readiness.
     */
    @FXML
    private void initialize() {
        instance = this; // Set instance again for safety
        appendToLog("Server UI Ready"); // Initial log message
    }

    /**
     * Starts the EchoServer using the port number from the input field.
     * Updates the server status and logs the result.
     */
    @FXML
    public void startServer() {
        try {
            int port = Integer.parseInt(txtPort.getText()); // Get port number from input
            server = new EchoServer(port);                  // Create new EchoServer
            server.listen();                                // Start listening for clients
            lblStatus.setText("Server running on port " + port); // Update status label
            appendToLog("Server started on port " + port);       // Log message
        } catch (Exception e) {
            lblStatus.setText("Error: " + e.getMessage());       // Display error in UI
            appendToLog("Failed to start server: " + e.getMessage()); // Log error
        }
    }

    /**
     * Stops the EchoServer if running, and logs the shutdown status.
     */
    @FXML
    public void stopServer() {
        try {
            if (server != null) {
                server.close();                             // Stop the server
                lblStatus.setText("Server stopped");        // Update status label
                appendToLog("Server stopped.");             // Log shutdown
            }
        } catch (Exception e) {
            lblStatus.setText("Error stopping server: " + e.getMessage()); // Display error
            appendToLog("Error stopping server: " + e.getMessage());       // Log error
        }
    }

    /**
     * Displays connected client information in the client info text area.
     *
     * @param info the information of the connected client
     */
    public void showClientInfo(String info) {
        Platform.runLater(() -> {
            txtClientInfo.appendText(info + "\n");      // Add client info to text area
            appendToLog("Client: " + info);             // Log connection
        });
    }

    /**
     * Clears the text area that displays client connection details.
     */
    public void clearClientInfo() {
        Platform.runLater(() -> {
            if (txtClientInfo != null) {
                txtClientInfo.clear();                  // Clear connected clients text area
            }
        });
    }

    /**
     * Appends a message to the server log text area.
     *
     * @param msg the message to be appended
     */
    public void appendToLog(String msg) {
        Platform.runLater(() -> txtLog.appendText(msg + "\n")); // Add log entry
    }
}
