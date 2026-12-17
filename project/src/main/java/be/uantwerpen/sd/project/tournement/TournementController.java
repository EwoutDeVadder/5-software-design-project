package be.uantwerpen.sd.project.tournement;


import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.javafx.TournamentApplication;
import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.tournement.brackets.AutomaticStrategy;
import be.uantwerpen.sd.project.tournement.brackets.BracketStrategy;
import be.uantwerpen.sd.project.tournement.brackets.ManualStrategy;
import be.uantwerpen.sd.project.tournement.brackets.WinnerPrompt;
import be.uantwerpen.sd.project.tournement.observers.Observer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Used to control the application {@link TournamentApplication}
 */
public class TournementController {
    private final List<Tournament> tournaments = new ArrayList<>();

    // the strategies a tournament can be played with, by the name shown to the user
    private final Map<String, BracketStrategy> strategies = new LinkedHashMap<>();

    // set by the UI; the controller itself knows nothing about JavaFX
    private WinnerPrompt winnerPrompt;

    public TournementController(){
        ManualStrategy manual = new ManualStrategy();
        manual.linkStrategy(this);   // the manual strategy asks the user through this controller
        strategies.put("Manual (ask for every match)", manual);
        strategies.put("Automatic (random winner)", new AutomaticStrategy());
    }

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

    /**
     * Brackets of the next round (by rating). While the current round is not played yet,
     * the same brackets are returned again.
     */
    public List<Set<Player>> makePairings(Tournament tournament){
        return tournament.makePairings();
    }

    /** Names of the strategies a round can be played with, in display order. */
    public List<String> getStrategyNames(){
        return List.copyOf(strategies.keySet());
    }

    /**
     * Plays the brackets of the current round with the strategy of that name.
     * @return the winner of each bracket, in the same order as the brackets
     */
    public List<Player> playBrackets(Tournament tournament, String strategyName){
        BracketStrategy strategy = strategies.get(strategyName);
        if (strategy == null) throw new IllegalArgumentException("Choose a strategy first");
        tournament.bracketStrategy(strategy);
        return tournament.playBrackets();
    }

    /** The UI registers how a winner gets asked (e.g. with a pop-up). */
    public void setWinnerPrompt(WinnerPrompt winnerPrompt){
        this.winnerPrompt = winnerPrompt;
    }

    /**
     * Asks the user (through the UI) which of these players won the match.
     * Blocks until the user has answered.
     */
    public Player requestWinner(Set<Player> players){
        if (winnerPrompt == null) {
            throw new IllegalStateException("No UI is connected to ask for a winner");
        }
        return winnerPrompt.askWinner(players);
    }

    public void addObserver(Tournament tournament, Observer observer){
        tournament.addObserver(observer);
    }

    public void removeObserver(Tournament tournament, Observer observer){
        tournament.removeObserver(observer);
    }
}