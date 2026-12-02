package be.uantwerpen.sd.project.games;

import be.uantwerpen.sd.project.players.Player;

import java.util.Optional;
import java.util.Random;
import java.util.Set;

public class Chess extends Game{

    public Chess(){
        super("Chess", 2, "A two-player strategy game on an 8-by-8 board where each side moves one of 16 pieces in turn, aiming to checkmate the opponent's king.");
    }

    @Override
    public double scoring(){
        return 5.0;
    }

    @Override
    public Player playGame(Set<Player> bracket){
        return super.playGame(bracket);
    }
}
