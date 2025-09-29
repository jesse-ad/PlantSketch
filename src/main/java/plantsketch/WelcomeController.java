package plantsketch;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class WelcomeController {

    @FXML
    private Button newProjectButton;

    @FXML
    private Button openProjectButton;

    @FXML
    void handleNewProject(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/plantsketch/NewProjectView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) newProjectButton.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not load the new project screen.");
        }
    }

    @FXML
    void handleOpenProject(ActionEvent event) {
        showAlert("Not Implemented", "This feature will be implemented in a future version.");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}