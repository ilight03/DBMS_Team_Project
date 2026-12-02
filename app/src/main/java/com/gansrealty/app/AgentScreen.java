package com.gansrealty.app;

import com.gansrealty.dao.AgentDao;
import com.gansrealty.model.Agent;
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

public class AgentScreen extends VBox {
    private final AgentDao agentDao = new AgentDao();
    private final TableView<Agent> agentTable = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField phoneNoField = new TextField();
    private final TextField emailField = new TextField();
    private final Label statusLabel = new Label();
    private Agent selectedAgent;

    public AgentScreen() {
        setSpacing(10);
        setPadding(new Insets(12));
        getStyleClass().add("screen");
        statusLabel.getStyleClass().add("status-message");
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);
        configureTable();
        getChildren().addAll(agentTable, createForm(), createButtons(), statusLabel);
        VBox.setVgrow(agentTable, Priority.ALWAYS);
        // Keep the selected row so Update and Delete know which AgentID to use.
        agentTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldAgent, newAgent) -> {
                selectedAgent = newAgent;
                if (newAgent != null) {
                    fillForm(newAgent);
                }
            });

        try {
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void configureTable() {
        TableColumn<Agent, Integer> idColumn = new TableColumn<>("AgentID");
        idColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().agentId()));

        TableColumn<Agent, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().name()));

        TableColumn<Agent, String> phoneNoColumn = new TableColumn<>("PhoneNo");
        phoneNoColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().phoneNo()));

        TableColumn<Agent, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().email()));

        agentTable.getColumns().add(idColumn);
        agentTable.getColumns().add(nameColumn);
        agentTable.getColumns().add(phoneNoColumn);
        agentTable.getColumns().add(emailColumn);
        agentTable.setPlaceholder(new Label("No agents found."));
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        nameField.setPromptText("Required");
        phoneNoField.setPromptText("Optional");
        emailField.setPromptText("Optional");

        form.add(new Label("Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("PhoneNo:"), 2, 0);
        form.add(phoneNoField, 3, 0);
        form.add(new Label("Email:"), 0, 1);
        form.add(emailField, 1, 1, 3, 1);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(phoneNoField, Priority.ALWAYS);
        GridPane.setHgrow(emailField, Priority.ALWAYS);
        nameField.setMaxWidth(Double.MAX_VALUE);
        phoneNoField.setMaxWidth(Double.MAX_VALUE);
        emailField.setMaxWidth(Double.MAX_VALUE);
        return form;
    }

    private HBox createButtons() {
        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        addButton.setOnAction(event -> addAgent());
        updateButton.setOnAction(event -> updateAgent());
        deleteButton.setOnAction(event -> deleteAgent());
        return new HBox(8, addButton, updateButton, deleteButton);
    }

    private void addAgent() {
        try {
            Agent agent = agentFromForm(0);
            int agentId = agentDao.insert(agent);
            refreshTable();
            Agent addedAgent = findAgent(agentId);
            if (addedAgent != null) {
                agentTable.getSelectionModel().select(addedAgent);
            }
            showInfo("Agent added successfully.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateAgent() {
        try {
            if (selectedAgent == null) {
                throw new IllegalStateException("Select an agent to update.");
            }
            int agentId = selectedAgent.agentId();
            Agent agent = agentFromForm(agentId);
            int rowsUpdated = agentDao.update(agent);
            refreshTable();
            if (rowsUpdated == 0) {
                showInfo("No agent was updated; nothing changed.");
            } else {
                Agent updatedAgent = findAgent(agentId);
                if (updatedAgent != null) {
                    agentTable.getSelectionModel().select(updatedAgent);
                }
                showInfo("Agent updated successfully.");
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteAgent() {
        try {
            if (selectedAgent == null) {
                throw new IllegalStateException("Select an agent to delete.");
            }
            int rowsDeleted = agentDao.delete(selectedAgent.agentId());
            refreshTable();
            if (rowsDeleted == 0) {
                showInfo("No agent was deleted; nothing changed.");
            } else {
                clearForm();
                showInfo("Agent deleted successfully.");
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private Agent agentFromForm(int agentId) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }

        // Optional contact fields are stored as null when left blank.
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        String phoneNo = phoneNoField.getText().trim();
        return new Agent(
            agentId,
            name,
            phoneNo.isEmpty() ? null : phoneNo,
            email.isEmpty() ? null : email);
    }

    private void refreshTable() throws SQLException {
        List<Agent> agents = agentDao.findAll();
        agentTable.setItems(FXCollections.observableArrayList(agents));
    }

    private Agent findAgent(int agentId) {
        for (Agent agent : agentTable.getItems()) {
            if (agent.agentId() == agentId) {
                return agent;
            }
        }
        return null;
    }

    private void fillForm(Agent agent) {
        nameField.setText(agent.name());
        phoneNoField.setText(agent.phoneNo() == null ? "" : agent.phoneNo());
        emailField.setText(agent.email() == null ? "" : agent.email());
    }

    private void clearForm() {
        agentTable.getSelectionModel().clearSelection();
        selectedAgent = null;
        nameField.clear();
        phoneNoField.clear();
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
