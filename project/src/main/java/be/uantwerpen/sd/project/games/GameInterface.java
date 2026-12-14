package be.uantwerpen.sd.project.games;

// Thread-safe singleton that hands out the predefined game types
public class GameInterface {

    private static volatile GameInterface instance;
    private GameInterface() {}

    public static GameInterface getInstance() {
        if (instance == null) {
            synchronized (GameInterface.class) {
                if (instance == null) {
                    instance = new GameInterface();
                }
            }
        }
        return instance;
    }

    public Game createGame(String gameName){
        switch (gameName.toLowerCase().strip()) {
            case "chess":
                return Game.chess();
            case "rummikub":
                return Game.rummikub();
            default:
                throw new IllegalArgumentException("Unknown game type: " + gameName);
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
}
