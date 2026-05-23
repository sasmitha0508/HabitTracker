package application;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;

public class HabitTrackerApp extends Application {

    private VBox habitList;

    @Override
    public void start(Stage primaryStage) {
        // Initialize the database
        Database.init();

        // Create a new VBox for the root of the scene
        VBox root = new VBox(20);

        // Create a VBox to hold the habit list
        habitList = new VBox(10);
        updateHabitList();

        // Create a TextField for input
        TextField input = new TextField();
        input.setPromptText("New Habit");

        // Create an 'Add' button
        Button addBtn = new Button("Add");
        addBtn.setOnAction(e -> {
            String name = input.getText().trim();
            if (!name.isEmpty()) {
                Database.addHabit(name);
                updateHabitList();
                input.clear();
            }
        });

        // Create an HBox for the input field and button
        HBox inputBox = new HBox(10, input, addBtn);

        // Set padding for the root VBox
        root.setStyle("-fx-padding: 20");

        // Add the input box and habit list to the root
        root.getChildren().addAll(inputBox, habitList);

        // Create a new Scene with the root VBox
        Scene scene = new Scene(root, 600, 600);

        // Apply CSS styles
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        // Set up the primary stage
        primaryStage.setTitle("Daily Habit Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();
    }


    private void updateHabitList() {
        habitList.getChildren().clear();
        try (ResultSet rs = Database.getAllHabits()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int currentStreak = rs.getInt("current_streak");
                int longestStreak = rs.getInt("longest_streak");
                String lastCompleted = rs.getString("last_completed");

                String lastCompletedText = (lastCompleted != null) ? "Last done: " + lastCompleted : "Not done yet";
                String streakText = "🔥 Streak: " + currentStreak;

                Habit h = new Habit(id, name, currentStreak, longestStreak);

                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 5;");

                Label nameLabel = new Label(h.getName());
                nameLabel.setPrefWidth(150);

                Label dateLabel = new Label(lastCompletedText);
                dateLabel.setPrefWidth(150);

                Label streakLabel = new Label(streakText);
                streakLabel.setPrefWidth(120);

                Button markDone = new Button("✓");
                markDone.setOnAction(e -> {
                    Database.markComplete(id);
                    updateHabitList();
                });

                Button delete = new Button("X");
                delete.setOnAction(e -> {
                    Database.deleteHabit(id);
                    updateHabitList();
                });

                TextField editField = new TextField();
                editField.setPromptText("Edit name");
                editField.setPrefWidth(100);

                Button updateBtn = new Button("Update");
                updateBtn.setOnAction(e -> {
                    String newName = editField.getText().trim();
                    if (!newName.isEmpty()) {
                        Database.updateHabitName(id, newName);
                        updateHabitList();
                    }
                });

                row.getChildren().addAll(nameLabel, dateLabel, streakLabel, markDone, delete, editField, updateBtn);
                habitList.getChildren().add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
