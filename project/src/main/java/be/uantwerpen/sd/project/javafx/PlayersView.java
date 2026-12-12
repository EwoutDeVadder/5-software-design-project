package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.players.PlayerListController;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Players tab: table with all players and a form to add, edit or delete one. */
public class PlayersView extends BorderPane implements Refreshable {
    private final PlayerListController players;
    private final TournementController tournaments;

    private final TableView<Player> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField ratingField = new TextField();
    private final TextField ageField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final Button addButton = new Button("Add");
    private final Button saveButton = new Button("Save changes");
    private final Button deleteButton = new Button("Delete");
    private final Button clearButton = new Button("New");

    public PlayersView(PlayerListController players, TournementController tournaments) {
        this.players = players;
        this.tournaments = tournaments;

        buildTable();
        setCenter(table);
        setRight(buildForm());
        setPadding(new Insets(10));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> showPlayer(selected));
        addButton.setOnAction(e -> onAdd());
        saveButton.setOnAction(e -> onSave());
        deleteButton.setOnAction(e -> onDelete());
        clearButton.setOnAction(e -> table.getSelectionModel().clearSelection());

        refresh();
    }

    private void buildTable() {
        TableColumn<Player, String> name = new TableColumn<>("Name");
        name.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        name.setPrefWidth(160);

        TableColumn<Player, Integer> rating = new TableColumn<>("Rating");
        rating.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getRating()));

        TableColumn<Player, Integer> age = new TableColumn<>("Age");
        age.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAge()));

        TableColumn<Player, String> description = new TableColumn<>("Description");
        description.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        description.setPrefWidth(250);

        table.getColumns().add(name);
        table.getColumns().add(rating);
        table.getColumns().add(age);
        table.getColumns().add(description);
        table.setPlaceholder(new Label("No players yet"));
    }

    private VBox buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Name"), nameField);
        grid.addRow(1, new Label("Rating"), ratingField);
        grid.addRow(2, new Label("Age"), ageField);
        grid.addRow(3, new Label("Description"), descriptionArea);
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefWidth(220);

        HBox buttons = new HBox(8, clearButton, addButton, saveButton, deleteButton);
        VBox form = new VBox(12, new Label("Player"), grid, buttons);
        form.setPadding(new Insets(0, 0, 0, 12));
        showPlayer(null);
        return form;
    }

    private void showPlayer(Player player) {
        boolean selected = player != null;
        nameField.setText(selected ? player.getName() : "");
        ratingField.setText(selected ? String.valueOf(player.getRating()) : "");
        ageField.setText(selected ? String.valueOf(player.getAge()) : "");
        descriptionArea.setText(selected && player.getDescription() != null ? player.getDescription() : "");
        addButton.setDisable(selected);
        saveButton.setDisable(!selected);
        deleteButton.setDisable(!selected);
    }

    private void onAdd() {
        try {
            Player player = players.addPlayer(nameField.getText(),
                    Dialogs.parseInt(ratingField.getText(), "Rating"),
                    Dialogs.parseInt(ageField.getText(), "Age"),
                    descriptionArea.getText());
            refresh();
            table.getSelectionModel().select(player);
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void onSave() {
        Player player = table.getSelectionModel().getSelectedItem();
        try {
            players.updatePlayer(player, nameField.getText(),
                    Dialogs.parseInt(ratingField.getText(), "Rating"),
                    Dialogs.parseInt(ageField.getText(), "Age"),
                    descriptionArea.getText());
            table.refresh();
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void onDelete() {
        Player player = table.getSelectionModel().getSelectedItem();
        if (!Dialogs.confirm("Delete " + player.getName() + "? They are also removed from every tournament.")) return;
        tournaments.removePlayerEverywhere(player);
        players.removePlayer(player);
        refresh();
    }

    @Override
    public void refresh() {
        table.getItems().setAll(players.getPlayers());
    }
}
