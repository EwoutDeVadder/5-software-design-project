package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;

import java.util.Arrays;
import java.util.Comparator;

public class RatingSort extends Sort {

    public RatingSort(Player[] players) {
        super(players);
    }

    @Override
    public void sort(Player[] players) {
        Arrays.stream(players)
                .sorted(Comparator.comparingInt(Player::getRating))
                .forEach(this::onStack);
    }
}
