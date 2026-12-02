package be.uantwerpen.sd.project.games;

import be.uantwerpen.sd.project.players.Player;

import java.util.Optional;
import java.util.Set;

// Implements A facade pattern for the games
public class GameInterface {

    private static volatile GameInterface Instance;
    private GameInterface() {}

    public static GameInterface getInstance() {
        if (Instance == null) {
            synchronized (GameInterface.class) {
                if(Instance == null) {
                    Instance = new GameInterface();
                }
            }
        }
        return Instance;
    }

    public Game createGame(String gameName){
        switch(gameName.toLowerCase().strip()){
            case "chess":
                return new Chess();
            case "rummikub":
                return new Rummikub();
            default:
                return null;
        }
    }

    public Player playGame(Game game, Set<Player> bracket){
        return game.playGame(bracket);
    }

    public String name(Game game){
        return game.getName();
    }

    public String description(Game game){
        return game.getDescription();
    }

    public int maxPlayerCount(Game game){
        return game.getPlayerMaxCount();
    }

    public int minPlayerCount(Game game){
        return game.getPlayerMinCount();
    }

    public int playerCountRange(Game game){
        return game.getPlayerMaxCount() - game.getPlayerMinCount();
    }

    public double getScoring(Game game){
        return game.scoring();
    }
}
