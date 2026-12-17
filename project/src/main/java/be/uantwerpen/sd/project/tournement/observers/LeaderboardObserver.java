package be.uantwerpen.sd.project.tournement.observers;

import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.tournement.observers.Observer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Observer 1: shows the live ranking of a tournament and refreshes after every change in points. */
public class LeaderboardObserver extends VBox implements Observer {
    private final ListView<String> ranking = new ListView<>();

    public LeaderboardObserver() {
        super(8);
        ranking.setPlaceholder(new Label("Not observing a tournament"));
        VBox.setVgrow(ranking, Priority.ALWAYS);
        setPadding(new Insets(0, 8, 0, 0));
        getChildren().addAll(new Label("Live leaderboard"), ranking);
    }

    @Override
    public void update(Map<Player, Double> points) {
        // copy now: the map is a live view of the standings and update() may be called off the FX thread
        List<Map.Entry<Player, Double>> sorted = new ArrayList<>(points.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        List<String> lines = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<Player, Double> e = sorted.get(i);
            lines.add((i + 1) + ". " + e.getKey().getName() + "  -  " + e.getValue());
        }
        Platform.runLater(() -> ranking.getItems().setAll(lines));
    }

    /** Empties the list (used when the observer is detached). */
    public void clear() {
        Platform.runLater(() -> ranking.getItems().clear());
    }
}