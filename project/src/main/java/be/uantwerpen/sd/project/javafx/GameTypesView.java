package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;

/** Game types tab: select a game type and see its details. */
public class GameTypesView extends BorderPane implements Refreshable {
    private final TournementController controller;

    private final ListView<Game> list = new ListView<>();
    private final Label nameLabel = new Label();
    private final Label playersLabel = new Label();
    private final Label descriptionLabel = new Label();

    public GameTypesView(TournementController controller) {
        this.controller = controller;

        list.setCellFactory(v -> new GameCell());
        list.setPrefWidth(200);
        list.getSelectionModel().selectedItemProperty().addListener((obs, old, game) -> showGame(game));

        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(400);

        GridPane details = new GridPane();
        details.setHgap(12);
        details.setVgap(8);
        details.setPadding(new Insets(0, 0, 0, 12));
        details.addRow(0, new Label("Name"), nameLabel);
        details.addRow(1, new Label("Players per match"), playersLabel);
        details.addRow(2, new Label("Description"), descriptionLabel);

        setLeft(list);
        setCenter(details);
        setPadding(new Insets(10));
        refresh();
        list.getSelectionModel().selectFirst();
    }

    private void showGame(Game game) {
        if (game == null) {
            nameLabel.setText("");
            playersLabel.setText("");
            descriptionLabel.setText("");
            return;
        }
        nameLabel.setText(game.getName());
        playersLabel.setText(playerRange(game));
        descriptionLabel.setText(game.getDescription());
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
        if (selected != null) list.getSelectionModel().select(selected);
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
