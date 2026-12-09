package controllers;

import entities.ParkingEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Controller class for displaying all parking-related events in the BPARK system.
 *
 * <p>This controller is responsible for managing the {@code ParkingEvents.fxml} screen,
 * which displays a table containing historical events such as deliveries, retrievals,
 * extensions, and late exits.</p>
 *
 * <p>Each row in the table represents a single {@link entities.ParkingEvent}, and the data
 * is populated dynamically via the {@link #updateTable(List)} method using server-provided data.</p>
 *
 * <p>The controller supports navigation back to the Attendant Home screen using the Back button.</p>
 *
 * <p>This controller is used by both Attendants and Managers (if needed) to review
 * a chronological log of all parking activity.</p>
 *
 */
public class ParkingEventsController {
    // === UI Components ===

    /** The table view that holds all parking events. */
    @FXML private TableView<ParkingEvent> eventTable;
    
    /** Table column for event ID. */
    @FXML private TableColumn<ParkingEvent, Integer> colEventId;
    
    /** Table column for parking code. */
    @FXML private TableColumn<ParkingEvent, String> colCode;
    
    /** Table column for subscriber code. */
    @FXML private TableColumn<ParkingEvent, Integer> colSub;
    
    /** Table column for parking spot ID. */
    @FXML private TableColumn<ParkingEvent, Integer> colSpot;
    
    /** Table column for event type (e.g., delivery, retrieval). */
    @FXML private TableColumn<ParkingEvent, String> colType;
    
    /** Table column for start time of the event. */
    @FXML private TableColumn<ParkingEvent, String> colStart;
    
    /** Table column for end time of the event (can be null). */
    @FXML private TableColumn<ParkingEvent, String> colEnd;
    
    /** Table column for the timestamp when the event was recorded. */
    @FXML private TableColumn<ParkingEvent, String> colEvent;
    
    /** Table column for any additional notes. */
    @FXML private TableColumn<ParkingEvent, String> colNotes;

    /**
     * Initializes the table columns by binding them to the corresponding
     * properties in the {@link ParkingEvent} entity.
     *
     * <p>This method is automatically called when the FXML is loaded.</p>
     */
    @FXML
    public void initialize() {
        colEventId.setCellValueFactory(new PropertyValueFactory<>("eventId"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("parkingCode"));
        colSub.setCellValueFactory(new PropertyValueFactory<>("subscriberCode"));
        colSpot.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getSpotId()).asObject());
        colType.setCellValueFactory(new PropertyValueFactory<>("eventType"));
        colStart.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getEventTime().toString()
        ));
        colEnd.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getEndTime() != null ? data.getValue().getEndTime().toString() : "N/A"
        ));
        colEvent.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getEventTime().toString()
        ));
        colNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));
    }

    /**
     * Populates the event table with a list of raw CSV strings received from the server.
     *
     * <p>Each string is expected to contain 9 comma-separated values in the following order:
     * <ul>
     *     <li>event_id</li>
     *     <li>parking_code</li>
     *     <li>subscriber_code</li>
     *     <li>spot_id</li>
     *     <li>event_type</li>
     *     <li>start_time</li>
     *     <li>end_time</li>
     *     <li>event_time</li>
     *     <li>notes</li>
     * </ul>
     * 
     *
     * @param rawEvents a list of raw strings, each representing a parking event
     */
    public void updateTable(List<String> rawEvents) {
        ObservableList<ParkingEvent> list = FXCollections.observableArrayList();

        for (String row : rawEvents) {
            String[] parts = row.split(",", -1); // -1 to preserve empty values
            ParkingEvent e = new ParkingEvent(
                Integer.parseInt(parts[0]),
                parts[1],
                Integer.parseInt(parts[2]),
                parts[4],
                Timestamp.valueOf(parts[7]), // eventTime
                parts[6].equals("null") ? null : Timestamp.valueOf(parts[6]), // endTime
                parts.length > 8 ? parts[8] : "" // notes
            );
           e.setSpotId(Integer.parseInt(parts[3])); // optional
            list.add(e);
        }
        eventTable.setItems(list);
    }
    
    /**
     * Navigates back to the Attendant Home screen when the "Back" button is clicked.
     *
     * <p>This method closes the current stage and loads {@code AttendantHome.fxml} in a new window.</p>
     *
     * @param event the action event triggered by clicking the "Back" button
     */
    @FXML
    private void handleBack(javafx.event.ActionEvent event) {
    	try {  
        Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        currentStage.close();
        // Load and show the correct home screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/controllers/AttendantHome.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("BPARK Home");
        stage.setScene(new Scene(root));
        stage.show();
    } catch (IOException e) {
        e.printStackTrace();
        }
    }
  
}