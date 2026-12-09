package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.games.GameInterface;
import be.uantwerpen.sd.project.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Speelt de brackets van een ronde (nu met een random winnaar).
public class MatchPlayer {

    public List<Player> playBrackets(List<Set<Player>> brackets, Game gameType){
        List<Player> remainingPlayers = new ArrayList<>();
        for(Set<Player> bracket : brackets){
            remainingPlayers.add(playGame(bracket, gameType));
        }

        return remainingPlayers;
    }

    public Player playGame(Set<Player> bracket, Game gameType){
        return GameInterface
                .getInstance()
                .playGame(gameType, bracket);
    }
}
