package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;
import javafx.util.Pair;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class NameSort extends Sort{

    public NameSort(Player[] players){
        super(players);
    }

    public NameSort(List<Pair<Player, Double>> players){
        super(players);
    }

    @Override
    public void sort(Player[] players) {
        Arrays.stream(players)
                .sorted(Comparator.comparing(Player::getName).reversed())
                .forEach(this::onStack);
    }
}
