package com.gansrealty.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        Label title = new Label("Gans Realty");
        title.getStyleClass().add("brand-title");
        Label subtitle = new Label("PROPERTY MANAGEMENT");
        subtitle.getStyleClass().add("brand-subtitle");
        VBox brand = new VBox(3, title, subtitle);
        HBox header = new HBox(brand);
        header.getStyleClass().add("app-header");

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("main-tabs");
        Tab clientsTab = new Tab("Clients", new ClientScreen());
        Tab agentsTab = new Tab("Agents", new AgentScreen());
        Tab appointmentsTab = new Tab("Appointments", new AppointmentScreen());
        Tab salesTab = new Tab("Sales", new SalesScreen());
        Tab listingsReportTab = new Tab("Listings Report", new ListingsReportScreen());
        Tab agentStatsTab = new Tab("Agent Stats", new AgentStatsScreen());
        clientsTab.setClosable(false);
        agentsTab.setClosable(false);
        listingsReportTab.setClosable(false);
        agentStatsTab.setClosable(false);
        appointmentsTab.setClosable(false);
        salesTab.setClosable(false);
        tabs.getTabs().add(clientsTab);
        tabs.getTabs().add(agentsTab);
        tabs.getTabs().add(appointmentsTab);
        tabs.getTabs().add(salesTab);
        tabs.getTabs().add(listingsReportTab);
        tabs.getTabs().add(agentStatsTab);

        VBox layout = new VBox(header, tabs);
        layout.getStyleClass().add("app-shell");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Scene scene = new Scene(layout, 1100, 740);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("Gans Realty");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
