package com.example.todolist;

import com.example.todolist.data.model.TodoItem;
import javafx.animation.*;
import javafx.scene.control.ListCell;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.control.Label;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Cellule personnalisée avec animations pour la liste des tâches
 */
public class TodoListCell extends ListCell<TodoItem> {

    private final com.example.todolist.AnimationUtils animUtils = new com.example.todolist.AnimationUtils();

    // Composants graphiques (repris de votre code original)
    private final Circle dot = new Circle(5);
    private final Label titleLabel = new Label();
    private final Label dateLabel = new Label();
    private final VBox vbox = new VBox(titleLabel, dateLabel);
    private final HBox hbox = new HBox(dot, vbox);

    public TodoListCell() {
        setupCellStyle();
        setupCellAnimations();
    }

    @Override
    protected void updateItem(TodoItem item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setText(null);
            setGraphic(null);
            setStyle("");
        } else {
            // Logique d'affichage reprise de votre code original
            titleLabel.setText(item.getShortDescription() == null ? "" : item.getShortDescription());

            if (item.getDeadline() != null) {
                DateTimeFormatter df = DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.FRENCH);
                dateLabel.setText(df.format(item.getDeadline()));
            } else {
                dateLabel.setText("");
            }

            updateDotColor(item);
            setGraphic(hbox);
        }
    }

    private void setupCellStyle() {
        // Configuration du style des composants
        hbox.setSpacing(8);
        vbox.setSpacing(2);
        dateLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        titleLabel.setStyle("-fx-font-size: 13px;");

        // Style de base de la cellule
        setStyle("-fx-padding: 12px; -fx-border-color: #eee; -fx-border-width: 0 0 1px 0;");
    }

    private void setupCellAnimations() {
        // 📏 ZOOM au survol
        setOnMouseEntered(e -> {
            if (getItem() != null) {
                animUtils.zoomIn(this, 1.05, 200);
                setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.2)));
            }
        });

        setOnMouseExited(e -> {
            if (getItem() != null) {
                animUtils.zoomOut(this, 200);
                setEffect(null);
            }
        });

        // 🔄 ROTATION au double-clic (marquer comme complété)
        setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && getItem() != null) {
                animUtils.rotate360(this, 500);
            }
        });
    }

    private void updateDotColor(TodoItem item) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = item.getDeadline();

        if (deadline == null) {
            dot.setFill(javafx.scene.paint.Color.web("#95a5a6"));
            titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: -fx-text-base-color;");
        } else if (deadline.isBefore(today)) {
            dot.setFill(javafx.scene.paint.Color.web("#e74c3c"));
            titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #b71c1c; -fx-font-weight: bold;");
        } else if (deadline.isEqual(today)) {
            dot.setFill(javafx.scene.paint.Color.web("#f39c12"));
            titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #e67e22;");
        } else {
            dot.setFill(javafx.scene.paint.Color.web("#2ecc71"));
            titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: -fx-text-base-color;");
        }
    }
}