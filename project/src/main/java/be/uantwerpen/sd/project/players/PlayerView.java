package be.uantwerpen.sd.project.players;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class PlayerView extends VBox {
    private final TextField nameField = new TextField();
    private final TextField ratingField = new TextField();
    private final TextField ageField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final Button saveButton = new Button("Save changes");

    public PlayerView() {
        super(12);

        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefWidth(220);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Name"), nameField);
        grid.addRow(1, new Label("Rating"), ratingField);
        grid.addRow(2, new Label("Age"), ageField);
        grid.addRow(3, new Label("Description"), descriptionArea);

        getChildren().addAll(new Label("Player"), grid, saveButton);
        clear();
    }

    // OUTPUT: show the player the controller gives
    public void showPlayer(String playerName, int rating, String description, int age) {
        nameField.setText(playerName);
        ratingField.setText(String.valueOf(rating));
        ageField.setText(String.valueOf(age));
        descriptionArea.setText(description == null ? "" : description);
        saveButton.setDisable(false);
    }

    public void clear() {
        nameField.clear();
        ratingField.clear();
        ageField.clear();
        descriptionArea.clear();
        saveButton.setDisable(true);
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // INPUT: what the user typed
    public String getNameInput() {
        return nameField.getText();
    }

    public String getRatingInput() {
        return ratingField.getText();
    }

    public String getAgeInput() {
        return ageField.getText();
    }

    public String getDescriptionInput() {
        return descriptionArea.getText();
    }

    public void setOnSave(Runnable action) {
        saveButton.setOnAction(e -> action.run());
    }
}
