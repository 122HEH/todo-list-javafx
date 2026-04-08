package com.example.todolist;

import com.example.todolist.data.model.TodoItem;
import com.example.todolist.datamodel.TodoData;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Optional;

public class Controller {

    // === COMPOSANTS FXML ===
    @FXML private ListView<TodoItem> todoListView;
    @FXML private TextArea itemDetailsTextArea;
    @FXML private Label deadlineLabel;
    @FXML private BorderPane mainBorderPane;
    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TextField searchField;

    // === PROPRIÉTÉS ===
    private final ObjectProperty<TodoItem> selectedItem = new SimpleObjectProperty<>();
    private final SortedList<TodoItem> sortedList;
    private final FilteredList<TodoItem> filteredList;
    private final ObjectProperty<LocalDate> dateDebut = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateFin = new SimpleObjectProperty<>();
    private final StringProperty searchText = new SimpleStringProperty("");

    // === CONSTRUCTEUR ===
    public Controller() {
        this.filteredList = new FilteredList<>(TodoData.getInstance().getTodoItems());
        this.sortedList = new SortedList<>(filteredList);
    }

    // === INITIALISATION ===
    @FXML
    public void initialize() {
        // ✅ REMPLACER l'ancienne CellFactory par la nouvelle cellule animée
        setupAnimatedCellFactory();

        setupSortedList();
        setupDataBinding();
        setupContextMenu();
        setupKeyboardShortcuts();
        setupSearchFilter();
        setupDateFilter();

        // Optionnel : animations des boutons
        setupButtonAnimations();
    }

    // ✅ NOUVELLE MÉTHODE : Configuration des cellules animées
    private void setupAnimatedCellFactory() {
        todoListView.setCellFactory(lv -> new TodoListCell());
    }

    // === CONFIGURATION DU TRI ===
    private void setupSortedList() {
        todoListView.setItems(sortedList);

        sortedList.setComparator(Comparator.comparing(
                TodoItem::getDeadline,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        todoListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        if (!sortedList.isEmpty()) {
            todoListView.getSelectionModel().selectFirst();
        }
    }

    // === DATA BINDING ===
    private void setupDataBinding() {
        selectedItem.bind(todoListView.getSelectionModel().selectedItemProperty());

        itemDetailsTextArea.textProperty().bind(
                Bindings.createStringBinding(
                        () -> selectedItem.get() != null ? selectedItem.get().getDetails() : "",
                        selectedItem
                )
        );

        deadlineLabel.textProperty().bind(
                Bindings.createStringBinding(
                        () -> {
                            if (selectedItem.get() != null && selectedItem.get().getDeadline() != null) {
                                DateTimeFormatter df = DateTimeFormatter.ofPattern("MMMM d, yyyy", java.util.Locale.FRENCH);
                                return df.format(selectedItem.get().getDeadline());
                            }
                            return "";
                        },
                        selectedItem
                )
        );
    }

    // === CONTEXT MENU ===
    private void setupContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem renameItem = new MenuItem("Renommer (F2)");
        renameItem.setOnAction(e -> renameSelectedItem());

        MenuItem deleteItem = new MenuItem("Supprimer (Suppr)");
        deleteItem.setOnAction(e -> deleteSelectedItem());

        contextMenu.getItems().addAll(renameItem, deleteItem);
        todoListView.setContextMenu(contextMenu);
    }

    // === RACCOURCIS CLAVIER ===
    private void setupKeyboardShortcuts() {
        mainBorderPane.setFocusTraversable(true);
        mainBorderPane.requestFocus();

        mainBorderPane.setOnKeyPressed(this::handleKeyPressed);

        mainBorderPane.setOnMouseClicked(event -> mainBorderPane.requestFocus());
        todoListView.setOnMouseClicked(event -> mainBorderPane.requestFocus());
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.N) {
            event.consume();
            showNewItemDialog();
        } else if (event.getCode() == KeyCode.DELETE) {
            event.consume();
            deleteSelectedItem();
        } else if (event.getCode() == KeyCode.F2) {
            event.consume();
            renameSelectedItem();
        } else if (event.isControlDown() && event.getCode() == KeyCode.F) {
            event.consume();
            searchField.requestFocus();
            searchField.selectAll();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            event.consume();
            todoListView.getSelectionModel().clearSelection();
        }
    }

    // === FILTRAGE PAR RECHERCHE ===
    private void setupSearchFilter() {
        searchText.bind(searchField.textProperty());
        searchText.addListener((obs, oldVal, newVal) -> applyCombinedFilter());
    }

    // === FILTRAGE PAR DATES ===
    private void setupDateFilter() {
        dateDebut.bind(dateDebutPicker.valueProperty());
        dateFin.bind(dateFinPicker.valueProperty());
        dateDebut.addListener((obs, oldVal, newVal) -> applyCombinedFilter());
        dateFin.addListener((obs, oldVal, newVal) -> applyCombinedFilter());
    }

    // === FILTRAGE COMBINÉ ===
    private void applyCombinedFilter() {
        filteredList.setPredicate(this::testCombinedFilter);
        updateSelectionAfterFilter();
    }

    private boolean testCombinedFilter(TodoItem item) {
        return testNameFilter(item) && testDateFilter(item);
    }

    private boolean testNameFilter(TodoItem item) {
        String search = searchText.get();
        if (search == null || search.trim().isEmpty()) {
            return true;
        }

        String lowerSearch = search.toLowerCase();
        boolean matchesDescription = item.getShortDescription() != null &&
                item.getShortDescription().toLowerCase().contains(lowerSearch);
        boolean matchesDetails = item.getDetails() != null &&
                item.getDetails().toLowerCase().contains(lowerSearch);

        return matchesDescription || matchesDetails;
    }

    private boolean testDateFilter(TodoItem item) {
        LocalDate itemDate = item.getDeadline();
        LocalDate debut = dateDebut.get();
        LocalDate fin = dateFin.get();

        if (debut == null && fin == null) {
            return true;
        }

        if (itemDate == null) {
            return false;
        }

        if (debut != null && fin != null) {
            return !itemDate.isBefore(debut) && !itemDate.isAfter(fin);
        } else if (debut != null) {
            return !itemDate.isBefore(debut);
        } else {
            return !itemDate.isAfter(fin);
        }
    }

    private void updateSelectionAfterFilter() {
        if (!filteredList.isEmpty()) {
            todoListView.getSelectionModel().selectFirst();
        } else {
            todoListView.getSelectionModel().clearSelection();
        }
    }

    // === ANIMATIONS DES BOUTONS (OPTIONNEL) ===
    private void setupButtonAnimations() {
        AnimationUtils animUtils = new AnimationUtils();
        // Vous pouvez ajouter ici les animations pour les boutons de votre toolbar
    }

    // === ACTIONS DES FILTRES ===
    @FXML
    public void clearSearch() {
        searchField.clear();
    }

    @FXML
    public void resetFilter() {
        dateDebutPicker.setValue(null);
        dateFinPicker.setValue(null);
        searchField.clear();
    }

    // === GESTION DES TÂCHES ===
    private void renameSelectedItem() {
        TodoItem selected = todoListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog(selected.getShortDescription());
            dialog.setTitle("Renommer la tâche");
            dialog.setHeaderText("Modifier la description");
            dialog.setContentText("Nouveau nom :");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(newName -> {
                selected.setShortDescription(newName);
                todoListView.refresh();
            });
        }
    }

    @FXML
    public void deleteSelectedItem() {
        TodoItem selected = todoListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer : " + selected.getShortDescription());
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cette tâche ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                TodoData.getInstance().getTodoItems().remove(selected);
                updateSelectionAfterFilter();
            }
        } else {
            showWarningAlert("Aucune sélection", "Aucune tâche sélectionnée",
                    "Veuillez sélectionner une tâche à supprimer.");
        }
    }

    @FXML
    public void showNewItemDialog() {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.initOwner(mainBorderPane.getScene().getWindow());
            dialog.setTitle("Nouvelle tâche");
            dialog.setHeaderText("Créer une nouvelle tâche");

            FXMLLoader fxmlLoader = new FXMLLoader();
            fxmlLoader.setLocation(getClass().getResource("todoItemDialog.fxml"));

            if (getClass().getResource("todoItemDialog.fxml") == null) {
                showSimpleDialog();
                return;
            }

            dialog.getDialogPane().setContent(fxmlLoader.load());
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                DialogController controller = fxmlLoader.getController();
                TodoItem newItem = controller.processResults();

                if (newItem != null) {
                    TodoData.getInstance().addTodoItem(newItem);
                    todoListView.getSelectionModel().select(newItem);
                    todoListView.scrollTo(newItem);
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement du dialogue: " + e.getMessage());
            showSimpleDialog();
        }
    }

    private void showSimpleDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvelle tâche");
        dialog.setHeaderText("Entrez la description de la tâche");
        dialog.setContentText("Description:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(description -> {
            TodoItem newItem = new TodoItem(description, "", LocalDate.now());
            TodoData.getInstance().addTodoItem(newItem);
            todoListView.getSelectionModel().select(newItem);
        });
    }

    private void showWarningAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // === QUITTER L'APPLICATION ===
    @FXML
    public void exitApplication() {
        try {
            TodoData.getInstance().storeTodoItems();
        } catch (Exception e) {
            System.err.println("Erreur sauvegarde: " + e.getMessage());
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitter l'application");
        alert.setHeaderText("Êtes-vous sûr de vouloir quitter ?");
        alert.setContentText("Toutes les modifications non sauvegardées seront perdues.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            javafx.application.Platform.exit();
        }
    }
}