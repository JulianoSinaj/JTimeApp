package it.unicam.cs.mpgc.jtime120007.view;

import java.time.LocalDate;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.layout.GridPane;

public class PlanTaskDialog {

    public Optional<LocalDate> prompt() {
        Dialog<LocalDate> dialog = new Dialog<>();
        dialog.setTitle("Plan Task");
        dialog.setHeaderText("Select a date to assign the task");

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setPromptText("Select date");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        grid.add(datePicker, 0, 0);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return datePicker.getValue();
            }
            return null;
        });

        return dialog.showAndWait();
    }
}

