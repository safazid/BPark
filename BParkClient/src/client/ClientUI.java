package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX client application class for BPARK.
 * Loads the login screen and handles graceful client disconnection on exit.
 */
public class ClientUI extends Application {

	/** 
	 * The main ChatClient instance that handles communication with the BPARK server. 
	 * Initialized once in the main method and used globally. 
	 */
	public static ChatClient chat;

	/** 
	 * Stores the currently logged-in subscriber’s code (used for request routing).
	 * Default value is -1 if not logged in.
	 */
	public static int subscriberCode = -1;

	/**
	 * Temporarily stores the subscriber’s password during login flow (used for validations).
	 * Should not be stored beyond login session.
	 */
	public static String loginPassword = null;

	/**
	 * Initializes and displays the BPARK login window.
	 *
	 * <p>This method loads the Login.fxml file and attaches it to the primary stage.
	 * It also registers a shutdown hook to disconnect the client gracefully when
	 * the window is closed (by sending "logout" to the server).</p>
	 *
	 * @param primaryStage the main JavaFX stage for the application
	 */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the login screen from FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/Login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setTitle("BPARK Login");
            primaryStage.setScene(scene);

            // Handle window close event to disconnect gracefully
            primaryStage.setOnCloseRequest(event -> {
                try {
                    if (chat != null && chat.isConnected()) {
                        chat.sendToServer("logout");     // Inform server about logout
                        chat.closeConnection();          // Close socket connection
                        System.out.println("🔌 App closed – client disconnected and logged out.");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            primaryStage.show(); // Display the login window

        } catch (Exception e) {
            e.printStackTrace(); // Print any initialization error
        }
    }

    /**
     * Entry point for the BPARK client application.
     *
     * <p>This method initializes the {@link ChatClient} connection to the server
     * before launching the JavaFX graphical interface.</p>
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Initialize the client connection before launching GUI
        chat = new ChatClient("localhost", 5555);
        launch(args); // Start JavaFX application
    }
}
