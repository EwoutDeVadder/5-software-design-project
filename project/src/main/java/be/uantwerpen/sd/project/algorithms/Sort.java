package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;
import javafx.util.Pair;

import java.util.List;
import java.util.Stack;


public abstract class Sort {
    private final Stack<Player> stack = new Stack<>();

    //constructor 1
    public Sort(Player[] players){
        sort(players);
    }

    // constructor 2
    public Sort(List<Pair<Player, Double>> players){
        Player[] newPlayerList = new Player[players.size()];

        for (int i = 0; i < players.size(); i++)
            newPlayerList[i] = players.get(i).getKey();

        sort(newPlayerList);
    }

    //method
    public abstract void sort(Player[] players);

    public Player getTop(){
        return stack.pop();
    }

    public int stackCapacity(){
        return stack.capacity();
    }

    protected void onStack(Player p){
        stack.push(p);
    }

}
