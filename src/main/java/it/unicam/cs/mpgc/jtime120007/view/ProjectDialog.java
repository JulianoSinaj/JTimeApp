package it.unicam.cs.mpgc.jtime120007.view;

import java.util.Optional;
import javafx.scene.control.TextInputDialog;

public class ProjectDialog {

    public Optional<String> prompt() {
        TextInputDialog dialog = new TextInputDialog("New Project");
        dialog.setHeaderText("Enter project name");
        return dialog.showAndWait()
                .map(String::trim)
                .filter(s -> !s.isEmpty());
    }
}

