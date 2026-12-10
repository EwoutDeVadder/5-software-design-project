package be.uantwerpen.sd.project.tournement;

import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.players.Player;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tournament {

    private String name;   //tournament name
    private Game gameType;
    private String description;
    private final List<Player> players = new ArrayList<>();
    private final Standings standings = new Standings();
    private LocalDate date;
    private int numberOfRounds;

    Tournament(Builder builder){
        this.name = builder.name;
        this.gameType = builder.gameType;
        this.description = builder.description;
        this.numberOfRounds = builder.numberOfRounds;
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

    public String getDescription(){ return description; }
    public void setDescription(String description){ this.description = description; }

    public Game getGameType(){ return gameType; }
    public void setGameType(Game gameType){ this.gameType = gameType; }

    public LocalDate getDate(){ return date; }
    public void setDate(LocalDate date){ this.date = date; }

    public int getNumberOfRounds(){ return numberOfRounds; }
    public void setNumberOfRounds(int NumberOfRounds){
        if (NumberOfRounds < 1) throw new IllegalArgumentException("Need at least 1 round");
        this.numberOfRounds = NumberOfRounds;
    }


    // TO_STRING
    @Override
    public String toString(){
        return name + " (" + gameType + ") on " + date
                + " | players: " + players.size()
                + " | rounds: " + numberOfRounds
                + (description == null || description.isEmpty() ? "" : "\n" + description);
    }
}