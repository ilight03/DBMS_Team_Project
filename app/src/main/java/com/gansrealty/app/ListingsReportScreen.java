package com.gansrealty.app;

import com.gansrealty.dao.ReportDao;
import com.gansrealty.model.ListingReport;
import java.math.BigDecimal;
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

public class ListingsReportScreen extends VBox {
    private final ReportDao reportDao = new ReportDao();
    private final TableView<ListingReport> reportTable = new TableView<>();

    public ListingsReportScreen() {
        setSpacing(10);
        setPadding(new Insets(12));
        getStyleClass().add("screen");
        configureTable();
        getChildren().add(reportTable);
        VBox.setVgrow(reportTable, Priority.ALWAYS);

        try {
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void configureTable() {
        TableColumn<ListingReport, Integer> idColumn = new TableColumn<>("ListingID");
        idColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().listingId()));

        TableColumn<ListingReport, String> addressColumn = new TableColumn<>("Property Address");
        addressColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().propertyAddress()));

        TableColumn<ListingReport, String> agentColumn = new TableColumn<>("Agent");
        agentColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().agentName()));

        TableColumn<ListingReport, BigDecimal> priceColumn = new TableColumn<>("AskingPrice");
        priceColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().askingPrice()));

        TableColumn<ListingReport, String> statusColumn = new TableColumn<>("ListingStatus");
        statusColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().listingStatus()));

        reportTable.getColumns().add(idColumn);
        reportTable.getColumns().add(addressColumn);
        reportTable.getColumns().add(agentColumn);
        reportTable.getColumns().add(priceColumn);
        reportTable.getColumns().add(statusColumn);
        reportTable.setPlaceholder(new Label("No listings found."));
    }

    private void refreshTable() throws SQLException {
        List<ListingReport> reports = reportDao.findListingReports();
        reportTable.setItems(FXCollections.observableArrayList(reports));
    }

    private void showError(Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gans Realty");
        alert.setHeaderText("Unable to load the listings report");
        String message = ex.getMessage();
        alert.setContentText(message == null || message.isBlank() ? ex.toString() : message);
        alert.showAndWait();
    }
}
