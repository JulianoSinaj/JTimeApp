package it.unicam.cs.mpgc.jtime120007.view;

import java.time.Duration;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextInputDialog;

public class CompleteTaskDialog {

    public Optional<Duration> prompt() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Complete Task");
        dialog.setHeaderText("Enter Actual Time Required");
        dialog.setContentText("Actual time spent (in minutes):");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty() || result.get().trim().isEmpty()) {
            return Optional.empty();
        }
        
        return result.flatMap(minutesStr -> {
            try {
                long minutes = Long.parseLong(minutesStr.trim());
                if (minutes < 0) {
                    Alert alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Invalid Input");
                    alert.setHeaderText("Invalid actual time");
                    alert.setContentText("Actual time must be a non-negative number.");
                    alert.showAndWait();
                    return Optional.empty();
                }
                return Optional.of(Duration.ofMinutes(minutes));
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Invalid Input");
                alert.setHeaderText("Invalid number format");
                alert.setContentText("Please enter a valid number of minutes.");
                alert.showAndWait();
                return Optional.empty();
            }
        });
    }
}

