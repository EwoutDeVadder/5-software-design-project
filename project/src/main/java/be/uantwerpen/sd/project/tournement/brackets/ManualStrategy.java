package be.uantwerpen.sd.project.tournement.brackets;

import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.tournement.TournementController;

import java.util.Set;

public class ManualStrategy implements BracketStrategy{
    private TournementController controller;

    /** Asks the controller, which asks the UI, and returns the player the user picked. */
    @Override
    public Player playBracket(Set<Player> bracket) {
        if (controller == null) {
            throw new IllegalStateException("ManualStrategy is not linked to a controller; call linkStrategy first");
        }
        return controller.requestWinner(bracket);
    }

    public void linkStrategy(TournementController controller){
        this.controller = controller;
    }
}