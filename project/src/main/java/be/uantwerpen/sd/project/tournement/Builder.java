package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Builder {
    String name;
    Game gameType;
    String description = "";
    LocalDate date = LocalDate.now();
    int numberOfRounds = 1;
    List<Player> players = new ArrayList<>();

    public Builder name(String name){
        this.name = name;
        return this;
    }

    public Builder gameType(Game gameType){
        this.gameType = gameType;
        return this;
    }

    public Builder description(String description){
        this.description = description;
        return this;
    }

    public Builder date(LocalDate date){
        this.date = date;
        return this;
    }

    public Builder numberOfRounds(int numberOfRounds){
        this.numberOfRounds = numberOfRounds;
        return this;
    }

    public Builder addPlayer(Player player){
        if (!players.contains(player)) players.add(player);
        return this;
    }

    public Tournament build(){
        if (name == null || name.isBlank())
            throw new IllegalStateException("Tournament needs a name");
        if (gameType == null)
            throw new IllegalStateException("Tournament needs a game type");
        if (numberOfRounds < 1)
            throw new IllegalStateException("Need at least 1 round");

        return new Tournament(this);
    }
}
