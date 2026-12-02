package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.GameInterface;
import be.uantwerpen.sd.project.players.Player;

import java.util.Set;

public class RandomPlaysBuilder extends Builder{
    @Override
    public Player playGame(Set<Player> bracket){
        return GameInterface
                .getInstance()
                .playGame(GameType, bracket);
    }

}
