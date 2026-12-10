package be.uantwerpen.sd.project.tournement;


import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.javafx.TournamentApplication;
import be.uantwerpen.sd.project.players.Player;
import javafx.event.ActionEvent;

import java.util.List;

/** Used to control the application {@link TournamentApplication}
 */
public class TournementController {
    Tournamant tournamant;

    public TournementController(){}

    public void createTournament(String name, String desc, Game gametype, int rounds, List<Player> players){
        Builder b = new Builder();
        b.name(name);
        b.description(desc);
        b.GameType = gametype;
        b.players = players;
        b.NumberOfRounds = rounds;

        tournamant = b.build();
    }

    public void startTournament(){

    }
}
