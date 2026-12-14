package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.games.GameTypeController;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Game types tab: list of game types and a form to create, edit or delete one. */
public class GameTypesView extends BorderPane implements Refreshable {
    private final GameTypeController controller;

    private final ListView<Game> list = new ListView<>();

    private final TextField nameField = new TextField();
    private final Spinner<Integer> minSpinner = new Spinner<>(2, 99, 2);
    private final Spinner<Integer> maxSpinner = new Spinner<>(2, 99, 2);
    private final TextField winField = new TextField();
    private final TextField drawField = new TextField();
    private final TextField loseField = new TextField();
    private final TextArea descriptionArea = new TextArea();

    private final Button newButton = new Button("New");
    private final Button addButton = new Button("Add");
    private final Button saveButton = new Button("Save changes");
    private final Button deleteButton = new Button("Delete");

    public GameTypesView(GameTypeController controller) {
        this.controller = controller;

        list.setCellFactory(v -> new GameCell());
        list.setPrefWidth(200);
        list.setPlaceholder(new Label("No game types yet"));
        VBox.setVgrow(list, Priority.ALWAYS);

        VBox left = new VBox(8, new Label("Game types"), list);
        left.setPadding(new Insets(0, 12, 0, 0));

        setLeft(left);
        setCenter(buildForm());
        setPadding(new Insets(10));

        list.getSelectionModel().selectedItemProperty().addListener((obs, old, game) -> showGame(game));
        newButton.setOnAction(e -> list.getSelectionModel().clearSelection());
        addButton.setOnAction(e -> onAdd());
        saveButton.setOnAction(e -> onSave());
        deleteButton.setOnAction(e -> onDelete());

        refresh();
        list.getSelectionModel().selectFirst();
    }

    private VBox buildForm() {
        minSpinner.setEditable(true);
        maxSpinner.setEditable(true);
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Name"), nameField);
        grid.addRow(1, new Label("Min players per match"), minSpinner);
        grid.addRow(2, new Label("Max players per match"), maxSpinner);
        grid.addRow(3, new Label("Points for a win"), winField);
        grid.addRow(4, new Label("Points for a draw"), drawField);
        grid.addRow(5, new Label("Points for a loss"), loseField);
        grid.addRow(6, new Label("Description"), descriptionArea);

        HBox buttons = new HBox(8, newButton, addButton, saveButton, deleteButton);
        VBox form = new VBox(12, new Label("Game type"), grid, buttons);
        showGame(null);
        return form;
    }

    private void showGame(Game game) {
        boolean selected = game != null;
        nameField.setText(selected ? game.getName() : "");
        minSpinner.getValueFactory().setValue(selected ? game.getPlayerMinCount() : 2);
        maxSpinner.getValueFactory().setValue(selected ? game.getPlayerMaxCount() : 2);
        winField.setText(selected ? format(game.getPointsWin()) : "1");
        drawField.setText(selected ? format(game.getPointsDraw()) : "0.5");
        loseField.setText(selected ? format(game.getPointsLose()) : "0");
        descriptionArea.setText(selected && game.getDescription() != null ? game.getDescription() : "");

        addButton.setDisable(selected);
        saveButton.setDisable(!selected);
        deleteButton.setDisable(!selected);
    }

    private void onAdd() {
        try {
            Game game = controller.createGameType(nameField.getText(),
                    spinnerValue(minSpinner, "Min players"),
                    spinnerValue(maxSpinner, "Max players"),
                    descriptionArea.getText(),
                    Dialogs.parseDouble(winField.getText(), "Points for a win"),
                    Dialogs.parseDouble(loseField.getText(), "Points for a loss"),
                    Dialogs.parseDouble(drawField.getText(), "Points for a draw"));
            refresh();
            list.getSelectionModel().select(game);
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void onSave() {
        Game game = list.getSelectionModel().getSelectedItem();
        try {
            controller.updateGameType(game, nameField.getText(),
                    spinnerValue(minSpinner, "Min players"),
                    spinnerValue(maxSpinner, "Max players"),
                    descriptionArea.getText(),
                    Dialogs.parseDouble(winField.getText(), "Points for a win"),
                    Dialogs.parseDouble(loseField.getText(), "Points for a loss"),
                    Dialogs.parseDouble(drawField.getText(), "Points for a draw"));
            list.refresh();
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void onDelete() {
        Game game = list.getSelectionModel().getSelectedItem();
        if (!Dialogs.confirm("Delete game type " + game.getName() + "?")) return;
        try {
            controller.deleteGameType(game);
            refresh();
        } catch (IllegalStateException e) {
            Dialogs.error(e.getMessage());
        }
    }

    // reads the typed text, also when the user did not press Enter in the spinner
    private static int spinnerValue(Spinner<Integer> spinner, String field) {
        return Dialogs.parseInt(spinner.getEditor().getText(), field);
    }

    // 1.0 -> "1", 0.5 -> "0.5"
    private static String format(double points) {
        return points == Math.rint(points) ? String.valueOf((long) points) : String.valueOf(points);
    }

    static String playerRange(Game game) {
        int min = game.getPlayerMinCount();
        int max = game.getPlayerMaxCount();
        return min == max ? String.valueOf(min) : min + " – " + max;
    }

    @Override
    public void refresh() {
        Game selected = list.getSelectionModel().getSelectedItem();
        list.getItems().setAll(controller.getGameTypes());
        if (selected != null && list.getItems().contains(selected)) list.getSelectionModel().select(selected);
        else list.getSelectionModel().clearSelection();
    }

    /** Shows a game by its name instead of Object.toString(). */
    static class GameCell extends ListCell<Game> {
        @Override
        protected void updateItem(Game game, boolean empty) {
            super.updateItem(game, empty);
            setText(empty || game == null ? null : game.getName());
        }
    }
}
