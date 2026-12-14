package be.uantwerpen.sd.project.players;

public class PlayerController {
    private Player model;
    private final PlayerView view;

    private Runnable onSaved = () -> {};

    public PlayerController(Player model, PlayerView view) {
        this.model = model;
        this.view = view;
        view.setOnSave(this::save);
        updateView();
    }

    public void setModel(Player model) {
        this.model = model;
        updateView();
    }

    public Player getModel() {
        return model;
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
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

    public int getPlayerRating() {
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
        if (model == null)
            view.clear();
        else
            view.showPlayer(model.getName(), model.getRating(), model.getDescription(), model.getAge());
    }

    public void save() {
        if (model == null) return;
        try {
            String name = view.getNameInput();
            int rating = parseInt(view.getRatingInput(), "Rating");
            int age = parseInt(view.getAgeInput(), "Age");
            String description = view.getDescriptionInput();
            PlayerListController.validate(name, rating, age);

            setPlayerName(name.strip());
            setPlayerRating(rating);
            setPlayerAge(age);
            String cleaned;
            if (description == null) {
                cleaned = "";
            } else {
                cleaned = description.strip();
            }
            setPlayerDescription(cleaned);

            updateView();
            onSaved.run();
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    static int parseInt(String text, String field) {
        try {
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
    }
}
