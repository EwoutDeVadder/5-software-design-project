package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.games.Chess;
import be.uantwerpen.sd.project.games.Rummikub;
import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.tournement.Builder;
import be.uantwerpen.sd.project.tournement.Pairing;
import be.uantwerpen.sd.project.tournement.Tournament;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PairingUTest {

    private final Pairing pairing = new Pairing();

    // spelers met rating 100, 200, 300, ...
    private List<Player> players(int count){
        List<Player> players = new ArrayList<>();
        for (int i = 1; i <= count; i++){
            Player p = new Player();
            p.setName("P" + i);
            p.setRating(i * 100);
            players.add(p);
        }
        return players;
    }

    private List<Integer> sizes(List<Set<Player>> brackets){
        return brackets.stream().map(Set::size).toList();
    }

    @Test
    @DisplayName("Chess, 4 players: 2 brackets of 2")
    void chessEven(){
        assertEquals(List.of(2, 2), sizes(pairing.makeBrackets(players(4), new Chess())));
    }

    @Test
    @DisplayName("Chess, 5 players: can't be divided -> exception")
    void chessOdd(){
        assertThrows(IllegalArgumentException.class,
                () -> pairing.makeBrackets(players(5), new Chess()));
    }

    @Test
    @DisplayName("Every player is placed in exactly one bracket")
    void everyonePlaced(){
        List<Player> players = players(9);
        List<Set<Player>> brackets = pairing.makeBrackets(players, new Rummikub());

        for (Player p : players) {
            assertEquals(1, brackets.stream().filter(b -> b.contains(p)).count());
        }
    }

    @Test
    @DisplayName("Brackets are grouped by rating, highest first")
    void groupedByRating(){
        List<Player> players = players(4);
        List<Set<Player>> brackets = pairing.makeBrackets(players, new Chess());

        assertEquals(Set.of(players.get(3), players.get(2)), brackets.get(0));
        assertEquals(Set.of(players.get(1), players.get(0)), brackets.get(1));
    }

    @Test
    @DisplayName("Rummikub (2-4), 5 players: 3 + 2 instead of 4 + 1")
    void rummikubFive(){
        assertEquals(List.of(3, 2), sizes(pairing.makeBrackets(players(5), new Rummikub())));
    }

    @Test
    @DisplayName("Rummikub (2-4), 9 players: 3 + 3 + 3")
    void rummikubNine(){
        assertEquals(List.of(3, 3, 3), sizes(pairing.makeBrackets(players(9), new Rummikub())));
    }

    @Test
    @DisplayName("Rummikub (2-4), 8 players: 4 + 4")
    void rummikubEight(){
        assertEquals(List.of(4, 4), sizes(pairing.makeBrackets(players(8), new Rummikub())));
    }

    private Tournament chessTournament(List<Player> players){
        Builder builder = new Builder().name("Test").gameType(new Chess()).numberOfRounds(3);
        for (Player p : players) builder.addPlayer(p);
        return builder.build();
    }

    @Test
    @DisplayName("Round 1: paired on rating")
    void roundOneOnRating(){
        List<Player> players = players(4);
        Tournament t = chessTournament(players);
        t.getStandings().addPoints(players.get(0), 1.0); // punten tellen nog niet in ronde 1

        List<Set<Player>> brackets = pairing.makeBrackets(t, 1);

        assertEquals(Set.of(players.get(3), players.get(2)), brackets.get(0));
    }

    @Test
    @DisplayName("Round 2: paired on points, not on rating")
    void roundTwoOnPoints(){
        List<Player> players = players(4);
        Tournament t = chessTournament(players);
        // de twee laagst gerate spelers wonnen ronde 1
        t.getStandings().addPoints(players.get(0), 1.0);
        t.getStandings().addPoints(players.get(1), 1.0);

        List<Set<Player>> brackets = pairing.makeBrackets(t, 2);

        assertEquals(Set.of(players.get(0), players.get(1)), brackets.get(0));
        assertEquals(Set.of(players.get(2), players.get(3)), brackets.get(1));
    }

    @Test
    @DisplayName("Equal points: higher rating first")
    void equalPointsOnRating(){
        List<Player> players = players(4);
        Tournament t = chessTournament(players);
        t.getStandings().addPoints(players.get(0), 1.0);
        t.getStandings().addPoints(players.get(1), 1.0);
        t.getStandings().addPoints(players.get(3), 1.0);

        List<Set<Player>> brackets = pairing.makeBrackets(t, 2);

        // 3 spelers met 1 punt: hoogste twee ratings (P4, P2) samen, dan P1 tegen P3 (0 punten)
        assertEquals(Set.of(players.get(3), players.get(1)), brackets.get(0));
        assertEquals(Set.of(players.get(0), players.get(2)), brackets.get(1));
    }

    @Test
    @DisplayName("Round < 1: exception")
    void invalidRound(){
        Tournament t = chessTournament(players(4));
        assertThrows(IllegalArgumentException.class, () -> pairing.makeBrackets(t, 0));
    }

    @Test
    @DisplayName("Too few players: exception")
    void tooFewPlayers(){
        assertThrows(IllegalArgumentException.class,
                () -> pairing.makeBrackets(players(1), new Chess()));
        assertThrows(IllegalArgumentException.class,
                () -> pairing.makeBrackets(players(0), new Chess()));
    }
}
