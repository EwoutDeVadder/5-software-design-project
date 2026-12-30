package be.uantwerpen.sd.project.javafx;

import be.uantwerpen.sd.project.players.Player;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListCell;

import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

final class Dialogs {
    private Dialogs() {}

    static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /**
     * Pop-up asking which of these players won. Blocks until one is chosen
     * (closing the window just asks again). Safe to call from any thread.
     */
    static Player choosePlayer(Set<Player> candidates) {
        if (Platform.isFxApplicationThread()) {
            return showWinnerDialog(candidates);
        }
        // called from a background thread: run the dialog on the FX thread and wait for it
        FutureTask<Player> task = new FutureTask<>(() -> showWinnerDialog(candidates));
        Platform.runLater(task);
        try {
            return task.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the winner", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Could not ask for the winner", e.getCause());
        }
    }

    private static Player showWinnerDialog(Set<Player> candidates) {
        ComboBox<Player> box = new ComboBox<>();
        box.getItems().setAll(candidates.stream()
                .sorted(Comparator.comparingInt(Player::getRating).reversed())
                .toList());
        box.setCellFactory(v -> new PlayerLabelCell());
        box.setButtonCell(new PlayerLabelCell());
        box.setPromptText("Choose the winner");
        box.getSelectionModel().selectFirst();

        ButtonType ok = new ButtonType("Confirm winner", ButtonBar.ButtonData.OK_DONE);
        ButtonType draw = new ButtonType("Draw", ButtonBar.ButtonData.OTHER);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Match result");
        dialog.setHeaderText("Who won this match?");
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().addAll(ok, draw);
        dialog.getDialogPane().lookupButton(ok).disableProperty()
                .bind(box.getSelectionModel().selectedItemProperty().isNull());


        Optional<ButtonType> result;
        do {
            result = dialog.showAndWait();   // window closed without answer -> ask again
        } while (result.isEmpty());
        return result.get() == draw ? null : box.getValue();
    }

    private static class PlayerLabelCell extends ListCell<Player> {
        @Override
        protected void updateItem(Player p, boolean empty) {
            super.updateItem(p, empty);
            setText(empty || p == null ? null : p.getName() + " (" + p.getRating() + ")");
        }
    }

    /** Parses a whole number from a text field, with a readable error for the user. */
    static int parseInt(String text, String field) {
        try {
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
    }

    /** Parses a decimal number from a text field; both "0.5" and "0,5" are accepted. */
    static double parseDouble(String text, String field) {
        try {
            return Double.parseDouble(text.strip().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number");
        }
    }
}