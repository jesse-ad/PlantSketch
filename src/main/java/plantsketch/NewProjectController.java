package plantsketch;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class NewProjectController {
    @FXML
    private TextField folderPathField, numPlantsField, maxAgeField;
    @FXML
    private Button backButton, startButton;

    // Shared project data
    static File folder;
    static int numPlants, maxAge;

    // Event Handlers
    @FXML
    void handleBrowse(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Data Folder");

        File selectedDirectory = directoryChooser.showDialog(startButton.getScene().getWindow());
        if (selectedDirectory != null) {
            folderPathField.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    void handleStartSimulation(ActionEvent event) {
        if (!validateInputs())
            return;

        folder = new File(folderPathField.getText());

        switchScene("/plantsketch/MainView.fxml", startButton, loader -> {
            // Initialize MainViewController data
            MainViewController controller = loader.getController();
            controller.initData();
        });
    }

    @FXML
    void handleBack(ActionEvent event) {
        switchScene("/plantsketch/WelcomeView.fxml", backButton, null);
    }

    // --- Utility Methods ---

    /**
     * Validates the user input for number of plants, max age, and folder selection.
     */
    private boolean validateInputs() {
        try {
            numPlants = Integer.parseInt(numPlantsField.getText());
            maxAge = Integer.parseInt(maxAgeField.getText());
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Please enter valid numbers for plants and age.");
            return false;
        }

        if (folderPathField.getText().isEmpty()) {
            showAlert("Missing Folder", "Please select a data folder.");
            return false;
        }

        return true;
    }

    /**
     * Switches the scene to the specified FXML file with optional controller
     * initialization.
     * 
     * @param fxmlPath       Path to the FXML file.
     * @param sourceButton   Button to get the current stage.
     * @param controllerInit Optional lambda to initialize the controller (can be
     *                       null).
     */
    private void switchScene(String fxmlPath, Button sourceButton, SceneLoader controllerInit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            if (controllerInit != null)
                controllerInit.init(loader);

            Stage stage = (Stage) sourceButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setMinWidth(800);
            stage.setMinHeight(600);

        } catch (IOException e) {
            showAlert("Error", "Could not load screen: " + fxmlPath + "\n" + e.getMessage());
        }
    }

    /**
     * Shows an alert dialog with a title and message.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Functional interface for optional controller initialization.
     */
    @FunctionalInterface
    private interface SceneLoader {
        void init(FXMLLoader loader);
    }
}