package com.gansrealty.app;

import com.gansrealty.dao.AgentDao;
import com.gansrealty.dao.ClientDao;
import com.gansrealty.dao.ListingDao;
import com.gansrealty.dao.PropertyDao;
import com.gansrealty.dao.SaleDao;
import com.gansrealty.model.Agent;
import com.gansrealty.model.Client;
import com.gansrealty.model.Listing;
import com.gansrealty.model.Property;
import com.gansrealty.model.Sale;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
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

public class SalesScreen extends VBox {
    private final SaleDao saleDao = new SaleDao();
    private final ListingDao listingDao = new ListingDao();
    private final PropertyDao propertyDao = new PropertyDao();
    private final ClientDao clientDao = new ClientDao();
    private final AgentDao agentDao = new AgentDao();
    private final TableView<Sale> saleTable = new TableView<>();
    private final ComboBox<Listing> listingCombo = new ComboBox<>();
    private final ComboBox<Client> buyerCombo = new ComboBox<>();
    private final Label sellerLabel = new Label("Select a listing");
    private final Label agentLabel = new Label("Select a listing");
    private final TextField salePriceField = new TextField();
    private final DatePicker saleDatePicker = new DatePicker(LocalDate.now());
    private final Label statusLabel = new Label();
    private Map<Integer, Property> propertiesById = Map.of();
    private Map<Integer, Client> clientsById = Map.of();
    private Map<Integer, Agent> agentsById = Map.of();

    public SalesScreen() {
        setSpacing(10);
        setPadding(new Insets(12));
        getStyleClass().add("screen");
        statusLabel.getStyleClass().add("status-message");
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);
        configureTable();
        configureChoices();
        listingCombo.valueProperty().addListener((observable, oldListing, newListing) ->
            updateListingDetails(newListing));
        getChildren().addAll(saleTable, createForm(), createButtons(), statusLabel);
        VBox.setVgrow(saleTable, Priority.ALWAYS);

        try {
            refreshChoices();
            refreshTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void configureTable() {
        TableColumn<Sale, Integer> idColumn = new TableColumn<>("SaleID");
        idColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().saleId()));

        TableColumn<Sale, Integer> listingColumn = new TableColumn<>("ListingID");
        listingColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().listingId()));

        TableColumn<Sale, Integer> buyerColumn = new TableColumn<>("BuyerID");
        buyerColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().buyerId()));

        TableColumn<Sale, Integer> sellerColumn = new TableColumn<>("SellerID");
        sellerColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().sellerId()));

        TableColumn<Sale, Integer> agentColumn = new TableColumn<>("AgentID");
        agentColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().agentId()));

        TableColumn<Sale, BigDecimal> priceColumn = new TableColumn<>("FinalSalePrice");
        priceColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().finalSalePrice()));

        TableColumn<Sale, LocalDate> dateColumn = new TableColumn<>("SaleDate");
        dateColumn.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(cellData.getValue().saleDate()));

        saleTable.getColumns().add(idColumn);
        saleTable.getColumns().add(listingColumn);
        saleTable.getColumns().add(buyerColumn);
        saleTable.getColumns().add(sellerColumn);
        saleTable.getColumns().add(agentColumn);
        saleTable.getColumns().add(priceColumn);
        saleTable.getColumns().add(dateColumn);
        saleTable.setPlaceholder(new Label("No sales found."));
    }

    private void configureChoices() {
        listingCombo.setPromptText("Select an active listing");
        listingCombo.setCellFactory(list -> createListingCell());
        listingCombo.setButtonCell(createListingCell());

        buyerCombo.setPromptText("Select a buyer");
        buyerCombo.setCellFactory(list -> createClientCell());
        buyerCombo.setButtonCell(createClientCell());

        salePriceField.setPromptText("Final sale price");
    }

    private ListCell<Listing> createListingCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Listing listing, boolean empty) {
                super.updateItem(listing, empty);
                setText(empty || listing == null
                    ? null
                    : "Listing " + listing.listingId()
                        + " - Property " + listing.propertyId()
                        + " - " + listing.askingPrice().toPlainString());
            }
        };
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

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        form.add(new Label("Active Listing:"), 0, 0);
        form.add(listingCombo, 1, 0);
        form.add(new Label("Buyer:"), 2, 0);
        form.add(buyerCombo, 3, 0);
        form.add(new Label("Current Seller:"), 0, 1);
        form.add(sellerLabel, 1, 1);
        form.add(new Label("Listing Agent:"), 2, 1);
        form.add(agentLabel, 3, 1);
        form.add(new Label("FinalSalePrice:"), 0, 2);
        form.add(salePriceField, 1, 2);
        form.add(new Label("SaleDate:"), 2, 2);
        form.add(saleDatePicker, 3, 2);

        GridPane.setHgrow(listingCombo, Priority.ALWAYS);
        GridPane.setHgrow(buyerCombo, Priority.ALWAYS);
        listingCombo.setMaxWidth(Double.MAX_VALUE);
        buyerCombo.setMaxWidth(Double.MAX_VALUE);
        salePriceField.setMaxWidth(Double.MAX_VALUE);
        return form;
    }

    private HBox createButtons() {
        Button addButton = new Button("Record Sale");
        addButton.setOnAction(event -> addSale());
        return new HBox(8, addButton);
    }

    private void addSale() {
        try {
            Listing listing = listingCombo.getValue();
            if (listing == null) {
                throw new IllegalArgumentException("Select an active listing.");
            }

            Client buyer = buyerCombo.getValue();
            if (buyer == null) {
                throw new IllegalArgumentException("Select a buyer.");
            }

            Property property = propertiesById.get(listing.propertyId());
            if (property == null) {
                throw new IllegalStateException("Could not find the selected listing's Property.");
            }
            if (buyer.clientId() == property.ownerId()) {
                throw new IllegalArgumentException("Buyer and seller must be different.");
            }

            if (!"Active".equals(listing.listingStatus())) {
                throw new IllegalArgumentException("Only an Active listing can be sold.");
            }

            Agent agent = agentsById.get(listing.agentId());
            if (agent == null) {
                throw new IllegalStateException("Could not find the selected listing's Agent.");
            }

            BigDecimal finalSalePrice = new BigDecimal(salePriceField.getText().trim());
            if (finalSalePrice.signum() <= 0) {
                throw new IllegalArgumentException("FinalSalePrice must be greater than 0.");
            }

            LocalDate saleDate = saleDatePicker.getValue();
            if (saleDate == null) {
                throw new IllegalArgumentException("Select a sale date.");
            }

            // SellerID comes from the property's current owner; AgentID comes from the listing.
            Sale sale = new Sale(
                0,
                listing.listingId(),
                buyer.clientId(),
                property.ownerId(),
                agent.agentId(),
                finalSalePrice,
                saleDate);
            int saleId = saleDao.insert(sale);
            // MySQL triggers mark the listing Sold and transfer property ownership to the buyer.
            refreshChoices();
            refreshTable();
            showInfo("Sale recorded successfully (ID " + saleId + ").");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateListingDetails(Listing listing) {
        if (listing == null) {
            sellerLabel.setText("Select a listing");
            agentLabel.setText("Select a listing");
            return;
        }

        Property property = propertiesById.get(listing.propertyId());
        Client seller = property == null ? null : clientsById.get(property.ownerId());
        Agent agent = agentsById.get(listing.agentId());
        sellerLabel.setText(seller == null
            ? "OwnerID " + (property == null ? "unknown" : property.ownerId())
            : seller.clientId() + " - " + seller.name());
        agentLabel.setText(agent == null
            ? "AgentID " + listing.agentId()
            : agent.agentId() + " - " + agent.name());
    }

    private void refreshChoices() throws SQLException {
        // These maps let the form display and use the owner and agent linked to a listing.
        List<Client> clients = clientDao.findAll();
        List<Agent> agents = agentDao.findAll();
        List<Property> properties = propertyDao.findAll();
        // Sold and on-hold listings cannot be selected for a new sale.
        List<Listing> activeListings = listingDao.findAll().stream()
            .filter(listing -> "Active".equals(listing.listingStatus()))
            .toList();

        clientsById = clients.stream().collect(Collectors.toMap(
            Client::clientId, Function.identity()));
        agentsById = agents.stream().collect(Collectors.toMap(
            Agent::agentId, Function.identity()));
        propertiesById = properties.stream().collect(Collectors.toMap(
            Property::propertyId, Function.identity()));
        buyerCombo.setItems(FXCollections.observableArrayList(clients));
        listingCombo.setItems(FXCollections.observableArrayList(activeListings));
        updateListingDetails(listingCombo.getValue());
    }

    private void refreshTable() throws SQLException {
        List<Sale> sales = saleDao.findAll();
        saleTable.setItems(FXCollections.observableArrayList(sales));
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
