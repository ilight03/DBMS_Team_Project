package com.gansrealty.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();
        Tab clientsTab = new Tab("Clients", new ClientScreen());
        clientsTab.setClosable(false);
        tabs.getTabs().add(clientsTab);
        Scene scene = new Scene(tabs, 1000, 700);
        stage.setTitle("Gans Realty");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
