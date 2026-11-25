package be.uantwerpen.sd.project.games;

import javafx.util.Pair;

public class Rummikub extends Game{

    public Rummikub(){
        super("Rummikup", new Pair<>(2, 4), "A tile-based game, played with numbered tiles, where players race to empty their racks by forming groups of tiles on the table.");
    }

    @Override
    public double scoring(){
        return 2.0;
    }
}
