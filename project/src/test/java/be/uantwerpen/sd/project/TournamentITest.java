package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.games.GameTypeController;
import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.tournement.Standings;
import be.uantwerpen.sd.project.tournement.TournementController;
import be.uantwerpen.sd.project.tournement.Tournament;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

// Integration test: full chess tournament
public class TournamentITest {

    private Player player(String name, int rating){
        Player p = new Player();
        p.setName(name);
        p.setRating(rating);
        return p;
    }

    @Test
    @DisplayName("Play a full chess tournament: pairings, results, points, ranking and observers")
    void playFullTournament(){
        // setup controllers
        TournementController controller = new TournementController();
        GameTypeController gameTypes = new GameTypeController(controller);

        Game chess = null;
        for (Game g : gameTypes.getGameTypes()) {
            if (g.getName().equals("Chess"))
                chess = g;
        }

        Tournament tournament = controller.createTournament("test tournament", "test test", chess, 2, LocalDate.of(2026, 12, 18));

        Player p1 = player("P1", 100);
        Player p2 = player("P2", 200);
        Player p3 = player("P3", 300);
        Player p4 = player("P4", 400);
        controller.addPlayer(tournament, p1);
        controller.addPlayer(tournament, p2);
        controller.addPlayer(tournament, p3);
        controller.addPlayer(tournament, p4);


        List<Map<Player, Double>> updates = new ArrayList<>();
        controller.addObserver(tournament, points -> updates.add(new HashMap<>(points)));
        int updatesBeforePlaying = updates.size();

        String manual = null;
        for (String name : controller.getStrategyNames()) {
            if (name.startsWith("Manual"))
                manual = name;
        }


        // Round 1: pairing via rating {P4, P3} + {P2, P1}
        List<Set<Player>> round1 = controller.makePairings(tournament);
        assertEquals(List.of(Set.of(p4, p3), Set.of(p2, p1)), round1);
        assertEquals(1, tournament.getCurrentRound());

        // Lowest rated winner wins
        controller.setWinnerPrompt(candidates ->
                candidates.stream().min(Comparator.comparingInt(Player::getRating)).orElseThrow());
        List<Player> winners1 = controller.playBrackets(tournament, manual);

        assertEquals(List.of(p3, p1), winners1);
        Standings standings = tournament.getStandings();
        assertEquals(1.0, standings.getPoints(p3));
        assertEquals(1.0, standings.getPoints(p1));
        assertEquals(0.0, standings.getPoints(p4));
        assertEquals(0.0, standings.getPoints(p2));

        // standings in observer
        assertEquals(updatesBeforePlaying + 1, updates.size());
        assertEquals(Map.of(p1, 1.0, p2, 0.0, p3, 1.0, p4, 0.0), updates.get(updates.size() - 1));

        // Round 2: pairing on score {P3, P1} + {P4, P2}
        List<Set<Player>> round2 = controller.makePairings(tournament);
        assertEquals(List.of(Set.of(p3, p1), Set.of(p4, p2)), round2);
        assertEquals(2, tournament.getCurrentRound());

        // winners of round 2
        controller.setWinnerPrompt(candidates -> {
            if (candidates.contains(p4))
                return p4;
            return null;
        });
        List<Player> winners2 = controller.playBrackets(tournament, manual);
        assertNull(winners2.get(0));
        assertEquals(p4, winners2.get(1));

        assertEquals(1.5, standings.getPoints(p3));
        assertEquals(1.5, standings.getPoints(p1));
        assertEquals(1.0, standings.getPoints(p4));
        assertEquals(0.0, standings.getPoints(p2));

        // end scores
        // end ranking: P1 and P3 share first place, then P4, then P2
        List<Player> ranking = standings.getRanking();
        List<Player> topTwo = ranking.subList(0, 2);
        assertTrue(topTwo.contains(p1));
        assertTrue(topTwo.contains(p3));
        assertEquals(p4, ranking.get(2));
        assertEquals(p2, ranking.get(3));

        // tournament has only 2 rounds, a third pairing must fail
        assertThrows(IllegalStateException.class, () -> controller.makePairings(tournament));
    }
}
