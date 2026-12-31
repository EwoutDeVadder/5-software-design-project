package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.tournement.brackets.BracketStrategy;
import be.uantwerpen.sd.project.tournement.observers.Observer;

import java.time.LocalDate;
import java.util.*;

/**
 * Tournement brings everything together to make the logic function with each other.
 *
 * It uses/updates:
 * Brackets
 * Observer
 * Pairing
 * Standings
 *
 */
public class Tournament {

    private String name;   //tournament name
    private Game gameType;
    private String description;
    private final List<Player> players = new ArrayList<>();
    private List<Set<Player>> brackets;
    private boolean bracketsPlayed = false;   // true once the brackets of the current round have been played
    private final Standings standings = new Standings();
    private final Pairing pairing = new Pairing();
    private LocalDate date;

    private List<Observer> observers = new ArrayList<>();;

    private int currentRound = 0;
    private int numberOfRounds;

    private BracketStrategy strategy;

    /**
     * Only make the contructor rely on the Builder to avoid changing the parameters in the future.
     */
    Tournament(Builder builder){
        this.name = builder.name;
        this.gameType = builder.gameType;
        this.description = builder.description;
        this.numberOfRounds = builder.numberOfRounds;
        this.date = builder.date;
        for (Player player : builder.players) addPlayer(player);
    }

    public void addPlayer(Player player){
        if (players.contains(player)) throw new IllegalArgumentException("Player already registered");
        players.add(player);
        standings.addPlayer(player);
        discardUnplayedPairings();
        updateObservers();
    }

    public void removePlayer(Player player){
        players.remove(player);
        standings.removePlayer(player);
        discardUnplayedPairings();
        updateObservers();
    }

    // GETTER + SETTER
    public List<Player> getPlayers(){ return Collections.unmodifiableList(players); }

    public int getNumberOfPlayers(){ return players.size(); }

    public Standings getStandings(){ return standings; }


    public String getName(){ return name; }
    public void setName(String name){ this.name = name; }

    public String getDescription(){ return description; }
    public void setDescription(String description){ this.description = description; }

    public Game getGameType(){ return gameType; }
    public void setGameType(Game gameType){
        if (this.gameType != gameType) discardUnplayedPairings(); // match size may have changed
        this.gameType = gameType;
    }

    public LocalDate getDate(){ return date; }
    public void setDate(LocalDate date){ this.date = date; }

    public int getNumberOfRounds(){ return numberOfRounds; }
    public void setNumberOfRounds(int NumberOfRounds){
        if (NumberOfRounds < 1) throw new IllegalArgumentException("Need at least 1 round");
        this.numberOfRounds = NumberOfRounds;
    }

    // Returns round that is being played/last played (0 = no round started yet)
    public int getCurrentRound(){ return currentRound; }

    // ROUNDS

    // True if pairings were made for the current round but the matches were not played yet - limbo state
    public boolean hasUnplayedPairings(){
        return brackets != null && !bracketsPlayed;
    }

    // The brackets of the current round
    public List<Set<Player>> getBrackets(){
        return brackets == null ? List.of() : Collections.unmodifiableList(brackets);
    }

    /**
     * Makes the pairings of the next round
     * While the current round is still unplayed
     * the same brackets are returned again, so clicking twice does not skip a round
     */
    public List<Set<Player>> makePairings() {
        if (hasUnplayedPairings()) return getBrackets();
        if (currentRound >= numberOfRounds) {
            throw new IllegalStateException("All " + numberOfRounds + " round(s) have already been played");
        }
        // build first: if this throws (e.g. too few players), the round counter must not move
        List<Set<Player>> made = pairing.makeBrackets(this, currentRound + 1);

        currentRound++;
        brackets = made;
        bracketsPlayed = false;
        return getBrackets();
    }

    /**
     * Plays every bracket of the current round with the chosen strategy and
     * adds the points of the results to the standings
     * Returns the winner of each bracket
     *         (null for a bracket that ended in a draw)
     */
    public List<Player> playBrackets(){
        if (strategy == null) throw new IllegalStateException("Choose a strategy first");
        if (!hasUnplayedPairings()) throw new IllegalStateException("Make the pairings first");

        // first collect every result: if a strategy fails halfway, no points are given out
        List<Player> winners = new ArrayList<>();
        for (Set<Player> bracket : brackets) {
            Player winner = strategy.playBracket(bracket);
            if (winner != null && !bracket.contains(winner)) {
                throw new IllegalStateException(winner.getName() + " is not part of this match");
            }
            winners.add(winner);
        }

        // only now that the whole round is played, the points are added
        for (int i = 0; i < brackets.size(); i++) {
            awardPoints(brackets.get(i), winners.get(i));
        }

        updateObservers();
        bracketsPlayed = true;
        return winners;
    }

    // winner gets the win points, the others the lose points; no winner (null) = draw for everybody
    private void awardPoints(Set<Player> bracket, Player winner){
        for (Player player : bracket) {
            double points;
            if (winner == null) points = gameType.getPointsDraw();
            else if (player.equals(winner)) points = gameType.getPointsWin();
            else points = gameType.getPointsLose();
            standings.addPoints(player, points);
        }
    }

    public void bracketStrategy(BracketStrategy newStrategy){
        this.strategy = newStrategy;
    }

    // pairings that were not played yet are outdated as soon as the players or game type change
    private void discardUnplayedPairings(){
        if (hasUnplayedPairings()) {
            brackets = null;
            currentRound--;
        }
    }

    // TO_STRING
    @Override
    public String toString(){
        return name + " (" + gameType + ") on " + date
                + " | players: " + players.size()
                + " | rounds: " + numberOfRounds
                + (description == null || description.isEmpty() ? "" : "\n" + description);
    }

    // OBSERVERS

    public void addObserver(Observer o){
        observers.add(o);
        o.update(standings.getAllPoints());
    }

    public void removeObserver(Observer o){
        observers.remove(o);
    }

    private void updateObservers(){
        Map<Player, Double> ls = standings.getAllPoints(); // avoid calling function 20 million times
        observers.forEach(o -> o.update(ls));
    }
}