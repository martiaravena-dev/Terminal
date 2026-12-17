package com.example.terminal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class BusApplication extends Application {

    private static final String VISTA = "/com/example/terminal/bus-view.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(BusApplication.class.getResource(VISTA));
        Scene scene = new Scene(loader.load(), 920, 720);
        stage.setTitle("Registro de Buses");
        stage.setMinWidth(840);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }
}
