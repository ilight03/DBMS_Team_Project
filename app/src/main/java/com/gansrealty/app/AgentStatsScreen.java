package com.gansrealty.app;

import com.gansrealty.dao.ReportDao;
import com.gansrealty.model.AgentListingCount;
import java.sql.SQLException;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AgentStatsScreen extends VBox {
    private final ReportDao reportDao = new ReportDao();
    private final TableView<AgentListingCount> statsTable = new TableView<>();

    public AgentStatsScreen() {
        setSpacing(10);
        setPadding(new Insets(12));
        getStyleClass().add("screen");
        configureTable();
        getChildren().add(statsTable);
        VBox.setVgrow(statsTable, Priority.ALWAYS);

        try {
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void configureTable() {
        TableColumn<AgentListingCount, Integer> idColumn = new TableColumn<>("AgentID");
        idColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().agentId()));

        TableColumn<AgentListingCount, String> nameColumn = new TableColumn<>("Agent");
        nameColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().agentName()));

        TableColumn<AgentListingCount, Long> countColumn = new TableColumn<>("ListingCount");
        countColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().listingCount()));

        statsTable.getColumns().add(idColumn);
        statsTable.getColumns().add(nameColumn);
        statsTable.getColumns().add(countColumn);
        statsTable.setPlaceholder(new Label("No agents found."));
    }

    private void refreshTable() throws SQLException {
        List<AgentListingCount> counts = reportDao.findAgentListingCounts();
        statsTable.setItems(FXCollections.observableArrayList(counts));
    }

    private void showError(Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gans Realty");
        alert.setHeaderText("Unable to load agent statistics");
        String message = ex.getMessage();
        alert.setContentText(message == null || message.isBlank() ? ex.toString() : message);
        alert.showAndWait();
    }
}
