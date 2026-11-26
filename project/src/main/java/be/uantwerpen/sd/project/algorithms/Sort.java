package be.uantwerpen.sd.project.algorithms;

import be.uantwerpen.sd.project.players.Player;

import java.util.Stack;

public abstract class Sort {
    private final Stack<Player> stack = new Stack<>();

    public Sort(Player[] players){
        sort(players);
    }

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
