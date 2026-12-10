package be.uantwerpen.sd.project.tournement;


import be.uantwerpen.sd.project.games.Game;
import be.uantwerpen.sd.project.javafx.TournamentApplication;
import be.uantwerpen.sd.project.players.Player;

import java.util.List;

/** Used to control the application {@link TournamentApplication}
 */
public class TournementController {
    Tournament tournament;

    public TournementController(){}

    public void createTournament(String name, String desc, Game gametype, int rounds, List<Player> players){
        Builder b = new Builder();
        b.name(name);
        b.description(desc);
        b.gameType = gametype;
        b.players = players;
        b.numberOfRounds = rounds;

        tournament = b.build();
    }

    public void startTournament(){

    }
}
