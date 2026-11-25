package be.uantwerpen.sd.project.games;

import javafx.util.Pair;

public abstract class Game {
    private final String name;
    private final Pair<Integer, Integer> playerCount;
    private final String description;

    public Game(String name, Pair<Integer, Integer> playerCount, String description){
        this.name = name;
        this.playerCount = new Pair<>(playerCount.getKey(),playerCount.getValue());
        this.description = description;
    }

    // second constructor because not each game has a range
    public Game(String name, int playerCount, String description){
        this.name = name;
        this.playerCount = new Pair<>(playerCount,playerCount);
        this.description = description;
    }

    public double scoring(){
        return 0.0;
    }

    public String getName(){
        return name;
    }

    public int getPlayerMinCount(){
        return playerCount.getKey();
    }

    public int getPlayerMaxCount(){
        return playerCount.getValue();
    }

    public String getDescription(){
        return description;
    }
}
