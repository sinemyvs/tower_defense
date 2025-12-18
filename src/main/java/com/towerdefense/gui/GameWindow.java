package com.towerdefense.gui;

import com.towerdefense.engine.GameEngine;
import com.towerdefense.model.*;
import com.towerdefense.util.Logger;
import com.towerdefense.util.PathPoint;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class GameWindow extends Application {
    private static final int WINDOW_WIDTH = 1200;
    // Tüm pencere 768px ekranlara sığması için biraz azaltılmış varsayılan yükseklik
    private static final int WINDOW_HEIGHT = 720;
    private static final int MIN_WINDOW_WIDTH = 650; // Reduced for smaller screens
    private static final int MIN_WINDOW_HEIGHT = 480; // Küçük ekranlar için azaltıldı
    private static final int CANVAS_WIDTH = 900;
    // Canvas yüksekliği 768px ekranlara sığarken daha fazla dikey alan kullanmak için biraz artırıldı
    private static final int CANVAS_HEIGHT = 550;
    
    private GameEngine gameEngine;
    private Canvas canvas;
    private GraphicsContext gc;
    private String selectedTowerType = null;
    private long lastTime = 0;
    private AnimationTimer gameLoop;
    
    private Label healthLabel;
    private Label moneyLabel;
    private Label waveLabel;
    
    private Button laserButton;
    private Button plasmaButton;
    private Button ionButton;
    
    private javafx.scene.control.TextArea logArea;
    
    private StackPane gameOverOverlay;
    private Stage primaryStage;
    private HBox topPanel;
    private HBox bottomTowerPanel;
    private StackPane canvasContainer;
    private VBox rightPanel;
    
    // Oyun penceresini başlatır ve oyun döngüsünü başlatır
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        gameEngine = new GameEngine();
        
        primaryStage.setTitle("Mikroskobik Dünya: Hücre Savaşı - Oyun");
        
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #000000;");
        
        topPanel = createTopPanel();
        // Üst paneli her zaman görünür tutmak için minimum yükseklik zorla
        topPanel.setMinHeight(45);
        topPanel.setPrefHeight(50);
        topPanel.setMaxHeight(60);
        topPanel.setManaged(true);
        topPanel.setVisible(true);
        // BorderPane'in paneli gizlemesini önle
        BorderPane.setMargin(topPanel, Insets.EMPTY);
        root.setTop(topPanel);
        
        HBox mainContent = new HBox();
        mainContent.setSpacing(0);
        
        VBox gamePanel = new VBox();
        gamePanel.setStyle("-fx-background-color: #0a1a2a;");
        gamePanel.setAlignment(Pos.CENTER);
        
        canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        gc = canvas.getGraphicsContext2D();
        
        // Canvas'ı ortalamak için StackPane içine sar
        canvasContainer = new StackPane();
        canvasContainer.setAlignment(Pos.CENTER);
        canvasContainer.getChildren().add(canvas);
        canvasContainer.setStyle("-fx-background-color: #0a1a2a;");
        
        gamePanel.getChildren().add(canvasContainer);
        VBox.setVgrow(canvasContainer, javafx.scene.layout.Priority.ALWAYS);
        
        rightPanel = createLogPanel();
        
        mainContent.getChildren().addAll(gamePanel, rightPanel);
        HBox.setHgrow(gamePanel, javafx.scene.layout.Priority.ALWAYS);
        
        root.setCenter(mainContent);
        
        bottomTowerPanel = createBottomTowerPanel();
        // Alt paneli her zaman görünür tutmak için minimum yükseklik zorla
        bottomTowerPanel.setMinHeight(95);
        bottomTowerPanel.setPrefHeight(110);
        bottomTowerPanel.setMaxHeight(140);
        bottomTowerPanel.setManaged(true);
        bottomTowerPanel.setVisible(true);
        // BorderPane'in paneli gizlemesini önle
        BorderPane.setMargin(bottomTowerPanel, Insets.EMPTY);
        root.setBottom(bottomTowerPanel);
        
        // Oyun bitti ekranını oluştur (başlangıçta gizli)
        gameOverOverlay = createGameOverOverlay();
        StackPane rootWithOverlay = new StackPane();
        rootWithOverlay.getChildren().addAll(root, gameOverOverlay);
        gameOverOverlay.setVisible(false);
        
        Logger.setGuiLogHandler(this::appendLog);
        
        canvas.setOnMouseClicked(this::handleCanvasClick);
        
        this.gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }
                
                double deltaTime = (now - lastTime) / 1_000_000.0;
                lastTime = now;
                
                gameEngine.update(deltaTime);
                updateUI();
                render();
                
                if (gameEngine.isGameOver()) {
                    this.stop();
                    showGameOverScreen();
                }
            }
        };
        
        gameLoop.start();
        
        Scene scene = new Scene(rootWithOverlay, WINDOW_WIDTH, WINDOW_HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(MIN_WINDOW_WIDTH);
        primaryStage.setMinHeight(MIN_WINDOW_HEIGHT);
        primaryStage.centerOnScreen();
        primaryStage.setOnCloseRequest(e -> Logger.close());
        
        // Merkez yüksekliğini ve genişliğini ayarlayarak alt panelin her zaman görünür olduğundan emin ol
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            double availableWidth = newVal.doubleValue();
            // Küçük ekranlar için log panel genişliğini ayarla
            if (availableWidth < 900) {
                rightPanel.setPrefWidth(Math.max(200, availableWidth * 0.25));
            } else {
                rightPanel.setPrefWidth(300);
            }
        });
        
        scene.heightProperty().addListener((obs, oldVal, newVal) -> {
            double availableHeight = newVal.doubleValue();
            // Panellerin minimum yüksekliklerini korumasını zorla - her zaman görünür olmalılar
            topPanel.setMinHeight(45);
            topPanel.setPrefHeight(50);
            bottomTowerPanel.setMinHeight(95);
            bottomTowerPanel.setPrefHeight(110);
            
            // Panellerin her zaman görünür olduğundan emin olmak için sabit yükseklikler kullan
            double topHeight = 50; // Sabit üst panel yüksekliği
            double bottomHeight = 110; // Sabit alt panel yüksekliği
            double centerHeight = availableHeight - topHeight - bottomHeight;
            
            // Merkezin yeterli alana sahip olduğundan emin ol, değilse canvas container'ı sınırla
            if (centerHeight < 150) {
                // Çok küçük, daha fazla küçültme - ama panellerin görünür olduğundan emin ol
                canvasContainer.setMaxHeight(150);
                return;
            }
            
            if (centerHeight < CANVAS_HEIGHT) {
                canvasContainer.setMaxHeight(Math.max(centerHeight, 150));
            } else {
                canvasContainer.setMaxHeight(CANVAS_HEIGHT);
            }
        });
        
        primaryStage.show();
    }
    
    // Üst paneli oluşturur (sağlık, para, dalga bilgileri)
    private HBox createTopPanel() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(6, 8, 6, 8));
        panel.setMinHeight(45);
        panel.setPrefHeight(50);
        panel.setMaxHeight(60);
        panel.setStyle("-fx-background-color: #1a3a5a; -fx-background-radius: 0 0 15 15;");
        panel.setAlignment(Pos.CENTER);
        panel.setManaged(true);
        panel.setVisible(true);
        
        // Bağışıklık Sağlığı - Sol (kompakt)
        HBox healthBox = new HBox(5);
        healthBox.setAlignment(Pos.CENTER_LEFT);
        Label healthIcon = new Label("❤️");
        healthIcon.setFont(Font.font(16));
        Label healthText = new Label("Health:");
        healthText.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        healthText.setTextFill(Color.WHITE);
        healthLabel = new Label("100");
        healthLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        healthLabel.setTextFill(Color.rgb(255, 100, 100)); // Light red
        healthBox.getChildren().addAll(healthIcon, healthText, healthLabel);
        
        // Besin Kaynağı - Merkez (kompakt)
        HBox moneyBox = new HBox(5);
        moneyBox.setAlignment(Pos.CENTER);
        Label moneyIcon = new Label("⚡");
        moneyIcon.setFont(Font.font(16));
        Label moneyText = new Label("Nutrient:");
        moneyText.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        moneyText.setTextFill(Color.WHITE);
        moneyLabel = new Label("200");
        moneyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        moneyLabel.setTextFill(Color.rgb(255, 255, 100)); // Bright yellow
        moneyBox.getChildren().addAll(moneyIcon, moneyText, moneyLabel);
        
        // Fagosit Dalgası - Sağ (kompakt)
        HBox waveBox = new HBox(5);
        waveBox.setAlignment(Pos.CENTER_RIGHT);
        Label waveIcon = new Label("🧬");
        waveIcon.setFont(Font.font(16));
        Label waveText = new Label("Wave:");
        waveText.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        waveText.setTextFill(Color.WHITE);
        waveLabel = new Label("0 / 2");
        waveLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        waveLabel.setTextFill(Color.rgb(200, 255, 255)); // Cyan
        waveBox.getChildren().addAll(waveIcon, waveText, waveLabel);
        
        panel.getChildren().addAll(healthBox, moneyBox, waveBox);
        HBox.setHgrow(healthBox, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(moneyBox, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(waveBox, javafx.scene.layout.Priority.ALWAYS);
        
        return panel;
    }
    
    // Alt paneli oluşturur (kule seçim butonları)
    private HBox createBottomTowerPanel() {
        HBox panel = new HBox(6);
        panel.setPrefHeight(110);
        panel.setMinHeight(95);
        panel.setMaxHeight(140);
        panel.setPadding(new Insets(5, 6, 5, 6));
        panel.setStyle("-fx-background-color: #1a3a5a; -fx-background-radius: 15 15 0 0;");
        panel.setAlignment(Pos.CENTER);
        panel.setVisible(true);
        panel.setManaged(true);
        // Alt panelin her zaman görünür olduğundan emin ol - minimum yüksekliğin altına düşmesin
        panel.setMinHeight(95);
        BorderPane.setAlignment(panel, Pos.BOTTOM_CENTER);
        
        Label title = new Label("TOWERS");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        title.setTextFill(Color.rgb(200, 255, 255));
        title.setPadding(new Insets(0, 10, 0, 0));
        panel.getChildren().add(title);
        
        laserButton = createTowerButton("Macrophage", 50, "MacrophageTower");
        laserButton.setOnAction(e -> {
            selectedTowerType = "MacrophageTower";
            updateButtonSelection();
        });
        plasmaButton = createTowerButton("Neutrophil", 75, "NeutrophilBombardment");
        plasmaButton.setOnAction(e -> {
            selectedTowerType = "NeutrophilBombardment";
            updateButtonSelection();
        });
        
        ionButton = createTowerButton("Antibody", 70, "AntibodyGenerator");
        ionButton.setOnAction(e -> {
            selectedTowerType = "AntibodyGenerator";
            updateButtonSelection();
        });
        
        laserButton.setVisible(true);
        laserButton.setManaged(true);
        plasmaButton.setVisible(true);
        plasmaButton.setManaged(true);
        ionButton.setVisible(true);
        ionButton.setManaged(true);
        
        panel.getChildren().addAll(laserButton, plasmaButton, ionButton);
        
        return panel;
    }
    
    // Kule butonu oluşturur (ikon, isim, maliyet)
    private Button createTowerButton(String englishName, int cost, String towerType) {
        VBox buttonContent = new VBox(3);
        buttonContent.setAlignment(Pos.CENTER);
        buttonContent.setPadding(new Insets(4, 6, 4, 6));
        buttonContent.setPrefWidth(110);
        buttonContent.setMinWidth(95);
        buttonContent.setMaxWidth(130);
        
        // Kule ikonu için canvas oluştur
        Canvas towerIconCanvas = new Canvas(50, 50);
        GraphicsContext iconGc = towerIconCanvas.getGraphicsContext2D();
        
        // Tipe göre kule çiz
        if (towerType.equals("MacrophageTower")) {
            drawTowerIconLaser(iconGc, 25, 25);
        } else if (towerType.equals("NeutrophilBombardment")) {
            drawTowerIconPlasma(iconGc, 25, 25);
        } else if (towerType.equals("AntibodyGenerator")) {
            drawTowerIconIon(iconGc, 25, 25);
        }
        
        StackPane iconPane = new StackPane();
        iconPane.setAlignment(Pos.CENTER);
        iconPane.setPrefSize(50, 50);
        iconPane.getChildren().add(towerIconCanvas);
        
        Label nameLabel = new Label(englishName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(120);
        
        Label costLabel = new Label(cost + " N");
        costLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        costLabel.setTextFill(Color.rgb(150, 255, 150));
        costLabel.setAlignment(Pos.CENTER);
        
        buttonContent.getChildren().addAll(iconPane, nameLabel, costLabel);
        
        Button button = new Button();
        button.setGraphic(buttonContent);
        button.setPrefSize(180, 140);
        button.setMinSize(150, 120);
        button.setMaxSize(200, 160);
        button.setText("");
        button.setContentDisplay(ContentDisplay.CENTER);
        button.setGraphicTextGap(0);
        button.setStyle("-fx-background-color: #0a2a4a; -fx-background-radius: 10; " +
            "-fx-border-color: #4a8aaf; -fx-border-width: 2; -fx-border-radius: 10; " +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 0, 2); " +
            "-fx-padding: 0; " +
            "-fx-background-insets: 0; " +
            "-fx-focus-traversable: false; " +
            "-fx-cursor: hand;");
        
        Button thisButton = button;
        
        button.setOnMouseEntered(e -> {
            if (!button.isDisabled()) {
                if (selectedTowerType == null || 
                    (thisButton != laserButton || selectedTowerType != "MacrophageTower") &&
                    (thisButton != plasmaButton || selectedTowerType != "NeutrophilBombardment") &&
                    (thisButton != ionButton || selectedTowerType != "AntibodyGenerator")) {
                    button.setStyle("-fx-background-color: #1a3a5a; -fx-background-radius: 10; " +
                        "-fx-border-color: #6a9abf; -fx-border-width: 2; -fx-border-radius: 10; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(100,200,255,0.6), 12, 0, 0, 3); " +
                        "-fx-padding: 0; " +
                        "-fx-background-insets: 0;");
                }
            }
        });
        
        button.setOnMouseExited(e -> {
            if (!button.isDisabled()) {
                updateButtonSelection();
            }
        });
        
        return button;
    }
    
    // Makrofaj kulesi ikonunu çizer
    private void drawTowerIconLaser(GraphicsContext gc, double centerX, double centerY) {
        // LaserTurret'in küçültülmüş versiyonu (Makrofaj)
        gc.setFill(Color.rgb(200, 150, 100));
        gc.fillOval(centerX - 12, centerY - 10, 24, 20);
        
        gc.setFill(Color.rgb(180, 130, 90));
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3;
            double gx = centerX + Math.cos(angle) * 5;
            double gy = centerY + Math.sin(angle) * 4;
            gc.fillOval(gx - 1.5, gy - 1.5, 3, 3);
        }
        
        gc.setFill(Color.rgb(220, 180, 140));
        gc.fillOval(centerX - 4, centerY - 2.5, 8, 6);
        
        gc.setFill(Color.rgb(200, 150, 100, 0.8));
        gc.fillOval(centerX + 6, centerY - 3, 8, 6);
        
        gc.setStroke(Color.rgb(180, 130, 90));
        gc.setLineWidth(1);
        gc.strokeOval(centerX - 12, centerY - 10, 24, 20);
    }
    
    // Nötrofil kulesi ikonunu çizer
    private void drawTowerIconPlasma(GraphicsContext gc, double centerX, double centerY) {
        // PlasmaCannon'un küçültülmüş versiyonu (Nötrofil)
        gc.setFill(Color.rgb(240, 240, 200));
        gc.fillOval(centerX - 9, centerY - 7.5, 18, 15);
        
        gc.setFill(Color.rgb(220, 200, 160));
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5;
            double gx = centerX + Math.cos(angle) * 4;
            double gy = centerY + Math.sin(angle) * 3;
            gc.fillOval(gx - 1, gy - 1, 2, 2);
        }
        
        gc.setFill(Color.rgb(250, 240, 220));
        gc.fillOval(centerX - 4, centerY - 4, 4, 5);
        gc.fillOval(centerX, centerY - 5, 4, 6);
        gc.fillOval(centerX + 3, centerY - 3, 3.5, 4.5);
        
        gc.setStroke(Color.rgb(200, 190, 160));
        gc.setLineWidth(0.75);
        gc.strokeOval(centerX - 9, centerY - 7.5, 18, 15);
    }
    
    // Antikor kulesi ikonunu çizer
    private void drawTowerIconIon(GraphicsContext gc, double centerX, double centerY) {
        // IonTower'ın küçültülmüş versiyonu (Antikor)
        gc.setFill(Color.rgb(200, 220, 255));
        gc.fillPolygon(
            new double[]{centerX - 6, centerX - 9, centerX - 4},
            new double[]{centerY - 7.5, centerY - 4, centerY - 4},
            3
        );
        gc.fillPolygon(
            new double[]{centerX + 6, centerX + 9, centerX + 4},
            new double[]{centerY - 7.5, centerY - 4, centerY - 4},
            3
        );
        
        gc.setFill(Color.rgb(180, 200, 255));
        gc.fillPolygon(
            new double[]{centerX - 3, centerX + 3, centerX},
            new double[]{centerY - 4, centerY - 4, centerY + 6},
            3
        );
        
        gc.setFill(Color.rgb(255, 255, 200));
        gc.fillOval(centerX - 7.5, centerY - 6, 3, 3);
        gc.fillOval(centerX + 4.5, centerY - 6, 3, 3);
        
        gc.setStroke(Color.rgb(160, 180, 255));
        gc.setLineWidth(0.75);
        gc.strokeLine(centerX - 6, centerY - 5, centerX - 7.5, centerY - 4);
        gc.strokeLine(centerX + 6, centerY - 5, centerX + 7.5, centerY - 4);
        gc.strokeLine(centerX, centerY - 3, centerX, centerY + 4);
    }
    
    
    // Seçili kule butonunun görünümünü günceller
    private void updateButtonSelection() {
        String selectedStyle = "-fx-background-color: #2a4a6a; -fx-background-radius: 10; " +
            "-fx-border-color: #8ac8ff; -fx-border-width: 3; -fx-border-radius: 10; " +
            "-fx-effect: dropshadow(three-pass-box, rgba(100,200,255,0.8), 15, 0, 0, 4); " +
            "-fx-padding: 0; " +
            "-fx-background-insets: 0;";
        
        String normalStyle = "-fx-background-color: #0a2a4a; -fx-background-radius: 10; " +
            "-fx-border-color: #4a8aaf; -fx-border-width: 2; -fx-border-radius: 10; " +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 0, 2); " +
            "-fx-padding: 0; " +
            "-fx-background-insets: 0;";
        
        laserButton.setStyle(selectedTowerType == "MacrophageTower" ? selectedStyle : normalStyle);
        plasmaButton.setStyle(selectedTowerType == "NeutrophilBombardment" ? selectedStyle : normalStyle);
        ionButton.setStyle(selectedTowerType == "AntibodyGenerator" ? selectedStyle : normalStyle);
    }
    
    // Log panelini oluşturur (sağ taraftaki günlük alanı)
    private VBox createLogPanel() {
        VBox panel = new VBox();
        panel.setPrefWidth(300);
        panel.setMinWidth(200);
        panel.setMaxWidth(400);
        panel.setStyle("-fx-background-color: #1a1a2e;");
        
        Label title = new Label("SİMÜLASYON GÜNLÜĞÜ");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);
        title.setPadding(new Insets(15, 15, 15, 15));
        title.setStyle("-fx-background-color: #0f3460; -fx-alignment: center;");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setFont(Font.font("Consolas", 12));
        logArea.setStyle("-fx-background-color: #0a0a1a; -fx-text-fill: #ffffff; " +
            "-fx-control-inner-background: #0a0a1a; -fx-border-color: #2d3e50;");
        logArea.setWrapText(true);
        
        ScrollPane scrollPane = new ScrollPane(logArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: #0a0a1a; -fx-border-color: #2d3e50;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        
        panel.getChildren().addAll(title, scrollPane);
        VBox.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);
        
        return panel;
    }
    
    // Log mesajını ekler ve otomatik kaydırır
    private void appendLog(String message) {
        javafx.application.Platform.runLater(() -> {
            logArea.appendText(message + "\n");
            // Otomatik olarak en alta kaydır
            logArea.setScrollTop(Double.MAX_VALUE);
        });
    }
    
    // Oyun bitti ekranını oluşturur
    private StackPane createGameOverOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8);");
        overlay.setAlignment(Pos.CENTER);
        
        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));
        content.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 20;");
        content.setMaxWidth(500);
        content.setMaxHeight(400);
        
        javafx.scene.text.Text titleText = new javafx.scene.text.Text();
        titleText.setId("gameOverTitle");
        titleText.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        titleText.setFill(Color.WHITE);
        
        javafx.scene.text.Text messageText = new javafx.scene.text.Text();
        messageText.setId("gameOverMessage");
        messageText.setFont(Font.font("Arial", 18));
        messageText.setFill(Color.LIGHTGRAY);
        messageText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        messageText.setWrappingWidth(450);
        
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button restartButton = new Button("Tekrar Oyna");
        restartButton.setPrefWidth(180);
        restartButton.setPrefHeight(50);
        restartButton.setStyle("-fx-font-size: 18px; -fx-background-color: #0f3460; -fx-text-fill: white; -fx-background-radius: 10;");
        restartButton.setOnAction(e -> {
            restartGame();
        });
        
        Button exitButton = new Button("Çıkış");
        exitButton.setPrefWidth(180);
        exitButton.setPrefHeight(50);
        exitButton.setStyle("-fx-font-size: 18px; -fx-background-color: #533483; -fx-text-fill: white; -fx-background-radius: 10;");
        exitButton.setOnAction(e -> {
            Logger.close();
            primaryStage.close();
        });
        
        buttonBox.getChildren().addAll(restartButton, exitButton);
        content.getChildren().addAll(titleText, messageText, buttonBox);
        overlay.getChildren().add(content);
        
        return overlay;
    }
    
    // Oyun bitti ekranını gösterir (kazanma/kaybetme durumuna göre)
    private void showGameOverScreen() {
        javafx.application.Platform.runLater(() -> {
            boolean won = gameEngine.isGameWon();
            
            javafx.scene.text.Text titleText = (javafx.scene.text.Text) gameOverOverlay.lookup("#gameOverTitle");
            javafx.scene.text.Text messageText = (javafx.scene.text.Text) gameOverOverlay.lookup("#gameOverMessage");
            
            if (won) {
                titleText.setText("OYUNU KAZANDINIZ!");
                titleText.setFill(Color.rgb(100, 255, 100)); // Green
                messageText.setText("Tüm dalgaları başarıyla temizlediniz!\n\n" +
                    "Kalan Hücre Bütünlüğü: " + gameEngine.getShieldIntegrity() + "\n" +
                    "Toplam Bağışıklık Parçacığı: " + gameEngine.getEnergyCredits());
            } else {
                titleText.setText("OYUNU KAYBETTİNİZ!");
                titleText.setFill(Color.rgb(255, 100, 100)); // Red
                messageText.setText("Hücre bütünlüğü 0'a düştü!\n\n" +
                    "Daha iyi bir savunma stratejisi deneyin.");
            }
            
            gameOverOverlay.setVisible(true);
        });
    }
    
    // Oyunu sıfırlar ve yeniden başlatır
    private void restartGame() {
        Logger.close();
        gameOverOverlay.setVisible(false);
        gameEngine = new GameEngine();
        lastTime = 0;
        selectedTowerType = null;
        updateUI();
        updateButtonSelection();
        
        // Oyun döngüsünü yeniden başlat
        if (gameLoop != null) {
            gameLoop.stop();
        }
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }
                
                double deltaTime = (now - lastTime) / 1_000_000.0;
                lastTime = now;
                
                gameEngine.update(deltaTime);
                updateUI();
                render();
                
                if (gameEngine.isGameOver()) {
                    this.stop();
                    showGameOverScreen();
                }
            }
        };
        gameLoop.start();
    }
    
    // Canvas'a tıklama olayını işler (kule yerleştirme)
    private void handleCanvasClick(MouseEvent event) {
        if (selectedTowerType == null) return;
        
        double x = event.getX();
        double y = event.getY();
        
        if (gameEngine.buildTower(selectedTowerType, x, y)) {
            selectedTowerType = null;
            updateButtonSelection();
        }
    }
    
    // UI elemanlarını günceller (sağlık, para, dalga, buton durumları)
    private void updateUI() {
        healthLabel.setText(String.valueOf(gameEngine.getShieldIntegrity()));
        moneyLabel.setText(String.valueOf(gameEngine.getEnergyCredits()));
        waveLabel.setText(gameEngine.getCurrentWave() + " / 2");
        
        laserButton.setDisable(gameEngine.getEnergyCredits() < 50);
        plasmaButton.setDisable(gameEngine.getEnergyCredits() < 75);
        ionButton.setDisable(gameEngine.getEnergyCredits() < 70);
    }
    
    // Oyun ekranını çizer (arka plan, yol, kuleler, düşmanlar, efektler)
    private void render() {
        // Hücresel iç arka plan çiz (sitoplazma dokusu)
        drawCellularBackground();
        
        // Yol çiz (kan damarı rotası)
        drawPath();
        
        // Üs çiz
        drawBase();
        
        // Kuleleri çiz
        drawTowers();
        
        // Mermi efektlerini çiz (derinlik için düşmanların arkasında)
        drawProjectileEffects();
        
        // Düşmanları çiz
        drawEnemies();
        
        // Yavaşlatma efektlerini çiz (buz parçacıkları)
        drawSlowEffects();
        
        // Animasyonlu seçim göstergesi çiz
        if (selectedTowerType != null) {
            double pulse = (Math.sin(gameEngine.getGameTime() / 100.0) + 1) / 2.0;
            gc.setStroke(Color.rgb(255, 255, 0, 0.5 + pulse * 0.3)); // Nabız gibi sarı
            gc.setLineWidth(2);
            gc.setLineDashes(8, 8);
            gc.strokeRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
            gc.setLineDashes(null);
        }
    }
    
    // Hücresel arka planı çizer
    private void drawCellularBackground() {
        gc.setFill(Color.rgb(20, 50, 70));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        
        gc.setFill(Color.rgb(60, 120, 160, 0.2));
        for (int i = 0; i < 15; i++) {
            double x = (i * 50) % CANVAS_WIDTH;
            double y = (i * 40) % CANVAS_HEIGHT;
            gc.fillOval(x - 40, y - 25, 80, 50);
        }
        
        gc.setStroke(Color.rgb(100, 150, 200, 0.2));
        gc.setLineWidth(1);
        for (int i = 0; i < 10; i++) {
            double x1 = (i * 80) % CANVAS_WIDTH;
            double y1 = (i * 60) % CANVAS_HEIGHT;
            gc.strokeLine(x1, y1, x1 + 100, y1 + 80);
        }
        
        gc.setFill(Color.rgb(150, 200, 255, 0.15));
        for (int i = 0; i < 8; i++) {
            double x = (i * 100) % CANVAS_WIDTH;
            double y = (i * 80) % CANVAS_HEIGHT;
            gc.fillOval(x - 5, y - 5, 10, 10);
        }
        
        gc.setFill(Color.rgb(255, 150, 200, 0.1));
        for (int i = 0; i < 20; i++) {
            double x = (i * 40) % CANVAS_WIDTH;
            double y = (i * 30) % CANVAS_HEIGHT;
            gc.fillOval(x - 2, y - 2, 4, 4);
        }
    }
    
    // Düşman yolunu çizer
    private void drawPath() {
        var pathPoints = gameEngine.getPathPoints();
        
        gc.setStroke(Color.rgb(180, 50, 150, 0.7));
        gc.setLineWidth(50);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        for (int i = 0; i < pathPoints.size() - 1; i++) {
            PathPoint p1 = pathPoints.get(i);
            PathPoint p2 = pathPoints.get(i + 1);
            gc.strokeLine(p1.x, p1.y, p2.x, p2.y);
        }
        
        gc.setStroke(Color.rgb(220, 80, 180, 0.8));
        gc.setLineWidth(35);
        for (int i = 0; i < pathPoints.size() - 1; i++) {
            PathPoint p1 = pathPoints.get(i);
            PathPoint p2 = pathPoints.get(i + 1);
            gc.strokeLine(p1.x, p1.y, p2.x, p2.y);
        }
        
        if (!pathPoints.isEmpty()) {
            PathPoint start = pathPoints.get(0);
            gc.setFill(Color.rgb(255, 100, 200, 0.8));
            gc.fillOval(start.x - 25, start.y - 25, 50, 50);
        }
    }
    
    // Üs (hücre merkezi) çizer
    private void drawBase() {
        double baseX = gameEngine.getBaseX();
        double baseY = gameEngine.getBaseY();
        
        gc.setFill(Color.rgb(100, 200, 255, 0.5));
        gc.fillOval(baseX - 40, baseY - 40, 80, 80);
        
        gc.setFill(Color.rgb(150, 220, 255));
        gc.fillOval(baseX - 30, baseY - 30, 60, 60);
        
        gc.setFill(Color.rgb(255, 200, 255));
        gc.fillOval(baseX - 18, baseY - 18, 36, 36);
        
        gc.setFill(Color.rgb(200, 255, 255));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            double px = baseX + Math.cos(angle) * 30;
            double py = baseY + Math.sin(angle) * 30;
            gc.fillOval(px - 3, py - 3, 6, 6);
        }
        
        gc.setStroke(Color.rgb(100, 200, 255));
        gc.setLineWidth(3);
        gc.strokeOval(baseX - 40, baseY - 40, 80, 80);
    }
    
    // Tüm kuleleri çizer (hedefe doğru döndürülmüş)
    private void drawTowers() {
        for (Tower tower : gameEngine.getTowers()) {
            double x = tower.getX();
            double y = tower.getY();
            
            // Döndürme için mevcut hedefi bul
            Enemy currentTarget = tower.selectTarget(gameEngine.getEnemies(), 
                                                     gameEngine.getBaseX(), 
                                                     gameEngine.getBaseY());
            double angle = 0;
            if (currentTarget != null && currentTarget.isAlive()) {
                double dx = currentTarget.getX() - x;
                double dy = currentTarget.getY() - y;
                angle = Math.atan2(dy, dx) * 180.0 / Math.PI;
            }
            
            // Mevcut transform'u kaydet
            gc.save();
            
            // Kule merkezine taşı ve döndür
            gc.translate(x, y);
            gc.rotate(angle);
            
            if (tower instanceof MacrophageTower) {
                drawLaserTurret(0, 0);
            } else if (tower instanceof NeutrophilBombardment) {
                drawPlasmaCannon(0, 0);
            } else if (tower instanceof AntibodyGenerator) {
                drawIonTower(0, 0);
            }
            
            // Transform'u geri yükle
            gc.restore();
            
            // Menzil göstergesi çiz (isteğe bağlı, açılıp kapatılabilir)
            // drawRangeIndicator(tower);
        }
    }
    
    // Makrofaj kulesini çizer
    private void drawLaserTurret(double x, double y) {
        gc.setFill(Color.rgb(200, 150, 100));
        gc.fillOval(x - 25, y - 20, 50, 40);
        
        gc.setFill(Color.rgb(180, 130, 90));
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3;
            double gx = x + Math.cos(angle) * 10;
            double gy = y + Math.sin(angle) * 8;
            gc.fillOval(gx - 3, gy - 3, 6, 6);
        }
        
        gc.setFill(Color.rgb(220, 180, 140));
        gc.fillOval(x - 8, y - 5, 16, 12);
        
        gc.setFill(Color.rgb(200, 150, 100, 0.8));
        gc.fillOval(x + 12, y - 6, 16, 12);
        
        gc.setStroke(Color.rgb(180, 130, 90));
        gc.setLineWidth(2);
        gc.strokeOval(x - 25, y - 20, 50, 40);
    }
    
    // Nötrofil kulesini çizer
    private void drawPlasmaCannon(double x, double y) {
        gc.setFill(Color.rgb(240, 240, 200));
        gc.fillOval(x - 18, y - 15, 36, 30);
        
        gc.setFill(Color.rgb(220, 200, 160));
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5;
            double gx = x + Math.cos(angle) * 8;
            double gy = y + Math.sin(angle) * 6;
            gc.fillOval(gx - 2, gy - 2, 4, 4);
        }
        
        gc.setFill(Color.rgb(250, 240, 220));
        gc.fillOval(x - 8, y - 8, 8, 10);
        gc.fillOval(x, y - 10, 8, 12);
        gc.fillOval(x + 6, y - 6, 7, 9);
        
        gc.setStroke(Color.rgb(200, 190, 160));
        gc.setLineWidth(1.5);
        gc.strokeOval(x - 18, y - 15, 36, 30);
    }
    
    // Antikor kulesini çizer
    private void drawIonTower(double x, double y) {
        gc.setFill(Color.rgb(200, 220, 255));
        gc.fillPolygon(
            new double[]{x - 12, x - 18, x - 8},
            new double[]{y - 15, y - 8, y - 8},
            3
        );
        gc.fillPolygon(
            new double[]{x + 12, x + 18, x + 8},
            new double[]{y - 15, y - 8, y - 8},
            3
        );
        
        gc.setFill(Color.rgb(180, 200, 255));
        gc.fillPolygon(
            new double[]{x - 6, x + 6, x},
            new double[]{y - 8, y - 8, y + 12},
            3
        );
        
        gc.setFill(Color.rgb(255, 255, 200));
        gc.fillOval(x - 15, y - 12, 6, 6);
        gc.fillOval(x + 9, y - 12, 6, 6);
        
        gc.setStroke(Color.rgb(160, 180, 255));
        gc.setLineWidth(1.5);
        gc.strokeLine(x - 12, y - 10, x - 15, y - 8);
        gc.strokeLine(x + 12, y - 10, x + 15, y - 8);
        gc.strokeLine(x, y - 6, x, y + 8);
    }
    
    // Tüm düşmanları çizer (bakteri, virüs, zırhlı süperbakteri)
    private void drawEnemies() {
        double gameTime = gameEngine.getGameTime();
        
        for (Enemy enemy : gameEngine.getEnemies()) {
            if (!enemy.isAlive()) continue;
            
            double x = enemy.getX();
            double y = enemy.getY();
            
            // Yürüme/uçma için animasyon ofseti
            double animOffset = Math.sin(gameTime / 100.0 + enemy.getPathProgress() * 10) * 2;
            
            // Tipe göre düşman çiz - BAKTERİ/VİRÜS STİLİ
            if (enemy instanceof Bacteria) {
                // Bakteri - Kırmızı renkli, dikenli, küresel virüs benzeri
                double bodyY = y + animOffset;
                
                // Dış koyu kırmızı kenarlık (dikenli dış hat)
                gc.setStroke(Color.rgb(120, 0, 0)); // Koyu kırmızı kenarlık
                gc.setLineWidth(3);
                gc.strokeOval(x - 16, bodyY - 16, 32, 32);
                
                // Kenarlık etrafında dikenler (dikenli görünüm)
                for (int i = 0; i < 8; i++) {
                    double angle = (i * Math.PI / 4) + (gameTime / 200.0);
                    double spikeX = x + Math.cos(angle) * 16;
                    double spikeY = bodyY + Math.sin(angle) * 16;
                    double spikeEndX = x + Math.cos(angle) * 20;
                    double spikeEndY = bodyY + Math.sin(angle) * 20;
                    gc.setStroke(Color.rgb(120, 0, 0));
                    gc.setLineWidth(2.5);
                    gc.strokeLine(spikeX, spikeY, spikeEndX, spikeEndY);
                }
                
                // Ana gövde (içte daha açık kırmızı)
                gc.setFill(Color.rgb(200, 50, 50)); // Açık kırmızı
                gc.fillOval(x - 15, bodyY - 15, 30, 30);
                
                // İç çekirdek (daha parlak kırmızı)
                gc.setFill(Color.rgb(255, 100, 100)); // Daha parlak kırmızı
                gc.fillOval(x - 10, bodyY - 10, 20, 20);
                
                // Koyu kırmızı benekler/doku
                gc.setFill(Color.rgb(150, 20, 20));
                gc.fillOval(x - 8, bodyY - 5, 4, 4);
                gc.fillOval(x + 3, bodyY - 8, 3, 3);
                gc.fillOval(x - 3, bodyY + 5, 3, 3);
                
                // Koyu dış kenarlık (kalın)
                gc.setStroke(Color.rgb(80, 0, 0)); // Çok koyu kırmızı
                gc.setLineWidth(2.5);
                gc.strokeOval(x - 15, bodyY - 15, 30, 30);
                
            } else if (enemy instanceof ArmoredSuperbacteria) {
                // Zırhlı Süperbakteri - Büyük, kahverengi, amip benzeri, düzensiz ve dokulu
                double bodyY = y + animOffset;
                
                // Dış düzensiz şekil (amip benzeri, pürüzlü doku)
                // Ana gövde - kahverengi, düzensiz oval
                gc.setFill(Color.rgb(139, 90, 43)); // Kahverengi
                gc.fillOval(x - 20, bodyY - 18, 40, 36);
                
                // Düzensiz uzantılar (yalancı ayaklar - amip uzantıları)
                gc.fillOval(x - 22, bodyY - 12, 12, 10);
                gc.fillOval(x + 10, bodyY - 10, 14, 12);
                gc.fillOval(x - 18, bodyY + 8, 16, 14);
                gc.fillOval(x + 8, bodyY + 10, 12, 10);
                
                // İç koyu alanlar (doku)
                gc.setFill(Color.rgb(101, 67, 33)); // Daha koyu kahverengi
                gc.fillOval(x - 15, bodyY - 12, 18, 16);
                gc.fillOval(x + 2, bodyY - 8, 14, 12);
                
                // Yüzey dokusu (pürüzlü, tümsekli)
                gc.setFill(Color.rgb(160, 100, 50)); // Daha açık kahverengi benekler
                for (int i = 0; i < 6; i++) {
                    double texX = x - 12 + (i % 3) * 8;
                    double texY = bodyY - 8 + (i / 3) * 8;
                    gc.fillOval(texX - 2, texY - 2, 4, 4);
                }
                
                // Koyu kenarlık (kalın, düzensiz)
                gc.setStroke(Color.rgb(80, 50, 20)); // Çok koyu kahverengi
                gc.setLineWidth(3);
                gc.strokeOval(x - 20, bodyY - 18, 40, 36);
                gc.strokeOval(x - 22, bodyY - 12, 12, 10);
                gc.strokeOval(x + 10, bodyY - 10, 14, 12);
                
            } else if (enemy instanceof Virus) {
                // Virüs - Sarı, uzun, fasulye benzeri veya küçük küresel
                double bodyY = y + animOffset;
                
                // Ana gövde - sarı, fasulye/uzatılmış şekil
                gc.setFill(Color.rgb(255, 220, 100)); // Parlak sarı
                gc.fillOval(x - 12, bodyY - 8, 24, 16);
                
                // Fasulye şekli uzantısı
                gc.fillOval(x - 8, bodyY - 6, 20, 12);
                
                // Açık sarı benekler/doku (benekler)
                gc.setFill(Color.rgb(255, 255, 150)); // Açık sarı benekler
                gc.fillOval(x - 6, bodyY - 4, 4, 4);
                gc.fillOval(x + 2, bodyY - 2, 3, 3);
                gc.fillOval(x - 2, bodyY + 2, 3, 3);
                gc.fillOval(x + 6, bodyY, 3, 3);
                
                // Ek küçük sarı parçacıklar
                gc.setFill(Color.rgb(255, 240, 120));
                gc.fillOval(x - 10, bodyY - 6, 2, 2);
                gc.fillOval(x + 8, bodyY + 2, 2, 2);
                
                // Koyu sarı kenarlık
                gc.setStroke(Color.rgb(200, 150, 50)); // Koyu sarı
                gc.setLineWidth(2.5);
                gc.strokeOval(x - 12, bodyY - 8, 24, 16);
                gc.strokeOval(x - 8, bodyY - 6, 20, 12);
            }
            
            // Sağlık çubuğu çiz
            drawHealthBar(enemy, x, y);
        }
    }
    
    // Düşman sağlık çubuğunu çizer
    private void drawHealthBar(Enemy enemy, double x, double y) {
        double barWidth = 40;
        double barHeight = 6;
        double healthPercent = enemy.getShieldIntegrity() / enemy.getMaxShieldIntegrity();
        
        // Arka plan - koyu gri (görseldeki gibi)
        gc.setFill(Color.rgb(50, 50, 50)); // Koyu gri arka plan
        gc.fillRect(x - barWidth/2 - 1, y - 28, barWidth + 2, barHeight + 2);
        
        // Sağlık çubuğu - kırmızı (görseldeki gibi)
        gc.setFill(Color.rgb(200, 0, 0)); // Kırmızı
        gc.fillRect(x - barWidth/2, y - 27, barWidth * healthPercent, barHeight);
        
        // Sağlık vurgusu (üstte daha parlak kırmızı)
        if (healthPercent > 0.3) {
            gc.setFill(Color.rgb(255, 50, 50, 0.7)); // Daha parlak kırmızı
            gc.fillRect(x - barWidth/2, y - 27, barWidth * healthPercent, barHeight / 2);
        }
        
        // Kenarlık - siyah
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x - barWidth/2 - 1, y - 28, barWidth + 2, barHeight + 2);
    }
    
    // Yavaşlatma efektlerini çizer (buz parçacıkları)
    private void drawSlowEffects() {
        // Yavaşlatılmış düşmanların etrafında buz parçacıkları çiz
        for (Enemy enemy : gameEngine.getEnemies()) {
            if (!enemy.isAlive() || !enemy.isSlowed()) continue;
            
            double x = enemy.getX();
            double y = enemy.getY();
            double gameTime = gameEngine.getGameTime();
            
            // Düşman etrafında buz parçacıkları
            for (int i = 0; i < 8; i++) {
                double angle = (gameTime / 50.0 + i * Math.PI / 4) % (Math.PI * 2);
                double radius = 20 + Math.sin(gameTime / 100.0 + i) * 5;
                double px = x + Math.cos(angle) * radius;
                double py = y + Math.sin(angle) * radius;
                
                // Buz parçacığı
                double size = 3 + Math.sin(gameTime / 80.0 + i) * 1.5;
                gc.setFill(Color.rgb(200, 255, 255, 0.7));
                gc.fillOval(px - size/2, py - size/2, size, size);
                
                // Parıltı
                gc.setFill(Color.rgb(255, 255, 255, 0.9));
                gc.fillOval(px - 1, py - 1, 2, 2);
            }
            
            // Buz kristali kaplaması
            gc.setFill(Color.rgb(100, 200, 255, 0.3));
            if (enemy instanceof Bacteria) {
                gc.fillOval(x - 15, y - 15, 30, 30);
            } else if (enemy instanceof ArmoredSuperbacteria) {
                gc.fillRect(x - 18, y - 18, 36, 36);
            } else if (enemy instanceof Virus) {
                gc.fillOval(x - 12, y - 8, 24, 16);
            }
        }
    }
    
    // Mermi efektlerini çizer (lazer, plazma, iyon)
    private void drawProjectileEffects() {
        for (ProjectileEffect effect : gameEngine.getProjectileEffects()) {
            double progress = effect.getProgress();
            
            switch (effect.getType()) {
                case PHAGOCYTOSIS_BEAM:
                    drawLaserBeam(effect, progress);
                    break;
                case ENZYMATIC_GRENADE:
                    drawPlasmaProjectile(effect, progress);
                    break;
                case ANTIBODY_BINDING:
                    drawIonBeam(effect, progress);
                    break;
            }
        }
    }
    
    // Lazer ışını efektini çizer
    private void drawLaserBeam(ProjectileEffect effect, double progress) {
        double startX = effect.getStartX();
        double startY = effect.getStartY();
        double endX = effect.getEndX();
        double endY = effect.getEndY();
        
        // Ana lazer ışını - parlak kırmızı/turuncu
        double alpha = 1.0 - (progress * 0.5); // Solma
        gc.setStroke(Color.rgb(255, 100, 0, alpha)); // Turuncu-kırmızı
        gc.setLineWidth(4);
        gc.strokeLine(startX, startY, endX, endY);
        
        // İç parlak çekirdek
        gc.setStroke(Color.rgb(255, 255, 0, alpha)); // Sarı çekirdek
        gc.setLineWidth(2);
        gc.strokeLine(startX, startY, endX, endY);
        
        // Parıltı efekti
        gc.setStroke(Color.rgb(255, 200, 0, alpha * 0.3));
        gc.setLineWidth(8);
        gc.strokeLine(startX, startY, endX, endY);
        
        // Hedefteki çarpma parıltısı
        if (progress < 0.3) {
            double flashSize = 15 * (1.0 - progress * 3.0);
            gc.setFill(Color.rgb(255, 255, 255, alpha));
            gc.fillOval(endX - flashSize/2, endY - flashSize/2, flashSize, flashSize);
        }
    }
    
    // Plazma mermisi efektini çizer
    private void drawPlasmaProjectile(ProjectileEffect effect, double progress) {
        double x = effect.getCurrentX();
        double y = effect.getCurrentY();
        
        // Plazma mermisi - parıltılı gülle
        double size = 14;
        double alpha = 1.0 - (progress * 0.3);
        
        // Dış parıltı (turuncu/kırmızı)
        gc.setFill(Color.rgb(255, 100, 0, alpha * 0.5)); // Turuncu
        gc.fillOval(x - size * 1.2, y - size * 1.2, size * 2.4, size * 2.4);
        
        // Orta parıltı
        gc.setFill(Color.rgb(255, 150, 50, alpha * 0.7)); // Açık turuncu
        gc.fillOval(x - size, y - size, size * 2, size * 2);
        
        // Gülle çekirdeği (koyu gri/siyah)
        gc.setFill(Color.rgb(50, 50, 50, alpha)); // Koyu gri
        gc.fillOval(x - size * 0.6, y - size * 0.6, size * 1.2, size * 1.2);
        
        // Gülle vurgusu
        gc.setFill(Color.rgb(100, 100, 100, alpha * 0.8));
        gc.fillOval(x - size * 0.3, y - size * 0.5, size * 0.4, size * 0.4);
        
        // İz efekti (duman)
        if (progress > 0.1) {
            for (int i = 0; i < 3; i++) {
                double trailProgress = progress - i * 0.05;
                if (trailProgress > 0) {
                    double trailX = effect.getStartX() + (x - effect.getStartX()) * trailProgress;
                    double trailY = effect.getStartY() + (y - effect.getStartY()) * trailProgress;
                    double trailSize = size * 0.4 * (1 - trailProgress);
                    double trailAlpha = alpha * 0.4 * (1 - trailProgress);
                    gc.setFill(Color.rgb(100, 100, 100, trailAlpha));
                    gc.fillOval(trailX - trailSize/2, trailY - trailSize/2, trailSize, trailSize);
                }
            }
        }
        
        // Hedefe ulaştığında patlama efekti
        if (progress > 0.9) {
            double explosionProgress = (progress - 0.9) * 10; // 0'dan 1'e
            double explosionSize = 50 * explosionProgress;
            double explosionAlpha = (1.0 - explosionProgress) * 0.8;
            
            // Dış patlama (turuncu/sarı)
            gc.setFill(Color.rgb(255, 200, 0, explosionAlpha));
            gc.fillOval(effect.getEndX() - explosionSize/2, effect.getEndY() - explosionSize/2, 
                       explosionSize, explosionSize);
            
            // İç patlama (beyaz)
            gc.setFill(Color.rgb(255, 255, 255, explosionAlpha * 0.9));
            gc.fillOval(effect.getEndX() - explosionSize * 0.6, effect.getEndY() - explosionSize * 0.6, 
                       explosionSize * 1.2, explosionSize * 1.2);
            
            // Çekirdek patlama
            gc.setFill(Color.rgb(255, 100, 0, explosionAlpha));
            gc.fillOval(effect.getEndX() - explosionSize * 0.3, effect.getEndY() - explosionSize * 0.3, 
                       explosionSize * 0.6, explosionSize * 0.6);
            
            // Patlama parçacıkları
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                double particleDist = explosionSize * 0.5 * explosionProgress;
                double px = effect.getEndX() + Math.cos(angle) * particleDist;
                double py = effect.getEndY() + Math.sin(angle) * particleDist;
                gc.setFill(Color.rgb(255, 150, 0, explosionAlpha * 0.7));
                gc.fillOval(px - 2, py - 2, 4, 4);
            }
        }
    }
    
    // İyon ışını efektini çizer
    private void drawIonBeam(ProjectileEffect effect, double progress) {
        double startX = effect.getStartX();
        double startY = effect.getStartY();
        double endX = effect.getEndX();
        double endY = effect.getEndY();
        
        // İyon ışını - camgöbeği/mavi elektrik efekti
        double alpha = 1.0 - (progress * 0.4);
        
        // Dış parıltı - elektrik mavisi
        gc.setStroke(Color.rgb(100, 200, 255, alpha * 0.4));
        gc.setLineWidth(6);
        gc.strokeLine(startX, startY, endX, endY);
        
        // Ana ışın - parlak camgöbeği
        gc.setStroke(Color.rgb(0, 255, 255, alpha)); // Camgöbeği
        gc.setLineWidth(3);
        gc.strokeLine(startX, startY, endX, endY);
        
        // İç çekirdek - beyaz
        gc.setStroke(Color.rgb(255, 255, 255, alpha * 0.8));
        gc.setLineWidth(1.5);
        gc.strokeLine(startX, startY, endX, endY);
        
        // Işın boyunca elektrik kıvılcımları
        int sparkleCount = 5;
        for (int i = 0; i < sparkleCount; i++) {
            double sparkleProgress = (progress + i * 0.2) % 1.0;
            double sparkleX = startX + (endX - startX) * sparkleProgress;
            double sparkleY = startY + (endY - startY) * sparkleProgress;
            double sparkleSize = 3 + Math.sin(progress * Math.PI * 4) * 2;
            gc.setFill(Color.rgb(200, 255, 255, alpha));
            gc.fillOval(sparkleX - sparkleSize/2, sparkleY - sparkleSize/2, sparkleSize, sparkleSize);
        }
        
        // Hedefteki çarpma efekti
        if (progress < 0.4) {
            double impactSize = 12 * (1.0 - progress * 2.5);
            gc.setFill(Color.rgb(150, 255, 255, alpha));
            gc.fillOval(endX - impactSize/2, endY - impactSize/2, impactSize, impactSize);
            gc.setFill(Color.rgb(255, 255, 255, alpha * 0.8));
            gc.fillOval(endX - impactSize * 0.5, endY - impactSize * 0.5, impactSize, impactSize);
        }
    }
}
