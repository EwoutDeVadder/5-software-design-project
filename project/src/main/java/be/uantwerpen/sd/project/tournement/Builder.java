package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Builder {
    String name;
    Game GameType;
    String Description = "";
    LocalDate date = LocalDate.now();
    int NumberOfRounds = 1;
    List<Player> Players = new ArrayList<>();

    public Builder name(String name){
        this.name = name;
        return this;
    }

    public Builder gameType(Game gameType){
        this.GameType = gameType;
        return this;
    }

    public Builder Description(String Description){
        this.Description = Description;
        return this;
    }

    public Builder Date(LocalDate date){
        this.date = date;
        return this;
    }

    public Builder numberOfRounds(int numberOfRounds){
        this.NumberOfRounds = numberOfRounds;
        return this;
    }

    public Builder addPlayer(Player player){
        if (!Players.contains(player)) Players.add(player);
        return this;
    }

    public Tournemant build(){
        if (name == null || name.isBlank())
            throw new IllegalStateException("Tournament needs a name");
        if (GameType == null)
            throw new IllegalStateException("Tournament needs a game type");
        if (NumberOfRounds < 1)
            throw new IllegalStateException("Need at least 1 round");
        return new Tournemant(this);

        // start tournement of type x

        // select players

        // update players they are in the tourney

        // do the tourney

        // update players who won, etc.

        // end the tourney
    }
}
