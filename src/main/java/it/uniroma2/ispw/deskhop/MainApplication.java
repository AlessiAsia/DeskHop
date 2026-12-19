package it.uniroma2.ispw.deskhop;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("Check setup test");
        Scene scene = new Scene(new StackPane(label), 400, 250);
        stage.setTitle("DeskHop - Test JavaFX");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
