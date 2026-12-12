package be.uantwerpen.sd.project.players;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Keeps the list of all known players and validates changes coming from the GUI. */
public class PlayerListController {
    private final List<Player> players = new ArrayList<>();

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player addPlayer(String name, int rating, int age, String description) {
        validate(name, rating, age);
        Player player = new Player();
        fill(player, name, rating, age, description);
        players.add(player);
        return player;
    }

    public void updatePlayer(Player player, String name, int rating, int age, String description) {
        if (!players.contains(player)) throw new IllegalArgumentException("Unknown player");
        validate(name, rating, age);
        fill(player, name, rating, age, description);
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }

    private void validate(String name, int rating, int age) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        if (rating < 0) throw new IllegalArgumentException("Rating cannot be negative");
        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
    }

    private void fill(Player player, String name, int rating, int age, String description) {
        player.setName(name.strip());
        player.setRating(rating);
        player.setAge(age);
        player.setDescription(description == null ? "" : description.strip());
    }
}
