package server;

import guiserver.ServerUIController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * Launches the JavaFX-based BPARK Server GUI.
 */
public class ServerLauncher extends Application {

	/**
	 * This method is automatically invoked when the JavaFX application starts.
	 * It loads the server GUI from the corresponding FXML file and initializes the controller.
	 *
	 * @param stage the primary window (stage) of the JavaFX application
	 */
    @Override
    public void start(Stage stage) {
        try {
            // Load the Server UI from the FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/guiserver/ServerUI.fxml"));
            Parent root = loader.load();

            // Get the controller and store it as a global instance
            ServerUIController controller = loader.getController();
            ServerUIController.instance = controller;

            // Setup the stage (window) and show it
            stage.setTitle("BPARK Server");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            // Log any errors during loading or initialization
            System.out.println("Failed to launch Server UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Main method – the entry point of the JavaFX application.
     * <p>
     * It invokes {@code launch(args)} which initializes and starts the JavaFX lifecycle.
     * </p>
     *
     * @param args command-line arguments passed to the application (not used in this case)
     */
    public static void main(String[] args) {
        launch(args); // Start the JavaFX application
    }
}
