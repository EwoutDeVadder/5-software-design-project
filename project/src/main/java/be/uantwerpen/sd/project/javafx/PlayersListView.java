package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.players.PlayerController;
import be.uantwerpen.sd.project.players.PlayerListController;
import be.uantwerpen.sd.project.players.PlayerView;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Players tab: the table with all players (PlayerListController) next to the form of one player.
 * That form is the MVC triple Player - PlayerView - PlayerController.
 */
public class PlayersListView extends BorderPane implements Refreshable {
    private final PlayerListController players;
    private final TournementController tournaments;

    private final TableView<Player> table = new TableView<>();

    // MVC of one player: the selected player is the model
    private final PlayerView playerView = new PlayerView();
    private final PlayerController playerController = new PlayerController(null, playerView);

    private final Button newButton = new Button("New");
    private final Button addButton = new Button("Add");
    private final Button deleteButton = new Button("Delete");

    public PlayersListView(PlayerListController players, TournementController tournaments) {
        this.players = players;
        this.tournaments = tournaments;

        buildTable();
        setCenter(table);
        setRight(buildForm());
        setPadding(new Insets(10));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> select(selected));
        playerController.setOnSaved(table::refresh);
        newButton.setOnAction(e -> table.getSelectionModel().clearSelection());
        addButton.setOnAction(e -> onAdd());
        deleteButton.setOnAction(e -> onDelete());

        refresh();
        select(null);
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
        VBox form = new VBox(12, playerView, new HBox(8, newButton, addButton, deleteButton));
        form.setPadding(new Insets(0, 0, 0, 12));
        return form;
    }

    // the selected player becomes the model of the PlayerController
    private void select(Player player) {
        playerController.setModel(player);
        addButton.setDisable(player != null);
        deleteButton.setDisable(player == null);
    }

    private void onAdd() {
        try {
            Player player = players.addPlayer(playerView.getNameInput(),
                    Dialogs.parseInt(playerView.getRatingInput(), "Rating"),
                    Dialogs.parseInt(playerView.getAgeInput(), "Age"),
                    playerView.getDescriptionInput());
            refresh();
            table.getSelectionModel().select(player);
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
        Player selected = table.getSelectionModel().getSelectedItem();
        table.getItems().setAll(players.getPlayers());
        if (selected != null && table.getItems().contains(selected)) table.getSelectionModel().select(selected);
    }
}
