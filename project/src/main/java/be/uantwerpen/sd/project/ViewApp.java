package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.games.GameTypeController;
import be.uantwerpen.sd.project.javafx.TournamentApplication;
import be.uantwerpen.sd.project.players.PlayerListController;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ViewApp extends Application {

    @Override
    public void start(Stage stage) {
        PlayerListController players = new PlayerListController();
        TournementController tournaments = new TournementController();
        GameTypeController gameTypes = new GameTypeController(tournaments);
        addSampleData(players);

        TournamentApplication app = new TournamentApplication(tournaments, players, gameTypes);
        Scene scene = new Scene(app, 1000, 650);   // content, width, height

        stage.setTitle("Tournament Manager");
        stage.setScene(scene);
        stage.show();
    }

    // a few players so the app is not empty at startup
    private static void addSampleData(PlayerListController players) {
        players.addPlayer("Ewout", 700, 50, "");
        players.addPlayer("Anna", 1500, 24, "");
        players.addPlayer("Bram", 1320, 31, "");
        players.addPlayer("Chloë", 1810, 19, "");
        players.addPlayer("Daan", 1100, 42, "");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
