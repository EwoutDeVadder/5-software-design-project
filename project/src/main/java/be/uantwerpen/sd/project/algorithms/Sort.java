package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;

import java.util.List;
import java.util.Stack;


public abstract class Sort {
    private final Stack<Player> stack = new Stack<>();

    //constructor 1
    public Sort(Player[] players){
        sort(players);
    }

    // constructor 2
    public Sort(List<Player> players){
        sort(players.toArray(new Player[0]));
    }

    //method
    public abstract void sort(Player[] players);

    public Player getTop(){
        return stack.pop();
    }

    public int stackCapacity(){
        return stack.size();
    }

    protected void onStack(Player p){
        stack.push(p);
    }

}
