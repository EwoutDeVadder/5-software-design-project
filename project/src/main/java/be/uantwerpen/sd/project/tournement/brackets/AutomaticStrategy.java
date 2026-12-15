package be.uantwerpen.sd.project.tournement.brackets;

import be.uantwerpen.sd.project.players.Player;

import java.util.Random;
import java.util.Set;

public class AutomaticStrategy implements BracketStrategy{
    @Override
    public Player playBracket(Set<Player> bracket) {
        int size = bracket.size();
        int item = new Random().nextInt(size); // In real life, the Random object should be rather more shared than this
        int i = 0;
        for(Player player : bracket){
            if (i == item) return player;
            i++;
        }
        return null;
    }
}
