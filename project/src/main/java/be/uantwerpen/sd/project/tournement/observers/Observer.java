package be.uantwerpen.sd.project.tournement.observers;

import be.uantwerpen.sd.project.players.Player;

import java.util.Map;

public interface Observer {
    void update(Map<Player, Double> players);
}
