package com.example.todolist;

import com.example.todolist.data.model.TodoItem;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class DialogController {

    @FXML
    private TextField shortDescField;
    @FXML
    private TextArea detailsArea;
    @FXML
    private DatePicker deadlinePicker;

    // Appelé par le caller pour récupérer l'objet créé
    public TodoItem processResults() {
        String shortDesc = shortDescField.getText();
        String details = detailsArea.getText();
        LocalDate deadline = deadlinePicker.getValue();

        if (shortDesc == null || shortDesc.trim().isEmpty()) {
            // Retourne null si invalide — le caller peut gérer l'alerte
            return null;
        }

        return new TodoItem(shortDesc.trim(), details == null ? "" : details.trim(), deadline);
    }

    // Optionnel : méthode pour pré-remplir en cas d'édition
    public void initData(TodoItem item) {
        if (item != null) {
            shortDescField.setText(item.getShortDescription());
            detailsArea.setText(item.getDetails());
            deadlinePicker.setValue(item.getDeadline());
        }
    }
}
