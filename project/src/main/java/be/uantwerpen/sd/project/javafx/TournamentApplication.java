package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class TournamentApplication extends BorderPane{
    Button startButton = new Button("Start Tournament");

    public TournamentApplication(TournementController logic){
        startButton.setOnAction(e -> logic.startTournament());

        VBox startBox = new VBox(10, startButton);
    }
}
