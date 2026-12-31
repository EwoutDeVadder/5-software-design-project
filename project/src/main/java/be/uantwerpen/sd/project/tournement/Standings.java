package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.players.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Standings {

    private final Map<Player, Double> points = new LinkedHashMap<>();

    public void addPlayer(Player player) {
        if (this.contains(player)) throw new IllegalArgumentException("Player already in standings");
        points.put(player, 0.0);
    }

    public void removePlayer(Player player) {
        if (!this.contains(player)) throw new IllegalArgumentException("Player not in standings");
        points.remove(player);
    }

    public boolean contains(Player player) {
        return points.containsKey(player);
    }

    public void addPoints(Player player, double amount) {
        if (!this.contains(player)) throw new IllegalArgumentException("Player not in standings");
        points.merge(player, amount, Double::sum);
    }

    public double getPoints(Player player) {
        if (!this.contains(player)) throw new IllegalArgumentException("Player not in standings");
        return points.get(player);
    }

    public List<Player> getRanking() {
        List<Player> ranking = new ArrayList<>(points.keySet());
        ranking.sort((a, b) -> Double.compare(points.get(b), points.get(a)));
        return ranking;
    }

    public Map<Player, Double> getAllPoints() {
        return Collections.unmodifiableMap(points);
    }

    public void reset() {
        points.replaceAll((player, score) -> 0.0);
    }

    public int size() {
        return points.size();
    }
}
