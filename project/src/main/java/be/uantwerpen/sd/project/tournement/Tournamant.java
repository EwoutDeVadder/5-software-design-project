package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tournamant {

    private String name;   //tournament name
    private Game GameType;
    private String Description;
    private final List<Player> players = new ArrayList<>();
    private final Standings standings = new Standings();
    private LocalDate date;
    private int NumberOfRounds;

    Tournamant(Builder builder){
        this.name = builder.name;
        this.GameType = builder.GameType;
        this.Description = builder.Description;
        this.NumberOfRounds = builder.NumberOfRounds;
        this.date = builder.date;
        for (Player player : builder.players) addPlayer(player);
    }

    public void addPlayer(Player player){
        if (players.contains(player)) throw new IllegalArgumentException("Player already registered");
        players.add(player);
        standings.addPlayer(player);
    }

    public void removePlayer(Player player){
        players.remove(player);
        standings.removePlayer(player);
    }

    public List<Player> getPlayers(){ return Collections.unmodifiableList(players); }

    public int getNumberOfPlayers(){ return players.size(); }

    public Standings getStandings(){ return standings; }

    // GETTER + SETTER
    public String getName(){ return name; }
    public void setName(String name){ this.name = name; }

    public String getDescription(){ return Description; }
    public void setDescription(String description){ this.Description = description; }

    public Game getGameType(){ return GameType; }
    public void setGameType(Game gameType){ this.GameType = gameType; }

    public LocalDate getDate(){ return date; }
    public void setDate(LocalDate date){ this.date = date; }

    public int getNumberOfRounds(){ return NumberOfRounds; }
    public void setNumberOfRounds(int NumberOfRounds){
        if (NumberOfRounds < 1) throw new IllegalArgumentException("Need at least 1 round");
        this.NumberOfRounds = NumberOfRounds;
    }


    // TO_STRING
    @Override
    public String toString(){
        return name + " (" + GameType + ") on " + date
                + " | players: " + players.size()
                + " | rounds: " + NumberOfRounds
                + (Description == null || Description.isEmpty() ? "" : "\n" + Description);
    }
}