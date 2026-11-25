package be.uantwerpen.sd.project.games;

import java.util.Optional;

// Implements A facade pattern for the games
public class GameInterface {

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
