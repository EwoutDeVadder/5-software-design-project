package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.games.GameTypeController;
import be.uantwerpen.sd.project.players.PlayerListController;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;

/** Main window: one tab per screen. Every tab reloads its data when it is opened. */
public class TournamentApplication extends BorderPane {

    public TournamentApplication(TournementController tournaments, PlayerListController players,
                                 GameTypeController gameTypes) {
        // the controller can now ask the user for a match winner through a pop-up
        tournaments.setWinnerPrompt(Dialogs::choosePlayer);

        TabPane tabs = new TabPane(
                tab("Players", new PlayersListView(players, tournaments)),
                tab("Game types", new GameTypesView(gameTypes)),
                tab("Tournaments", new TournamentsView(tournaments, players, gameTypes)),
                tab("Observers", new ObserversView(tournaments)));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        setCenter(tabs);
    }

    private static <V extends javafx.scene.Node & Refreshable> Tab tab(String title, V view) {
        Tab tab = new Tab(title, view);
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) view.refresh();
        });
        return tab;
    }
}