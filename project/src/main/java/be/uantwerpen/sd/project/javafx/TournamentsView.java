package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.games.GameTypeController;
import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.players.PlayerListController;
import be.uantwerpen.sd.project.tournement.Standings;
import be.uantwerpen.sd.project.tournement.Tournament;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Tournaments tab: list of tournaments, their details, their players, the pairings, playing the rounds and the standings. */
public class TournamentsView extends BorderPane implements Refreshable {
    private final TournementController controller;
    private final PlayerListController players;
    private final GameTypeController gameTypes;

    // list
    private final ListView<Tournament> list = new ListView<>();
    private final Button newButton = new Button("New");
    private final Button deleteButton = new Button("Delete");

    // details form
    private final TextField nameField = new TextField();
    private final ComboBox<Game> gameBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final Spinner<Integer> roundsSpinner = new Spinner<>(1, 99, 1);
    private final TextArea descriptionArea = new TextArea();
    private final Button createButton = new Button("Create");
    private final Button saveButton = new Button("Save changes");

    // players of the tournament
    private final Label infoLabel = new Label();
    private final ListView<Player> registered = new ListView<>();
    private final ComboBox<Player> availableBox = new ComboBox<>();
    private final Button addPlayerButton = new Button("Add");
    private final Button removePlayerButton = new Button("Remove selected");

    // pairings and playing
    private final Button pairingsButton = new Button("Make pairings");
    private final ComboBox<String> strategyBox = new ComboBox<>();
    private final Button playButton = new Button("Play round");
    private final TextArea pairingsArea = new TextArea();

    // standings (scores), visible during and after the tournament
    private final Label standingsInfo = new Label();
    private final TableView<StandingRow> standingsTable = new TableView<>();

    public TournamentsView(TournementController controller, PlayerListController players,
                           GameTypeController gameTypes) {
        this.controller = controller;
        this.players = players;
        this.gameTypes = gameTypes;

        setLeft(buildList());
        setCenter(buildDetails());
        setPadding(new Insets(10));

        list.getSelectionModel().selectedItemProperty().addListener((obs, old, t) -> showTournament(t));
        newButton.setOnAction(e -> list.getSelectionModel().clearSelection());
        deleteButton.setOnAction(e -> onDelete());
        createButton.setOnAction(e -> onCreate());
        saveButton.setOnAction(e -> onSave());
        addPlayerButton.setOnAction(e -> onAddPlayer());
        removePlayerButton.setOnAction(e -> onRemovePlayer());
        pairingsButton.setOnAction(e -> onPairings());
        playButton.setOnAction(e -> onPlay());

        refresh();
        showTournament(null);
    }

    private VBox buildList() {
        list.setCellFactory(v -> new ListCell<>() {
            @Override
            protected void updateItem(Tournament t, boolean empty) {
                super.updateItem(t, empty);
                setText(empty || t == null ? null : t.getName() + " (" + t.getGameType().getName() + ")");
            }
        });
        list.setPlaceholder(new Label("No tournaments yet"));
        list.setPrefWidth(220);
        VBox.setVgrow(list, Priority.ALWAYS);

        VBox box = new VBox(8, new Label("Tournaments"), list, new HBox(8, newButton, deleteButton));
        box.setPadding(new Insets(0, 12, 0, 0));
        return box;
    }

    private ScrollPane buildDetails() {
        gameBox.setCellFactory(v -> new GameTypesView.GameCell());
        gameBox.setButtonCell(new GameTypesView.GameCell());
        roundsSpinner.setEditable(true);
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Name"), nameField);
        form.addRow(1, new Label("Game type"), gameBox);
        form.addRow(2, new Label("Date"), datePicker);
        form.addRow(3, new Label("Rounds"), roundsSpinner);
        form.addRow(4, new Label("Description"), descriptionArea);

        availableBox.setCellFactory(v -> new PlayerCell());
        availableBox.setButtonCell(new PlayerCell());
        availableBox.setPromptText("Choose a player");
        registered.setCellFactory(v -> new PlayerCell());
        registered.setPrefHeight(180);
        registered.setPlaceholder(new Label("No players in this tournament"));

        // the controller knows which strategies exist; the view only shows their names
        strategyBox.getItems().setAll(controller.getStrategyNames());
        strategyBox.setPromptText("Choose a strategy");
        strategyBox.getSelectionModel().selectFirst();

        pairingsArea.setEditable(false);
        pairingsArea.setPrefRowCount(8);

        buildStandingsTable();

        HBox playRow = new HBox(8, new Label("Strategy"), strategyBox, playButton);
        playRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12,
                section("Details"), form, new HBox(8, createButton, saveButton),
                new Separator(),
                section("Players"), infoLabel, registered,
                new HBox(8, availableBox, addPlayerButton, removePlayerButton),
                new Separator(),
                section("Pairings"), pairingsButton, playRow, pairingsArea,
                new Separator(),
                section("Standings"), standingsInfo, standingsTable);
        content.setPadding(new Insets(0, 8, 8, 0));

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private void buildStandingsTable() {
        TableColumn<StandingRow, String> rank = new TableColumn<>("Rank");
        rank.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().rank())));
        rank.setPrefWidth(60);

        TableColumn<StandingRow, String> name = new TableColumn<>("Player");
        name.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        name.setPrefWidth(200);

        TableColumn<StandingRow, String> rating = new TableColumn<>("Rating");
        rating.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().rating())));
        rating.setPrefWidth(80);

        TableColumn<StandingRow, String> points = new TableColumn<>("Points");
        points.setCellValueFactory(c -> new SimpleStringProperty(formatPoints(c.getValue().points())));
        points.setPrefWidth(80);

        standingsTable.getColumns().add(rank);
        standingsTable.getColumns().add(name);
        standingsTable.getColumns().add(rating);
        standingsTable.getColumns().add(points);
        standingsTable.setPlaceholder(new Label("No players in this tournament"));
        standingsTable.setPrefHeight(220);
    }

    private static Label section(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        return label;
    }

    private void showTournament(Tournament t) {
        boolean selected = t != null;
        nameField.setText(selected ? t.getName() : "");
        gameBox.setValue(selected ? t.getGameType() : null);
        datePicker.setValue(selected ? t.getDate() : LocalDate.now());
        roundsSpinner.getValueFactory().setValue(selected ? t.getNumberOfRounds() : 1);
        descriptionArea.setText(selected && t.getDescription() != null ? t.getDescription() : "");

        createButton.setDisable(selected);
        saveButton.setDisable(!selected);
        deleteButton.setDisable(!selected);
        registered.setDisable(!selected);
        availableBox.setDisable(!selected);
        addPlayerButton.setDisable(!selected);
        removePlayerButton.setDisable(!selected);

        showPlayers(t);
        showPairings(t);
        showStandings(t);
    }

    private void showPlayers(Tournament t) {
        if (t == null) {
            infoLabel.setText("Create or select a tournament to manage its players.");
            registered.getItems().clear();
            availableBox.getItems().clear();
            return;
        }
        List<Player> inTournament = t.getPlayers();
        registered.getItems().setAll(inTournament);
        availableBox.getItems().setAll(players.getPlayers().stream()
                .filter(p -> !inTournament.contains(p))
                .sorted(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER))
                .toList());

        Game game = t.getGameType();
        infoLabel.setText(t.getNumberOfPlayers() + " players · " + game.getName()
                + " is played with " + GameTypesView.playerRange(game) + " players per match · "
                + t.getNumberOfRounds() + " round(s) on " + t.getDate());
    }

    /** Shows pairings that are waiting to be played (if any) and sets the state of the buttons. */
    private void showPairings(Tournament t) {
        boolean pending = t != null && t.hasUnplayedPairings();
        pairingsArea.setText(pending ? describe(t, t.getBrackets(), null) : "");
        pairingsButton.setDisable(t == null);
        strategyBox.setDisable(t == null);
        playButton.setDisable(!pending);   // only a round with pairings can be played
    }

    /** Fills the standings table: most points first, equal points share a rank. */
    private void showStandings(Tournament t) {
        if (t == null) {
            standingsInfo.setText("Create or select a tournament to see its standings.");
            standingsTable.getItems().clear();
            return;
        }
        Standings standings = t.getStandings();
        List<StandingRow> rows = new ArrayList<>();
        int rank = 0;
        int position = 0;
        double previousPoints = Double.NaN;
        for (Player player : standings.getRanking()) {
            position++;
            double points = standings.getPoints(player);
            if (position == 1 || Double.compare(points, previousPoints) != 0) rank = position;
            previousPoints = points;
            rows.add(new StandingRow(rank, player.getName(), player.getRating(), points));
        }
        standingsTable.getItems().setAll(rows);

        int played = t.hasUnplayedPairings() ? t.getCurrentRound() - 1 : t.getCurrentRound();
        standingsInfo.setText("After " + played + " of " + t.getNumberOfRounds() + " round(s) played");
    }

    /** One line per match; with winners the result is added behind each match. */
    private static String describe(Tournament t, List<Set<Player>> brackets, List<Player> winners) {
        StringBuilder text = new StringBuilder();
        text.append("Round ").append(t.getCurrentRound())
                .append(" of ").append(t.getNumberOfRounds()).append('\n');
        for (int i = 0; i < brackets.size(); i++) {
            text.append("Match ").append(i + 1).append(": ");
            text.append(String.join("  vs  ", brackets.get(i).stream()
                    .sorted(Comparator.comparingInt(Player::getRating).reversed())
                    .map(p -> p.getName() + " (" + p.getRating() + ")")
                    .toList()));
            if (winners != null) {
                Player winner = winners.get(i);
                text.append("   →   ")
                        .append(winner == null ? "draw" : "winner: " + winner.getName());
            }
            text.append('\n');
        }
        return text.toString();
    }

    // 1.0 -> "1", 0.5 -> "0.5"
    private static String formatPoints(double points) {
        return points == Math.rint(points) ? String.valueOf((long) points) : String.valueOf(points);
    }

    private Tournament selected() {
        return list.getSelectionModel().getSelectedItem();
    }

    private int rounds() {
        // commit text typed into the spinner that was not confirmed with Enter
        String text = roundsSpinner.getEditor().getText();
        return Dialogs.parseInt(text, "Rounds");
    }

    private void onCreate() {
        try {
            Tournament t = controller.createTournament(nameField.getText(), descriptionArea.getText(),
                    gameBox.getValue(), rounds(), datePicker.getValue());
            refresh();
            list.getSelectionModel().select(t);
        } catch (IllegalArgumentException | IllegalStateException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void onSave() {
        Tournament t = selected();
        try {
            controller.updateTournament(t, nameField.getText(), descriptionArea.getText(),
                    gameBox.getValue(), rounds(), datePicker.getValue());
            list.refresh();
            showTournament(t);
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void onDelete() {
        Tournament t = selected();
        if (!Dialogs.confirm("Delete tournament " + t.getName() + "?")) return;
        controller.deleteTournament(t);
        refresh();
    }

    private void onAddPlayer() {
        Player player = availableBox.getValue();
        if (player == null) return;
        controller.addPlayer(selected(), player);
        showPlayers(selected());
        showPairings(selected());   // unplayed pairings were thrown away by the tournament
        showStandings(selected());
    }

    private void onRemovePlayer() {
        Player player = registered.getSelectionModel().getSelectedItem();
        if (player == null) return;
        controller.removePlayer(selected(), player);
        showPlayers(selected());
        showPairings(selected());
        showStandings(selected());
    }

    private void onPairings() {
        Tournament t = selected();
        try {
            List<Set<Player>> brackets = controller.makePairings(t);
            pairingsArea.setText(describe(t, brackets, null));
            playButton.setDisable(false);
            showStandings(t);   // the "rounds played" text changes when a new round is started
        } catch (IllegalArgumentException | IllegalStateException e) {
            showPairings(t);
            Dialogs.error("Cannot make pairings: " + e.getMessage());
        }
    }

    private void onPlay() {
        Tournament t = selected();
        try {
            List<Set<Player>> brackets = t.getBrackets();   // the brackets that are about to be played
            List<Player> winners = controller.playBrackets(t, strategyBox.getValue());
            pairingsArea.setText(describe(t, brackets, winners));
            playButton.setDisable(true);   // this round is done; "Make pairings" starts the next one
            showStandings(t);              // the points of this round are now in the standings
        } catch (IllegalArgumentException | IllegalStateException e) {
            Dialogs.error("Cannot play the round: " + e.getMessage());
        }
    }

    @Override
    public void refresh() {
        Tournament current = selected();
        list.getItems().setAll(controller.getTournaments());
        gameBox.getItems().setAll(gameTypes.getGameTypes());
        if (current != null && list.getItems().contains(current)) {
            list.getSelectionModel().select(current);
            showPlayers(current);
            showStandings(current);
        } else {
            list.getSelectionModel().clearSelection();
        }
    }

    /** One line of the standings table. */
    private record StandingRow(int rank, String name, int rating, double points) {}

    private static class PlayerCell extends ListCell<Player> {
        @Override
        protected void updateItem(Player p, boolean empty) {
            super.updateItem(p, empty);
            setText(empty || p == null ? null : p.getName() + " (" + p.getRating() + ")");
        }
    }
}