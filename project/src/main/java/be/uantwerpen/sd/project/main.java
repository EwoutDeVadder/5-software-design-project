package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.players.Player;
import be.uantwerpen.sd.project.players.PlayerView;
import be.uantwerpen.sd.project.players.PlayerController;

public class main {
    public static void main(String[] args)
    {
        Player model = retrivePlayerFromDatabase();

        PlayerView view = new PlayerView();
        PlayerController controller = new PlayerController(model, view);

        controller.updateView();
    }

    private static Player retrivePlayerFromDatabase()
    {
        Player player1 = new Player();
        player1.setName("Ewout");
        player1.setRating(700);
        player1.setDescription("echirdo");
        player1.setAge(50);
        return player1;
    }
}
