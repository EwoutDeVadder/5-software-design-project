package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.algorithms.RatingSort;
import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.algorithms.Sort;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Builder {
    String name;
    Game GameType;
    String Description = "";
    LocalDate date = LocalDate.now();
    int NumberOfRounds = 1;
    List<Pair<Player, Double>> Players = new ArrayList<>();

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

    public List<Set<Player>> makeBrackets(List<Pair<Player, Double>> players){
        List<Set<Player>> brackets = new ArrayList<>();

        int playerCount = this.GameType.getPlayerMaxCount();
        int minPlayerCount = this.GameType.getPlayerMaxCount();

        Sort sorter = new RatingSort(players);

        while (sorter.stackCapacity() >= playerCount){
            addToBracket(brackets, sorter, playerCount);
        }
        if(sorter.stackCapacity() >= this.GameType.getPlayerMaxCount()){
            addToBracket(brackets, sorter, minPlayerCount);
        }

        return brackets;
    }

    public void addToBracket(List<Set<Player>> brackets, Sort sorter, int countInBracket){
        Set<Player> bracket = new HashSet<Player>();

        for(int i = 0; i < countInBracket; i++){
            bracket.add(sorter.getTop());
        }

        brackets.add(bracket);
    }

    public List<Player> playBrackets(List<Set<Player>> brackets){
        List<Player> remainingPlayers = new ArrayList<>();
        for(Set<Player> bracket : brackets){
            remainingPlayers.add(playGame(bracket));
        }

        return remainingPlayers;
    }

    public abstract Player playGame(Set<Player> bracket);

    public Tournamant build(){
        if (name == null || name.isBlank())
            throw new IllegalStateException("Tournament needs a name");
        if (GameType == null)
            throw new IllegalStateException("Tournament needs a game type");
        if (NumberOfRounds < 1)
            throw new IllegalStateException("Need at least 1 round");

        Tournamant tournement =  new Tournamant(this);
        List<List<Set<Player>>> bracketList = new ArrayList<>();

        bracketList.add(makeBrackets(Players));

        playBrackets(bracketWinner);

        // do the tourney

        // update players who won, etc.

        // end the tourney
        return tournement;
    }
}
