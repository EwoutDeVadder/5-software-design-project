package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.tournement.Tournament;
import be.uantwerpen.sd.project.tournement.TournementController;
import be.uantwerpen.sd.project.tournement.observers.LeaderChangeObserver;
import be.uantwerpen.sd.project.tournement.observers.LeaderboardObserver;
import be.uantwerpen.sd.project.tournement.observers.Observer;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Observers tab: pick a tournament and switch the two observers on or off.
 * While a box is ticked, that observer is registered on the tournament and updates live.
 */
public class ObserversView extends BorderPane implements Refreshable {
    private final TournementController controller;

    private final ComboBox<Tournament> tournamentBox = new ComboBox<>();
    private final CheckBox leaderboardCheck = new CheckBox("Live leaderboard");
    private final CheckBox leaderChangeCheck = new CheckBox("Leader change log");

    private final LeaderboardObserver leaderboard = new LeaderboardObserver();
    private final LeaderChangeObserver leaderChange = new LeaderChangeObserver();

    private Tournament observed;   // tournament the observers are currently registered on

    public ObserversView(TournementController controller) {
        this.controller = controller;

        tournamentBox.setCellFactory(v -> new TournamentCell());
        tournamentBox.setButtonCell(new TournamentCell());
        tournamentBox.setPromptText("Choose a tournament");

        HBox top = new HBox(12, new Label("Tournament"), tournamentBox, leaderboardCheck, leaderChangeCheck);
        top.setPadding(new Insets(0, 0, 10, 0));

        HBox center = new HBox(8, leaderboard, leaderChange);
        HBox.setHgrow(leaderboard, Priority.ALWAYS);
        HBox.setHgrow(leaderChange, Priority.ALWAYS);

        setTop(top);
        setCenter(center);
        setPadding(new Insets(10));

        tournamentBox.valueProperty().addListener((obs, old, t) -> switchTournament(t));
        leaderboardCheck.setOnAction(e -> toggle(leaderboardCheck, leaderboard, leaderboard::clear));
        leaderChangeCheck.setOnAction(e -> toggle(leaderChangeCheck, leaderChange, leaderChange::clear));
    }

    // moves the ticked observers from the old tournament to the new one
    private void switchTournament(Tournament next) {
        detach(leaderboard, leaderboard::clear);
        detach(leaderChange, leaderChange::clear);
        observed = next;
        if (leaderboardCheck.isSelected()) attach(leaderboard);
        if (leaderChangeCheck.isSelected()) attach(leaderChange);
    }

    private void toggle(CheckBox box, Observer observer, Runnable clear) {
        if (box.isSelected()) {
            if (observed == null) {
                box.setSelected(false);
                Dialogs.error("Choose a tournament first");
                return;
            }
            attach(observer);
        } else {
            detach(observer, clear);
        }
    }

    private void attach(Observer observer) {
        if (observed == null) return;                 // no tournament selected: nothing to observe
        controller.addObserver(observed, observer);   // the observer gets the current standings right away
    }

    private void detach(Observer observer, Runnable clear) {
        if (observed != null) controller.removeObserver(observed, observer);
        clear.run();
    }

    @Override
    public void refresh() {
        Tournament selected = tournamentBox.getValue();
        tournamentBox.getItems().setAll(controller.getTournaments());
        if (selected != null && tournamentBox.getItems().contains(selected)) {
            tournamentBox.setValue(selected);
        } else {
            tournamentBox.setValue(null);   // tournament was deleted: detaches the observers
        }
    }

    private static class TournamentCell extends ListCell<Tournament> {
        @Override
        protected void updateItem(Tournament t, boolean empty) {
            super.updateItem(t, empty);
            setText(empty || t == null ? null : t.getName());
        }
    }
}