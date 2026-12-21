package be.uantwerpen.sd.project.games;

import be.uantwerpen.sd.project.tournement.TournementController;

import java.util.List;

public class GameTypeController {
    // Gametypes in singleton, controller vallidates/adds
    private final GameCatalog catalog = GameCatalog.getInstance();
    private final TournementController tournaments;

    public GameTypeController(TournementController tournaments){
        this.tournaments = tournaments;
    }

    public List<Game> getGameTypes(){
        return catalog.getGameTypes();
    }

    public Game createGameType(String name, int minPlayers, int maxPlayers, String description, double pointsWin, double pointsLose, double pointsDraw){
        validate(null, name, minPlayers, maxPlayers, pointsWin, pointsLose, pointsDraw);
        Game game = new Game(name.strip(), minPlayers, maxPlayers, description, pointsWin, pointsLose, pointsDraw);
        catalog.add(game);
        return game;
    }

    public void updateGameType(Game game, String name, int minPlayers, int maxPlayers, String description, double pointsWin, double pointsLose, double pointsDraw){
        if (!catalog.contains(game)) throw new IllegalArgumentException("Unknown game type");
        validate(game, name, minPlayers, maxPlayers, pointsWin, pointsLose, pointsDraw);
        game.setName(name.strip());
        game.setMinPlayers(minPlayers);
        game.setMaxPlayers(maxPlayers);
        game.setDescription(description);
        game.setPointsWin(pointsWin);
        game.setPointsLose(pointsLose);
        game.setPointsDraw(pointsDraw);
    }

    public void deleteGameType(Game game){
        if (tournaments.isGameTypeUsed(game))
            throw new IllegalStateException(game.getName() + " is still used by a tournament");
        catalog.remove(game);
    }

    private void validate(Game self, String name, int minPlayers, int maxPlayers, double pointsWin, double pointsLose, double pointsDraw){
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be empty");
        for (Game other : catalog.getGameTypes()) {
            if (other != self && other.getName().equalsIgnoreCase(name.strip()))
                throw new IllegalArgumentException("A game type called " + other.getName() + " already exists");
        }
        if (minPlayers < 2)
            throw new IllegalArgumentException("A match needs at least 2 players");
        if (maxPlayers < minPlayers)
            throw new IllegalArgumentException("Max players cannot be lower than min players");
        if (pointsWin < 0 || pointsLose < 0 || pointsDraw < 0)
            throw new IllegalArgumentException("Points cannot be negative");
        if (pointsWin < pointsDraw || pointsDraw < pointsLose)
            throw new IllegalArgumentException("Points must be: win ≥ draw ≥ lose");
    }
}
