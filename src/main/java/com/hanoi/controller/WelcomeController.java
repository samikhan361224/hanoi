package com.hanoi.controller;

import com.hanoi.Main;
import com.hanoi.db.DatabaseManager;
import com.hanoi.model.Difficulty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;
import java.util.Optional;

public class WelcomeController {

    private final Main mainApp;
    private final DatabaseManager dbManager;
    private TextField nameField;
    private ToggleGroup difficultyGroup;
    private VBox view;

    public WelcomeController(Main mainApp) {
        this.mainApp = mainApp;
        this.dbManager = DatabaseManager.getInstance();
        initView();
    }

    private void initView() {
        view = new VBox(20);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(40));
        view.setStyle("-fx-background-color: " + Main.BG_COLOR + ";");

        // Header
        Text title = new Text("Tower of Hanoi");
        title.setFont(Font.font("Segue UI", FontWeight.BOLD, 36));
        title.setFill(Color.WHITE);

        // --- Left Panel: Input ---
        VBox inputPanel = new VBox(15);
        inputPanel.setMaxWidth(400);
        inputPanel.setStyle("-fx-background-color: #1e293b; -fx-padding: 30; -fx-background-radius: 12; -fx-effect: drop shadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 4);");

        Label nameLabel = new Label("Player Name");
        nameField = new TextField();
        nameField.setPromptText("Enter your name");

        Label diffLabel = new Label("Select Difficulty");
        HBox diffBox = new HBox(10);
        difficultyGroup = new ToggleGroup();

        // --- SEQUENTIAL UNLOCKING LOGIC ---
        double easyBest = dbManager.getBestScore(Difficulty.EASY);
        double mediumBest = dbManager.getBestScore(Difficulty.MEDIUM);

        // Unlock Medium if Easy score >= 50.0
        boolean unlockMedium = easyBest >= 110.0;
        // Unlock Hard if Medium score >= 70.0
        boolean unlockHard = mediumBest >= 110.0;

        diffBox.getChildren().add(createDiffButton(Difficulty.EASY, false));
        diffBox.getChildren().add(createDiffButton(Difficulty.MEDIUM, !unlockMedium));
        diffBox.getChildren().add(createDiffButton(Difficulty.HARD, !unlockHard));

        // --- Action Buttons Container ---
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER);

        Button rulesBtn = new Button("How to Play ❓");
        rulesBtn.getStyleClass().add("accent-button");
        rulesBtn.setOnAction(e -> showRulesPopup());

        Button startButton = new Button("Start Game");
        startButton.getStyleClass().add("primary-button");
        HBox.setHgrow(startButton, Priority.ALWAYS);
        startButton.setOnAction(e -> handleStart());

        actionBox.getChildren().addAll(rulesBtn, startButton);

        inputPanel.getChildren().addAll(nameLabel, nameField, diffLabel, diffBox, actionBox);

        // --- Right Panel: High Scores ---
        VBox scorePanel = new VBox(10);
        scorePanel.setMaxWidth(400);
        scorePanel.setStyle("-fx-background-color: #1e293b; -fx-padding: 20; -fx-background-radius: 12;");

        Label scoreLabel = new Label("Top 5 High Scores");
        scoreLabel.setFont(Font.font("Segue UI", FontWeight.BOLD, 18));

        ListView<String> scoreList = new ListView<>();
        scoreList.setPrefHeight(200);

        List<DatabaseManager.ScoreRecord> scores = dbManager.getTopScores();
        if (scores.isEmpty()) {
            scoreList.getItems().add("No scores yet.");
        } else {
            for (DatabaseManager.ScoreRecord s : scores) {
                scoreList.getItems().add(String.format("%s - %s (%d moves) - %.1f pts", s.name(), s.difficulty(), s.moves(), s.score()));
            }
        }

        // --- NEW: Clear Database Button ---
        Button clearDbBtn = new Button("Clear All Scores");
        clearDbBtn.getStyleClass().add("button");
        clearDbBtn.setTextFill(Color.web("#ef4444")); // Red text for danger
        clearDbBtn.setOnAction(e -> handleClearDatabase());

        scorePanel.getChildren().addAll(scoreLabel, scoreList, clearDbBtn);

        // Layout container
        HBox mainLayout = new HBox(40);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.getChildren().addAll(inputPanel, scorePanel);

        view.getChildren().addAll(title, mainLayout);
    }

    private ToggleButton createDiffButton(Difficulty diff, boolean locked) {
        ToggleButton btn = new ToggleButton(diff.name());
        btn.setToggleGroup(difficultyGroup);
        btn.setUserData(diff);
        btn.setDisable(locked);
        btn.setPrefWidth(100);
        if (diff == Difficulty.EASY) btn.setSelected(true);

        if (locked) {
            btn.setStyle("-fx-opacity: 0.6; -fx-text-fill: gray;");
        }
        return btn;
    }

    private void handleStart() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showAlert();
            return;
        }

        Toggle selected = difficultyGroup.getSelectedToggle();
        if (selected == null) return;

        Difficulty diff = (Difficulty) selected.getUserData();
        mainApp.showGameScreen(name, diff);
    }

    private void showAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText("Please enter your name.");
        alert.showAndWait();
    }

    private void showRulesPopup() {
        Alert rulesAlert = new Alert(Alert.AlertType.INFORMATION);
        rulesAlert.setTitle("Tower of Hanoi Rules");
        rulesAlert.setHeaderText("The Goal: Move the entire stack to the rightmost peg (Peg C).");

        String rulesContent = """
            The game consists of three pegs (A, B, and C) and a number of disks of different sizes.
            
            **The Rules of Movement:**
            1. **One disk at a time:** You may only move a single disk during each turn.
            2. **Top disk only:** You can only move the uppermost disk from any stack.
            3. **Smaller on Larger:** A larger disk may never be placed on top of a smaller disk.
            
            **Penalties:**
            * You are allowed a maximum of **3 wrong/illegal moves**. If you make more than 3 illegal moves, the game is over!
            
            Find the most efficient solution, which is known as the **Minimum Number of Moves** ($2^N - 1$, where $N$ is the number of disks).
            """;

        Label label = new Label(rulesContent);
        label.setWrapText(true);

        VBox dialogContent = new VBox(10, label);
        dialogContent.setPrefWidth(400);

        rulesAlert.getDialogPane().setContent(dialogContent);
        rulesAlert.showAndWait();
    }

    private void handleClearDatabase() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Database Clear");
        confirm.setHeaderText("Are you sure you want to delete all saved scores?");
        confirm.setContentText("This action cannot be undone. All high scores and unlock progress will be lost.");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            dbManager.clearScores();

            // Reload the welcome screen to refresh the score list and re-lock levels
            mainApp.showWelcomeScreen();
        }
    }

    public Parent getView() {
        return view;
    }
}