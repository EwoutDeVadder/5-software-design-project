package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.algorithms.RatingSort;
import be.uantwerpen.sd.project.algorithms.Sort;
import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Dividing players in brackets
public class Pairing {

    /**
     * Sort based on round, round 1 will only sort by ELO, from that point forward
     * @param tournament The active tournament.
     * @param round The current round that is being played.
     * @return sets of players that belong to each board.
     */
    public List<Set<Player>> makeBrackets(Tournament tournament, int round){
        if (round < 1) throw new IllegalArgumentException("Round must be at least 1");

        // Line commented because points on round 1 will always be 0. Only sorting by elo as a result.
        //if (round == 1) return makeBrackets(tournament.getPlayers(), tournament.getGameType());

        return makeBrackets(tournament.getPlayers(), tournament.getGameType(), tournament.getStandings());
    }

    /**
     * Sort by elo
     * @param players
     * @param gameType
     * @return sets of players that belong to each board.
     */
    public List<Set<Player>> makeBrackets(List<Player> players, Game gameType){
        Sort sorter = new RatingSort(players);

        List<Player> ordered = new ArrayList<>();
        while (sorter.stackCapacity() > 0) ordered.add(sorter.getTop());

        return divide(ordered, gameType);
    }

    /** Sort by points first and then ELO if points are the same
     *
     * @param players
     * @param gameType
     * @param standings
     * @return sets of players that belong to each board.
     */
    public List<Set<Player>> makeBrackets(List<Player> players, Game gameType, Standings standings){
        List<Player> ordered = new ArrayList<>(players);
        ordered.sort(
                Comparator.comparingDouble((Player p) -> standings.getPoints(p)).reversed()
                        .thenComparing(Comparator.comparingInt(Player::getRating).reversed())
        );

        return divide(ordered, gameType);
    }

    /**
     * Divide the players into groups to play the games. If the configuration of players wont work,
     * throw an error.
     *
     * @param ordered player list according to elo and/or score
     * @param gameType the game that the tournament is hosting
     * @return sets of players that belong to each board.
     */
    private List<Set<Player>> divide(List<Player> ordered, Game gameType){
        int min = gameType.getPlayerMinCount();
        int max = gameType.getPlayerMaxCount();
        int groupSize = ordered.size();

        List<Integer> group = new ArrayList<>();

        if(ordered.size()<min) throw new IllegalArgumentException("insufficient amount of players.");

        int amount_of_groups = (int) Math.ceil((double) groupSize /  max);

        int base_amount = groupSize/amount_of_groups;
        int rest = groupSize % amount_of_groups;

        if (base_amount < min) throw new IllegalArgumentException("this amount of players can't be divided.");

        for (int i = 0; i < amount_of_groups; i++) {
            if (i < rest) group.add(base_amount + 1);
            else group.add(base_amount);
        }

        List<Set<Player>> brackets = new ArrayList<>();
        int index = 0;
        for (int size : group) {
            Set<Player> bracket = new HashSet<>();
            for (int i = 0; i < size; i++) {
                bracket.add(ordered.get(index++));
            }
            brackets.add(bracket);
        }

        return brackets;
    }
}
