package be.uantwerpen.sd.project.tournement.observers;

import be.uantwerpen.sd.project.players.Player;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Observer 2: writes a line to a log every time the first place changes hands (or becomes shared). */
public class LeaderChangeObserver extends VBox implements Observer {
    private final ListView<String> log = new ListView<>();
    private Set<Player> currentLeaders = Set.of();

    public LeaderChangeObserver() {
        super(8);
        log.setPlaceholder(new Label("No leader changes yet"));
        VBox.setVgrow(log, Priority.ALWAYS);
        setPadding(new Insets(0, 0, 0, 8));
        getChildren().addAll(new Label("Leader changes"), log);
    }

    @Override
    public void update(Map<Player, Double> points) {
        double max = points.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        // nobody leads until somebody has scored
        Set<Player> leaders = max <= 0
                ? Set.of()
                : points.entrySet().stream()
                  .filter(e -> e.getValue() == max)
                  .map(Map.Entry::getKey)
                  .collect(Collectors.toSet());

        if (leaders.equals(currentLeaders)) return;   // same leader(s): nothing to report
        currentLeaders = leaders;
        if (leaders.isEmpty()) return;

        String names = leaders.stream().map(Player::getName).sorted().collect(Collectors.joining(", "));
        String message = (leaders.size() == 1 ? "New leader: " : "Shared lead: ") + names + " (" + max + " pts)";
        Platform.runLater(() -> log.getItems().add(message));
    }

    /** Forgets the history (used when the observer is detached). */
    public void clear() {
        currentLeaders = Set.of();
        Platform.runLater(() -> log.getItems().clear());
    }
}