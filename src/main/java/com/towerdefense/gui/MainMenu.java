package com.towerdefense.gui;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class MainMenu extends Application {

    // Ana pencereyi oluşturur ve oyun menüsünü gösterir
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mikroskobik Dünya: Hücre Savaşı");

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #1a1a2e;");

        Text title = new Text("Mikroskobik Dünya: Hücre Savaşı");
        title.setFont(Font.font("Arial", 36));
        title.setFill(Color.CYAN);

        Button startButton = new Button("Oyunu Başlat");
        startButton.setPrefWidth(200);
        startButton.setPrefHeight(50);
        startButton.setStyle("-fx-font-size: 18px; -fx-background-color: #0f3460; -fx-text-fill: white;");
        startButton.setOnAction(e -> {
            GameWindow gameWindow = new GameWindow();
            try {
                gameWindow.start(new Stage());
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Button exitButton = new Button("Çıkış");
        exitButton.setPrefWidth(200);
        exitButton.setPrefHeight(50);
        exitButton.setStyle("-fx-font-size: 18px; -fx-background-color: #533483; -fx-text-fill: white;");
        exitButton.setOnAction(e -> primaryStage.close());

        root.getChildren().addAll(title, startButton, exitButton);

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    // Uygulamanın giriş noktası, JavaFX uygulamasını başlatır
    public static void main(String[] args) {
        launch(args);
    }
}






