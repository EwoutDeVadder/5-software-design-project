package be.uantwerpen.sd.project.tournement.brackets;

import be.uantwerpen.sd.project.players.Player;

import java.util.Random;
import java.util.Set;

/**
 * Randomly choose a player to win the bracket.
 */
public class AutomaticStrategy implements BracketStrategy{
    @Override
    public Player playBracket(Set<Player> bracket) {
        int size = bracket.size();
        int item = new Random().nextInt(size);

        int i = 0;
        for(Player player : bracket){
            if (i == item) return player;
            i++;
        }

        // shouldn't end up here
        throw new IllegalStateException("Random generated a number ("+item+") out-of-range for player amount ("+i+") ");
    }
}
