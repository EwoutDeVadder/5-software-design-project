package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Builder {
    String name;
    Game GameType;
    String Description = "";
    LocalDate date = LocalDate.now();
    int NumberOfRounds = 1;
    List<Player> players = new ArrayList<>();

    public Builder name(String name){
        this.name = name;
        return this;
    }

    public Builder gameType(Game gameType){
        this.GameType = gameType;
        return this;
    }

    public Builder description(String description){
        this.Description = description;
        return this;
    }

    public Builder date(LocalDate date){
        this.date = date;
        return this;
    }

    public Builder numberOfRounds(int numberOfRounds){
        this.NumberOfRounds = numberOfRounds;
        return this;
    }

    public Builder addPlayer(Player player){
        if (!players.contains(player)) players.add(player);
        return this;
    }

    public Tournamant build(){
        if (name == null || name.isBlank())
            throw new IllegalStateException("Tournament needs a name");
        if (GameType == null)
            throw new IllegalStateException("Tournament needs a game type");
        if (NumberOfRounds < 1)
            throw new IllegalStateException("Need at least 1 round");

        return new Tournamant(this);
    }
}
