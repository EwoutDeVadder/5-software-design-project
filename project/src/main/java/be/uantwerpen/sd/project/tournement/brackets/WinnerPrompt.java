package be.uantwerpen.sd.project.tournement.brackets;

import be.uantwerpen.sd.project.players.Player;

import java.util.Set;

/**
 * Implemented by the UI: asks the user which of these players won and returns the answer, used for manual strategy
 */
@FunctionalInterface
public interface WinnerPrompt {
    Player askWinner(Set<Player> candidates);
}