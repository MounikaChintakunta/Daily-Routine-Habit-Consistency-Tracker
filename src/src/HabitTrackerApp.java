import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

public class HabitTrackerApp extends Application {
    private static final String FILE_NAME = "habits_log.csv";
    private static final int WEEKLY_MINUTE_GOAL = 600;

    private final ObservableList<HabitEntry> masterData =
            FXCollections.observableArrayList();
    private final Label summaryLabel = new Label();

    @Override
    public void start(Stage stage) {
        loadFromFile();

        // Input form
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(125);

        TextField habitField = new TextField();
        habitField.setPromptText("Habit (e.g., Evening Journal)");
        habitField.setPrefWidth(180);

        ObservableList<String> categories =
                FXCollections.observableArrayList(
                        "Study", "Health", "Creative", "Personal"
                );

        ComboBox<String> categoryBox = new ComboBox<>(categories);
        categoryBox.setValue("Study");

        TextField durationField = new TextField();
        durationField.setPromptText("Mins");
        durationField.setPrefWidth(75);

        ComboBox<String> statusBox = new ComboBox<>(
                FXCollections.observableArrayList("Done", "Partial")
        );
        statusBox.setValue("Done");

        Button addBtn = new Button("Log Habit");

        HBox inputBar = new HBox(
                8, datePicker, habitField, categoryBox,
                durationField, statusBox, addBtn
        );
        inputBar.setPadding(new Insets(10));

        // Table and category filter
        FilteredList<HabitEntry> filteredData =
                new FilteredList<>(masterData, entry -> true);

        TableView<HabitEntry> table = new TableView<>(filteredData);

        TableColumn<HabitEntry, String> dateCol =
                new TableColumn<>("Date");
        dateCol.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );
        dateCol.setPrefWidth(115);

        TableColumn<HabitEntry, String> habitCol =
                new TableColumn<>("Habit Name");
        habitCol.setCellValueFactory(
                new PropertyValueFactory<>("habitName")
        );
        habitCol.setPrefWidth(210);

        TableColumn<HabitEntry, String> catCol =
                new TableColumn<>("Category");
        catCol.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );
        catCol.setPrefWidth(110);

        TableColumn<HabitEntry, Integer> durCol =
                new TableColumn<>("Duration (mins)");
        durCol.setCellValueFactory(
                new PropertyValueFactory<>("durationMinutes")
        );
        durCol.setPrefWidth(120);

        TableColumn<HabitEntry, String> statusCol =
                new TableColumn<>("Status");
        statusCol.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );
        statusCol.setPrefWidth(100);

        table.getColumns().addAll(
                dateCol, habitCol, catCol, durCol, statusCol
        );

        ObservableList<String> filterOptions =
                FXCollections.observableArrayList("All");
        filterOptions.addAll(categories);

        ComboBox<String> filterBox = new ComboBox<>(filterOptions);
        filterBox.setValue("All");
        filterBox.setOnAction(event -> {
            String selected = filterBox.getValue();
            filteredData.setPredicate(entry ->
                    "All".equals(selected)
                            || entry.getCategory().equals(selected)
            );
        });

        // Delete selected record
        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setOnAction(event -> {
            HabitEntry selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                masterData.remove(selected);
                saveAllToFile();
                updateSummary();
            } else {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Select a row to delete."
                );
            }
        });

        // Add habit action
        addBtn.setOnAction(event -> {
            LocalDate chosenDate = datePicker.getValue() != null
                    ? datePicker.getValue()
                    : LocalDate.now();

            String habitName = habitField.getText().trim();
            if (habitName.isEmpty()) {
                habitName = "Daily Routine";
            }

            try {
                int mins = Integer.parseInt(durationField.getText().trim());

                if (mins <= 0 || mins > 1440) {
                    showAlert(
                            Alert.AlertType.WARNING,
                            "Enter duration between 1 and 1440 minutes."
                    );
                    return;
                }

                HabitEntry entry = new HabitEntry(
                        chosenDate.toString(),
                        habitName,
                        categoryBox.getValue(),
                        mins,
                        statusBox.getValue()
                );

                masterData.add(entry);
                appendToFile(entry);
                updateSummary();

                habitField.clear();
                durationField.clear();

            } catch (NumberFormatException ex) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Please enter a valid whole number for minutes."
                );
            }
        });

        // Summary bar
        updateSummary();

        HBox bottomBar = new HBox(
                15, new Label("Filter:"), filterBox,
                deleteBtn, summaryLabel
        );
        bottomBar.setPadding(new Insets(10));

        VBox root = new VBox(10, inputBar, table, bottomBar);
        root.setPadding(new Insets(10));

        stage.setTitle("Daily Routine & Habit Consistency Tracker");
        stage.setScene(new Scene(root, 720, 460));
        stage.show();
    }

    private void loadFromFile() {
        Path path = Paths.get(FILE_NAME);

        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    try {
                        masterData.add(HabitEntry.fromCSV(line));
                    } catch (IllegalArgumentException ex) {
                        System.err.println(
                                "Skipping malformed CSV row: "
                                        + ex.getMessage()
                        );
                    }
                }
            }
        } catch (IOException ex) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Failed to read " + FILE_NAME + ": " + ex.getMessage()
            );
        }
    }

    private void appendToFile(HabitEntry entry) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(FILE_NAME),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            writer.write(entry.toCSV());
            writer.newLine();

        } catch (IOException ex) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Failed to save entry: " + ex.getMessage()
            );
        }
    }

    private void saveAllToFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(FILE_NAME),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {
            for (HabitEntry entry : masterData) {
                writer.write(entry.toCSV());
                writer.newLine();
            }
        } catch (IOException ex) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Failed to rewrite file: " + ex.getMessage()
            );
        }
    }

    private void updateSummary() {
        int totalMins = masterData.stream()
                .mapToInt(HabitEntry::getDurationMinutes)
                .sum();

        long doneCount = masterData.stream()
                .filter(habit ->
                        "Done".equalsIgnoreCase(habit.getStatus()))
                .count();

        if (totalMins >= WEEKLY_MINUTE_GOAL) {
            summaryLabel.setText(String.format(
                    "Total: %d / %d mins | Done: %d [Goal Reached!]",
                    totalMins, WEEKLY_MINUTE_GOAL, doneCount
            ));
            summaryLabel.setStyle(
                    "-fx-text-fill: green; -fx-font-weight: bold;"
            );
        } else {
            summaryLabel.setText(String.format(
                    "Total: %d / %d mins | Done: %d",
                    totalMins, WEEKLY_MINUTE_GOAL, doneCount
            ));
            summaryLabel.setStyle(
                    "-fx-text-fill: #2b4c7e; -fx-font-weight: bold;"
            );
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
