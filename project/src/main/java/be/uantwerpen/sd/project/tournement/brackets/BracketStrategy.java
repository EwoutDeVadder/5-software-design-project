package be.uantwerpen.sd.project.tournement.brackets;

import be.uantwerpen.sd.project.players.Player;

import java.util.Set;

public interface BracketStrategy {
    Player playBracket(Set<Player> bracket);
}
