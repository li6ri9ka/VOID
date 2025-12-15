package com.example.VOID.GUI;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        AppConfig config = AppConfig.load();

        primaryStage.setTitle(config.getWindowTitle());
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(500);

        AuthView authView = new AuthView(primaryStage);
        primaryStage.setScene(authView.createScene());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
