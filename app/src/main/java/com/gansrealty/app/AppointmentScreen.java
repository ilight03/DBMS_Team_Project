package com.gansrealty.app;

import com.gansrealty.dao.AppointmentDao;
import com.gansrealty.dao.ClientDao;
import com.gansrealty.dao.ListingDao;
import com.gansrealty.model.Appointment;
import com.gansrealty.model.Client;
import com.gansrealty.model.Listing;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AppointmentScreen extends VBox {
    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final ClientDao clientDao = new ClientDao();
    private final ListingDao listingDao = new ListingDao();
    private final TableView<Appointment> appointmentTable = new TableView<>();
    private final ComboBox<Client> clientCombo = new ComboBox<>();
    private final ComboBox<Listing> listingCombo = new ComboBox<>();
    private final DatePicker apptDatePicker = new DatePicker(LocalDate.now());
    private final TextField startTimeField = new TextField();
    private final TextField endTimeField = new TextField();
    private final Label statusLabel = new Label();

    public AppointmentScreen() {
        setSpacing(10);
        setPadding(new Insets(12));
        getStyleClass().add("screen");
        statusLabel.getStyleClass().add("status-message");
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);
        configureTable();
        configureChoices();
        getChildren().addAll(appointmentTable, createForm(), createButtons(), statusLabel);
        VBox.setVgrow(appointmentTable, Priority.ALWAYS);

        try {
            refreshChoices();
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void configureTable() {
        TableColumn<Appointment, Integer> idColumn = new TableColumn<>("AppointmentID");
        idColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().appointmentId()));

        TableColumn<Appointment, Integer> clientColumn = new TableColumn<>("ClientID");
        clientColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().clientId()));

        TableColumn<Appointment, Integer> listingColumn = new TableColumn<>("ListingID");
        listingColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().listingId()));

        TableColumn<Appointment, LocalDate> dateColumn = new TableColumn<>("ApptDate");
        dateColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().apptDate()));

        TableColumn<Appointment, LocalTime> startColumn = new TableColumn<>("StartTime");
        startColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().startTime()));

        TableColumn<Appointment, LocalTime> endColumn = new TableColumn<>("EndTime");
        endColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().endTime()));

        appointmentTable.getColumns().add(idColumn);
        appointmentTable.getColumns().add(clientColumn);
        appointmentTable.getColumns().add(listingColumn);
        appointmentTable.getColumns().add(dateColumn);
        appointmentTable.getColumns().add(startColumn);
        appointmentTable.getColumns().add(endColumn);
        appointmentTable.setPlaceholder(new Label("No appointments found."));
    }

    private void configureChoices() {
        clientCombo.setPromptText("Select a client");
        clientCombo.setCellFactory(list -> createClientCell());
        clientCombo.setButtonCell(createClientCell());

        listingCombo.setPromptText("Select a listing");
        listingCombo.setCellFactory(list -> createListingCell());
        listingCombo.setButtonCell(createListingCell());

        startTimeField.setPromptText("HH:mm");
        endTimeField.setPromptText("HH:mm");
    }

    private ListCell<Client> createClientCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                setText(empty || client == null
                    ? null
                    : client.clientId() + " - " + client.name());
            }
        };
    }

    private ListCell<Listing> createListingCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Listing listing, boolean empty) {
                super.updateItem(listing, empty);
                setText(empty || listing == null
                    ? null
                    : "Listing " + listing.listingId()
                        + " - " + listing.askingPrice().toPlainString()
                        + " - " + listing.listingStatus());
            }
        };
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        form.add(new Label("Client:"), 0, 0);
        form.add(clientCombo, 1, 0);
        form.add(new Label("Listing:"), 2, 0);
        form.add(listingCombo, 3, 0);
        form.add(new Label("ApptDate:"), 0, 1);
        form.add(apptDatePicker, 1, 1);
        form.add(new Label("StartTime:"), 2, 1);
        form.add(startTimeField, 3, 1);
        form.add(new Label("EndTime:"), 4, 1);
        form.add(endTimeField, 5, 1);

        GridPane.setHgrow(clientCombo, Priority.ALWAYS);
        GridPane.setHgrow(listingCombo, Priority.ALWAYS);
        clientCombo.setMaxWidth(Double.MAX_VALUE);
        listingCombo.setMaxWidth(Double.MAX_VALUE);
        startTimeField.setMaxWidth(Double.MAX_VALUE);
        endTimeField.setMaxWidth(Double.MAX_VALUE);
        return form;
    }

    private HBox createButtons() {
        Button addButton = new Button("Add Appointment");
        addButton.setOnAction(event -> addAppointment());
        return new HBox(8, addButton);
    }

    private void addAppointment() {
        try {
            Client client = clientCombo.getValue();
            if (client == null) {
                throw new IllegalArgumentException("Select a client.");
            }

            Listing listing = listingCombo.getValue();
            if (listing == null) {
                throw new IllegalArgumentException("Select a listing.");
            }

            LocalDate apptDate = apptDatePicker.getValue();
            if (apptDate == null) {
                throw new IllegalArgumentException("Select an appointment date.");
            }

            LocalTime startTime = LocalTime.parse(startTimeField.getText().trim());
            LocalTime endTime = LocalTime.parse(endTimeField.getText().trim());
            if (!endTime.isAfter(startTime)) {
                throw new IllegalArgumentException("EndTime must be later than StartTime.");
            }

            Appointment appointment = new Appointment(
                0,
                client.clientId(),
                listing.listingId(),
                apptDate,
                startTime,
                endTime);
            // The database trigger finds the agent through ListingID and rejects overlapping times.
            int appointmentId = appointmentDao.insert(appointment);
            refreshTable();
            showInfo("Appointment added successfully (ID " + appointmentId + ").");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void refreshChoices() throws SQLException {
        List<Client> clients = clientDao.findAll();
        List<Listing> listings = listingDao.findAll();
        clientCombo.setItems(FXCollections.observableArrayList(clients));
        listingCombo.setItems(FXCollections.observableArrayList(listings));
    }

    private void refreshTable() throws SQLException {
        List<Appointment> appointments = appointmentDao.findAll();
        appointmentTable.setItems(FXCollections.observableArrayList(appointments));
    }

    private void showInfo(String message) {
        statusLabel.setText(message);
        statusLabel.setManaged(true);
        statusLabel.setVisible(true);
    }

    private void showError(Exception ex) {
        statusLabel.setText("");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gans Realty");
        alert.setHeaderText("Unable to complete the operation");
        String message = ex.getMessage();
        alert.setContentText(message == null || message.isBlank() ? ex.toString() : message);
        alert.showAndWait();
    }
}
