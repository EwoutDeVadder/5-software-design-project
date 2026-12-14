package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.games.GameTypeController;
import be.uantwerpen.sd.project.tournement.TournementController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameTypeControllerUTest {

    private TournementController tournaments;
    private GameTypeController controller;

    @BeforeEach
    void setUp(){
        tournaments = new TournementController();
        controller = new GameTypeController(tournaments);
    }

    private Game monopoly(){
        return controller.createGameType("Monopoly", 2, 6, "Buy streets", 3, 0, 1);
    }

    @Test
    @DisplayName("Starts with Chess and Rummikub")
    void predefined(){
        List<String> names = controller.getGameTypes().stream().map(Game::getName).toList();
        assertEquals(List.of("Chess", "Rummikub"), names);
    }

    @Test
    @DisplayName("The list cannot be changed from outside")
    void listIsReadOnly(){
        assertThrows(UnsupportedOperationException.class,
                () -> controller.getGameTypes().add(Game.chess()));
    }

    @Test
    @DisplayName("Create: valid game type is added with all its fields")
    void create(){
        Game game = controller.createGameType("  Monopoly ", 2, 6, "  Buy streets ", 3, 0, 1);

        assertTrue(controller.getGameTypes().contains(game));
        assertEquals("Monopoly", game.getName());
        assertEquals(2, game.getPlayerMinCount());
        assertEquals(6, game.getPlayerMaxCount());
        assertEquals("Buy streets", game.getDescription());
        assertEquals(3, game.getPointsWin());
        assertEquals(0, game.getPointsLose());
        assertEquals(1, game.getPointsDraw());
    }

    @Test
    @DisplayName("Create: no description becomes an empty text")
    void createWithoutDescription(){
        Game game = controller.createGameType("Risk", 2, 6, null, 1, 0, 0);
        assertEquals("", game.getDescription());
    }

    @Test
    @DisplayName("Create: invalid values are refused and nothing is added")
    void createInvalid(){
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("", 2, 2, "", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType(null, 2, 2, "", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("chess", 2, 2, "", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("Solo", 1, 1, "", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("Risk", 4, 3, "", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("Risk", 2, 6, "", -1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("Risk", 2, 6, "", 1, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("Risk", 2, 6, "", 1, 0, 2));
        assertThrows(IllegalArgumentException.class, () -> controller.createGameType("Risk", 2, 6, "", 1, 1, 0.5));

        assertEquals(2, controller.getGameTypes().size());
    }

    @Test
    @DisplayName("Update: all fields are changed")
    void update(){
        Game game = monopoly();
        controller.updateGameType(game, "Monopoly Junior", 2, 4, "For kids", 2, 0, 1);

        assertEquals("Monopoly Junior", game.getName());
        assertEquals(4, game.getPlayerMaxCount());
        assertEquals("For kids", game.getDescription());
        assertEquals(2, game.getPointsWin());
    }

    @Test
    @DisplayName("Update: a game type may keep its own name")
    void updateKeepsName(){
        Game game = monopoly();
        assertDoesNotThrow(() -> controller.updateGameType(game, "MONOPOLY", 2, 6, "", 3, 0, 1));
    }

    @Test
    @DisplayName("Update: invalid values change nothing")
    void updateInvalid(){
        Game game = monopoly();
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(game, "Chess", 2, 6, "", 3, 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(game, "Monopoly", 6, 2, "", 3, 0, 1));

        assertEquals("Monopoly", game.getName());
        assertEquals(2, game.getPlayerMinCount());
        assertEquals(6, game.getPlayerMaxCount());
    }

    @Test
    @DisplayName("Update: unknown game type is refused")
    void updateUnknown(){
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(Game.chess(), "Chess 2", 2, 2, "", 1, 0, 0.5));
    }

    @Test
    @DisplayName("Delete: unused game type is removed")
    void delete(){
        Game game = monopoly();
        controller.deleteGameType(game);
        assertFalse(controller.getGameTypes().contains(game));
    }

    @Test
    @DisplayName("Delete: game type used by a tournament is refused")
    void deleteUsed(){
        Game chess = controller.getGameTypes().get(0);
        tournaments.createTournament("Club cup", "", chess, 3, LocalDate.now());

        assertThrows(IllegalStateException.class, () -> controller.deleteGameType(chess));
        assertTrue(controller.getGameTypes().contains(chess));
    }
}
