package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.javafx.TournamentApplication;
import be.uantwerpen.sd.project.tournement.Builder;
import be.uantwerpen.sd.project.tournement.TournementController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ViewApp extends Application {

    @Override
    public void start(Stage stage) {
        Builder builder = new Builder();
        TournamentApplication app = new TournamentApplication(new TournementController());

        Scene scene = new Scene(app, 400, 300);   // content, width, height

        stage.setTitle("Tournament Manager");
        stage.setScene(scene);
        stage.show();
    }
}