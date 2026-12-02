package com.gansrealty.app;

import com.gansrealty.dao.ClientDao;
import com.gansrealty.model.Client;
import java.sql.SQLException;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ClientScreen extends VBox {
    private final ClientDao clientDao = new ClientDao();
    private final TableView<Client> clientTable = new TableView<>();
    private final TextField searchField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField homeNoField = new TextField();
    private final TextField cellNoField = new TextField();
    private final TextField emailField = new TextField();
    private final Label statusLabel = new Label();
    private Client selectedClient;

    public ClientScreen() {
        setSpacing(10);
        setPadding(new Insets(12));
        getStyleClass().add("screen");
        statusLabel.getStyleClass().add("status-message");
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);
        configureTable();
        getChildren().addAll(createSearchBar(), clientTable, createForm(), createButtons(), statusLabel);
        VBox.setVgrow(clientTable, Priority.ALWAYS);
        // Remember the selected row so Update and Delete use the right ClientID.
        clientTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldClient, newClient) -> {
                selectedClient = newClient;
                if (newClient != null) {
                    fillForm(newClient);
                }
            });
        searchField.setOnAction(event -> searchClients());

        try {
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void configureTable() {
        TableColumn<Client, Integer> idColumn = new TableColumn<>("ClientID");
        idColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().clientId()));

        TableColumn<Client, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().name()));

        TableColumn<Client, String> homeNoColumn = new TableColumn<>("HomeNo");
        homeNoColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().homeNo()));

        TableColumn<Client, String> cellNoColumn = new TableColumn<>("CellNo");
        cellNoColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().cellNo()));

        TableColumn<Client, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().email()));

        clientTable.getColumns().add(idColumn);
        clientTable.getColumns().add(nameColumn);
        clientTable.getColumns().add(homeNoColumn);
        clientTable.getColumns().add(cellNoColumn);
        clientTable.getColumns().add(emailColumn);
        clientTable.setPlaceholder(new Label("No clients found."));
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Filter clients by name");
        Button searchButton = new Button("Search");
        Button clearSearchButton = new Button("Clear Search");
        searchButton.setOnAction(event -> searchClients());
        clearSearchButton.setOnAction(event -> clearSearch());
        HBox.setHgrow(searchField, Priority.ALWAYS);
        return new HBox(8, new Label("Search:"), searchField, searchButton, clearSearchButton);
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        nameField.setPromptText("Required");
        homeNoField.setPromptText("Optional");
        cellNoField.setPromptText("Optional");
        emailField.setPromptText("Optional");

        form.add(new Label("Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("HomeNo:"), 2, 0);
        form.add(homeNoField, 3, 0);
        form.add(new Label("CellNo:"), 0, 1);
        form.add(cellNoField, 1, 1);
        form.add(new Label("Email:"), 2, 1);
        form.add(emailField, 3, 1);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(homeNoField, Priority.ALWAYS);
        GridPane.setHgrow(cellNoField, Priority.ALWAYS);
        GridPane.setHgrow(emailField, Priority.ALWAYS);
        nameField.setMaxWidth(Double.MAX_VALUE);
        homeNoField.setMaxWidth(Double.MAX_VALUE);
        cellNoField.setMaxWidth(Double.MAX_VALUE);
        emailField.setMaxWidth(Double.MAX_VALUE);
        return form;
    }

    private HBox createButtons() {
        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        addButton.setOnAction(event -> addClient());
        updateButton.setOnAction(event -> updateClient());
        deleteButton.setOnAction(event -> deleteClient());
        return new HBox(8, addButton, updateButton, deleteButton);
    }

    private void searchClients() {
        try {
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void clearSearch() {
        try {
            searchField.clear();
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void addClient() {
        try {
            Client client = clientFromForm(0);
            int clientId = clientDao.insert(client);
            refreshTable();
            // Use the generated ID to select the new row after reloading the table.
            Client addedClient = findClient(clientId);
            if (addedClient != null) {
                clientTable.getSelectionModel().select(addedClient);
            }
            showInfo("Client added successfully.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateClient() {
        try {
            if (selectedClient == null) {
                throw new IllegalStateException("Select a client to update.");
            }
            int clientId = selectedClient.clientId();
            Client client = clientFromForm(clientId);
            int rowsUpdated = clientDao.update(client);
            refreshTable();
            if (rowsUpdated == 0) {
                showInfo("No client was updated; nothing changed.");
            } else {
                Client updatedClient = findClient(clientId);
                if (updatedClient != null) {
                    clientTable.getSelectionModel().select(updatedClient);
                }
                showInfo("Client updated successfully.");
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteClient() {
        try {
            if (selectedClient == null) {
                throw new IllegalStateException("Select a client to delete.");
            }
            int rowsDeleted = clientDao.delete(selectedClient.clientId());
            refreshTable();
            if (rowsDeleted == 0) {
                showInfo("No client was deleted; nothing changed.");
            } else {
                clearForm();
                showInfo("Client deleted successfully.");
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private Client clientFromForm(int clientId) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }

        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        return new Client(
            clientId,
            name,
            optionalText(homeNoField),
            optionalText(cellNoField),
            email.isEmpty() ? null : email);
    }

    private String optionalText(TextField field) {
        String value = field.getText().trim();
        // The database columns are optional, so blank fields are stored as null.
        return value.isEmpty() ? null : value;
    }

    private void refreshTable() throws SQLException {
        // An empty search shows all clients; otherwise the DAO searches names containing this text.
        String name = searchField.getText().trim();
        List<Client> clients = name.isEmpty()
            ? clientDao.findAll()
            : clientDao.searchByName(name);
        clientTable.setItems(FXCollections.observableArrayList(clients));
    }

    private Client findClient(int clientId) {
        for (Client client : clientTable.getItems()) {
            if (client.clientId() == clientId) {
                return client;
            }
        }
        return null;
    }

    private void fillForm(Client client) {
        nameField.setText(client.name());
        homeNoField.setText(client.homeNo() == null ? "" : client.homeNo());
        cellNoField.setText(client.cellNo() == null ? "" : client.cellNo());
        emailField.setText(client.email() == null ? "" : client.email());
    }

    private void clearForm() {
        clientTable.getSelectionModel().clearSelection();
        selectedClient = null;
        nameField.clear();
        homeNoField.clear();
        cellNoField.clear();
        emailField.clear();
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
