package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;

import java.util.Arrays;
import java.util.Comparator;

public class NameSort extends Sort{

    public NameSort(Player[] players){
        super(players);
    }

    @Override
    public void sort(Player[] players) {
        Arrays.stream(players)
                .sorted(Comparator.comparing(Player::getName).reversed())
                .forEach(this::onStack);
    }
}
