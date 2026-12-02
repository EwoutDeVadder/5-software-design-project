package be.uantwerpen.sd.project.players;

public class PlayerController {
    private Player model;
    private PlayerView view;

    public PlayerController(Player model, PlayerView view) {
        this.model = model;
        this.view = view;
    }

    //PLAYER_NAME
    public void setPlayerName(String playerName) {
        model.setName(playerName);
    }

    public String getPlayerName() {
        return model.getName();
    }

    //PLAYER_RATING
    public void setPlayerRating(int playerRating) {
        model.setRating(playerRating);
    }

    public int getPlaterRating() {
        return model.getRating();
    }

    //PLAYER_DESCRIPTION
    public void setPlayerDescription(String playerDescription) {
        model.setDescription(playerDescription);
    }

    public String getPlayerDescription() {
        return model.getDescription();
    }

    //PLAYER_AGE
    public void setPlayerAge(int playerAge) {
        model.setAge(playerAge);
    }

    public int getPlayerAge() {
        return model.getAge();
    }


    public void updateView() {
        view.printPlayerView(model.getName(), model.getRating(), model.getDescription(), model.getAge());
    }
}