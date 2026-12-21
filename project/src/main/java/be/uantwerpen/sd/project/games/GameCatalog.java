package be.uantwerpen.sd.project.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


//Singleton: list/catalog of games
// only 1 exists because multiple could clash with each other
public class GameCatalog {

    private static volatile GameCatalog instance;

    private final List<Game> gameTypes = new ArrayList<>();

    private GameCatalog() {
        gameTypes.add(Game.chess());
        gameTypes.add(Game.rummikub());
    }


    public static GameCatalog getInstance() {
        if (instance == null) {
            synchronized (GameCatalog.class) {
                if (instance == null) {
                    instance = new GameCatalog();
                }
            }
        }
        return instance;
    }

    public List<Game> getGameTypes() {
        return Collections.unmodifiableList(gameTypes);
    }

    public boolean contains(Game game) {
        return gameTypes.contains(game);
    }

    void add(Game game) {
        gameTypes.add(game);
    }

    void remove(Game game) {
        gameTypes.remove(game);
    }
}
