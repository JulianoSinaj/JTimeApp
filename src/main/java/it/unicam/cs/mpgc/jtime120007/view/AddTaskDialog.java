package it.unicam.cs.mpgc.jtime120007.view;

import java.time.Duration;
import java.util.Optional;
import javafx.scene.control.TextInputDialog;

public class AddTaskDialog {

    public record Result(String name, Duration estimated) {}

    public Optional<Result> prompt() {
        TextInputDialog nameDialog = new TextInputDialog("New Task");
        nameDialog.setHeaderText("Enter task name");
        Optional<String> nameOpt = nameDialog.showAndWait()
                .map(String::trim)
                .filter(s -> !s.isEmpty());
        if (nameOpt.isEmpty()) {
            return Optional.empty();
        }

        TextInputDialog durationDialog = new TextInputDialog("60");
        durationDialog.setHeaderText("Enter estimated minutes");
        return durationDialog.showAndWait().flatMap(minutesStr -> {
            try {
                long minutes = Long.parseLong(minutesStr.trim());
                if (minutes <= 0) {
                    return Optional.empty();
                }
                return Optional.of(new Result(nameOpt.get(), Duration.ofMinutes(minutes)));
            } catch (NumberFormatException ex) {
                return Optional.empty();
            }
        });
    }
}

