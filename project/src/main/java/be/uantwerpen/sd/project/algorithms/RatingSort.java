package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;
import javafx.util.Pair;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class RatingSort extends Sort {

    public RatingSort(Player[] players) {
        super(players);
    }
    public RatingSort(List<Pair<Player, Double>> players) {
        super(players);
    }

    @Override
    public void sort(Player[] players) {
        Arrays.stream(players)
                .sorted(Comparator.comparingInt(Player::getRating))
                .forEach(this::onStack);
    }
}
