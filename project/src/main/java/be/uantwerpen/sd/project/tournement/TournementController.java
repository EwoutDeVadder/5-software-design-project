package be.uantwerpen.sd.project.tournement;


import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.javafx.TournamentApplication;
import be.uantwerpen.sd.project.players.Player;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Used to control the application {@link TournamentApplication}
 */
public class TournementController {
    private final List<Tournament> tournaments = new ArrayList<>();

    public List<Tournament> getTournaments(){ return Collections.unmodifiableList(tournaments); }

    public Tournament createTournament(String name, String desc, Game gameType, int rounds, LocalDate date){
        Tournament tournament = new Builder()
                .name(name)
                .description(desc)
                .gameType(gameType)
                .numberOfRounds(rounds)
                .date(date)
                .build();
        tournaments.add(tournament);
        return tournament;
    }

    public void updateTournament(Tournament tournament, String name, String desc, Game gameType, int rounds, LocalDate date){
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Tournament needs a name");
        if (gameType == null) throw new IllegalArgumentException("Tournament needs a game type");
        tournament.setNumberOfRounds(rounds);
        tournament.setName(name.strip());
        tournament.setDescription(desc);
        tournament.setGameType(gameType);
        tournament.setDate(date);
    }

    public void deleteTournament(Tournament tournament){
        tournaments.remove(tournament);
    }

    public void addPlayer(Tournament tournament, Player player){
        tournament.addPlayer(player);
    }

    public void removePlayer(Tournament tournament, Player player){
        tournament.removePlayer(player);
    }

    /** A player deleted from the player list is also removed from every tournament. */
    public void removePlayerEverywhere(Player player){
        for (Tournament tournament : tournaments) {
            if (tournament.getPlayers().contains(player)) tournament.removePlayer(player);
        }
    }

    /** True if at least one tournament is played with this game type. */
    public boolean isGameTypeUsed(Game gameType){
        for (Tournament tournament : tournaments) {
            if (tournament.getGameType() == gameType) return true;
        }
        return false;
    }

    /** Brackets for the first round (by rating). */
    public List<Set<Player>> makeFirstRoundPairings(Tournament tournament){
        return new Pairing().makeBrackets(tournament, 1);
    }
}
