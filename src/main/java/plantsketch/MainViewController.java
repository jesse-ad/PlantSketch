package plantsketch;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.VBox;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import javafx.scene.layout.Region;

import javafx.scene.control.Slider;

public class MainViewController {

    @FXML
    private ComboBox<String> speciesComboBox, parameterComboBox;
    @FXML
    private TextField valueTextField, brushValueField;
    @FXML
    private Button updateButton, confirmChangesButton;
    @FXML
    private Pane canvasPane;
    @FXML
    private Canvas landscapeCanvas;
    @FXML
    private Label detailsLabel;
    @FXML
    private Slider brushSizeSlider;
    @FXML
    private ComboBox brushActionComboBox;
    @FXML
    private Slider brushValueSlider;
    @FXML
    private Label brushValueMin;
    @FXML
    private Label brushValueMax;
    @FXML
    private Label brushValueCurrent;

    // Added for filtering
    @FXML
    private VBox speciesFilterBox;
    @FXML
    private VBox detailsPane;

    // Added for background change
    @FXML
    private ComboBox<String> backgroundComboBox;
    private javafx.scene.image.Image backgroundImage;

    private Map<Species, CheckBox> speciesCheckBoxes = new HashMap<>();

    private Set<Species> hiddenSpecies = new HashSet<>();

    private double lastMouseX, lastMouseY;

    private PNG png;

    // Trail tracking
    private List<TrailPoint> brushTrail;

    // Undo/Redo system

    Plant[] plants, plants_copy;
    Cell[][] cells_copy;
    Landscape landscape;
    PinkNoise pinkNoise;
    int numPlants, maxAge;

    // Inner class to represent trail points
    private static class TrailPoint {
        double x, y, radius;
        long timestamp;

        TrailPoint(double x, double y, double radius) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.timestamp = System.currentTimeMillis();
        }
    }

    public void initData() {
        this.brushTrail = new ArrayList<>();

        // Extract the folder name from the path for readFile
        File folder = NewProjectController.folder;

        landscape = new Landscape();
        pinkNoise = new PinkNoise();
        png = new PNG();

        numPlants = NewProjectController.numPlants;
        maxAge = NewProjectController.maxAge;

        landscape.readFile(folder);
        cells_copy = landscape.copy();
        pinkNoise.dartThrow(numPlants);
        pinkNoise.logisticGrowth(maxAge);
        plants_copy = pinkNoise.copy();
        plants = PinkNoise.points;

        setupUI();
        drawCanvas();

        // Save initial state for undo
        setupSpeciesFilter();
    }

    private void setupUI() {
        // Bind canvas size to pane size
        landscapeCanvas.widthProperty().bind(canvasPane.widthProperty());
        landscapeCanvas.heightProperty().bind(canvasPane.heightProperty());
        landscapeCanvas.widthProperty().addListener(e -> drawCanvas());
        landscapeCanvas.heightProperty().addListener(e -> drawCanvas());

        // Populate combo boxes
        Species[] species = Species.values();
        for (Species s : species) {
            speciesComboBox.getItems().add(s.name());
        }
        speciesComboBox.getSelectionModel().selectFirst();

        String[] PARAMATERS = { "sunlightC", "sunlightR", "temperatureC", "temperatureR", "moistureC", "moistureR",
                "slopeC", "slopeR" };
        parameterComboBox.getItems().addAll(PARAMATERS);
        parameterComboBox.getSelectionModel().selectFirst();

        // Populate paintbrush action combo box
        brushActionComboBox.getItems().clear();
        // Add actions for direct plant manipulation AND abiotic factors
        brushActionComboBox.getItems().addAll(
                "Set New Max Age",
                "Set Age",
                "Set Height",
                "Set CanopyRadius",
                "Set Temperature",
                "Set Sunlight",
                "Set Moisture",
                "Set Elevation");
        brushActionComboBox.getSelectionModel().selectFirst();
        // ******* Background change section
        backgroundComboBox.getItems().addAll(
                "Default",
                "Sunlight",
                "Temperature",
                "Moisture",
                "Elevation",
                "Topographical Wetness Index");

        backgroundComboBox.getSelectionModel().selectFirst();

        updateBackgroundImage(backgroundComboBox.getValue());

        backgroundComboBox.setOnAction(e -> {
            String selected = backgroundComboBox.getValue();
            updateBackgroundImage(selected);
            drawCanvas();
        });
    }

    private void drawCanvas() {
        double width = landscapeCanvas.getWidth();
        double length = landscapeCanvas.getHeight();

        GraphicsContext gc = landscapeCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, width, length);

        // Background
        if (backgroundImage != null) {
            gc.drawImage(backgroundImage, 0, 0, landscapeCanvas.getWidth(), landscapeCanvas.getHeight());
        } else {
            gc.setFill(Color.WHITE);
            gc.fillRect(0, 0, width, length);
        }

        if (plants == null)
            return;

        int SCALE = 1;

        // Draw plants
        for (Plant p : plants) {
            if (p.species != null && !hiddenSpecies.contains(p.species)) {
                gc.setFill(p.species.color);
                // Simple scaling to fit canvas
                int radius = (int) p.canopyRadius + SCALE;
                double x = (double) p.x / (Landscape.width * Landscape.SPACING) * width;
                double y = (double) p.y / (Landscape.height * Landscape.SPACING) * length;
                gc.fillOval(x, y, radius, radius);
            }
        }

        drawBrushTrail(gc);

        drawBrushIndicator(gc, lastMouseX, lastMouseY);
    }

    private void updateBackgroundImage(String selected) {
        landscape.joinThread();
        if ("Default".equals(selected)) {
            backgroundImage = null; // sets image to white
            return;
        }
        String path = "PNGS/";
        switch (selected) {
            case "Sunlight":
                path += "sunlight.png";
                break;
            case "Moisture":
                path += "moisture.png";
                break;
            case "Temperature":
                path += "temperature.png";
                break;
            case "Topographical Wetness Index":
                path += "TWI.png";
                break;
            case "Slope":
                path += "slope.png";
                break;
            case "Elevation":
                path += "landscape.png";
                break;
        }
        File file = new File(path);
        if (file.exists()) {
            backgroundImage = new Image(file.toURI().toString());
        } else {
            backgroundImage = null;
        }
    }

    private void setupSpeciesFilter() {
        speciesFilterBox.getChildren().removeIf(node -> node instanceof CheckBox);
        speciesCheckBoxes.clear();

        for (Species s : Species.values()) {
            CheckBox cb = new CheckBox(s.name);

            Region swatch = new Region();
            swatch.getStyleClass().add("swatch");

            String cssClass = "swatch-" + s.name().toLowerCase().replace(" ", "");
            swatch.getStyleClass().add(cssClass);

            cb.setGraphic(swatch);
            cb.setGraphicTextGap(8);

            boolean present = isSpeciesPresent(s);
            cb.setDisable(!present);
            cb.setSelected(present);

            cb.setOnAction(event -> {
                if (cb.isSelected())
                    hiddenSpecies.remove(s);
                else
                    hiddenSpecies.add(s);
                drawCanvas();
            });
            speciesCheckBoxes.put(s, cb);
            speciesFilterBox.getChildren().add(cb);
        }
    }

    private boolean isSpeciesPresent(Species s) {
        if (plants == null)
            return false;
        for (Plant p : plants) {
            if (p != null && p.species == s)
                return true;
        }
        return false;
    }

    private void updateSpeciesFilter() {
        for (Species s : Species.values()) {
            boolean present = isSpeciesPresent(s);
            CheckBox cb = speciesCheckBoxes.get(s);
            if (cb != null) {
                cb.setDisable(!present);
                if (present && !hiddenSpecies.contains(s)) {
                    cb.setSelected(true);
                }
            }
        }
    }

    @FXML
    private void handleUpdateParameter() {
        try {
            String speciesName = speciesComboBox.getValue();
            String paramName = parameterComboBox.getValue();
            double value = Double.parseDouble(valueTextField.getText());

            Species.findSpecies(speciesName).setParameter(paramName, value);

            // Rerun logistic growth with new params
            pinkNoise.dartThrow(numPlants);
            pinkNoise.logisticGrowth(maxAge);

            plants = PinkNoise.points;
            drawCanvas();
            updateSpeciesFilter();

        } catch (NumberFormatException e) {
            showAlert("Invalid Value", "Please enter a valid number for the parameter value.");
        } catch (Exception e) {
            showAlert("Error", "An unexpected error occurred: " + e.getMessage());
        }
    }

    private void applyBrushAction(double mouseX, double mouseY) {
        try {
            double value = brushValueSlider.getValue();
            double brushRadius = brushSizeSlider.getValue();
            String action = (String) brushActionComboBox.getValue();

            if (plants == null || action == null)
                return;

            // --- Branch 1: Actions that directly affect Plant attributes ---
            if (action.equals("Set Age") || action.equals("Set Height") || action.equals("Set CanopyRadius")) {
                for (Plant p : plants) {
                    if (p.species != null) {
                        // Convert plant's world coordinates to canvas coordinates
                        double plantCanvasX = (double) p.x / (Landscape.width * Landscape.SPACING)
                                * landscapeCanvas.getWidth();
                        double plantCanvasY = (double) p.y / (Landscape.height * Landscape.SPACING)
                                * landscapeCanvas.getHeight();

                        // Check if the plant is within the brush radius
                        double distSq = (plantCanvasX - mouseX) * (plantCanvasX - mouseX)
                                + (plantCanvasY - mouseY) * (plantCanvasY - mouseY);

                        if (distSq < brushRadius * brushRadius) {
                            // Apply the selected action to the plant
                            switch (action) {
                                case "Set New Max Age:":
                                    p.growthFunction((int) value);
                                    break;
                                case "Set Age":
                                    p.age = value;
                                    p.growthWithSetAge((int) value);
                                    break;
                                // Future actions on plants can be added here

                                case "Set Height":
                                    p.height = value;
                                    p.growthWithSetHeight(value);
                                    break;

                                case "Set CanopyRadius":
                                    p.canopyRadius = value;
                                    p.growthWithSetCanopyRadius(value);
                                    break;
                            }
                        }
                    }
                }
            }

            // --- Branch 2: Actions that affect Cell abiotic factors ---
            else {
                // Determine the range of cells to check based on brush size (Optimization)
                int[] topLeft = getCanvasToCell(mouseX - brushRadius, mouseY - brushRadius);
                int[] bottomRight = getCanvasToCell(mouseX + brushRadius, mouseY + brushRadius);

                // Loop only over the cells potentially under the brush
                // Loop only over the cells potentially under the brush
                for (int x = topLeft[0]; x <= bottomRight[0]; x++) {
                    for (int y = topLeft[1]; y <= bottomRight[1]; y++) {
                        Cell cell = Landscape.cells[y][x];
                        if (cell != null) {
                            // Convert cell's center to canvas coordinates for accurate distance check
                            double cellCanvasX = ((x + 0.5) * Landscape.SPACING) / (Landscape.width * Landscape.SPACING)
                                    * landscapeCanvas.getWidth();
                            double cellCanvasY = ((y + 0.5) * Landscape.SPACING)
                                    / (Landscape.height * Landscape.SPACING) * landscapeCanvas.getHeight();

                            double distSq = Math.pow(cellCanvasX - mouseX, 2) + Math.pow(cellCanvasY - mouseY, 2);

                            if (distSq < brushRadius * brushRadius) {
                                // Apply the abiotic change
                                switch (action) {
                                    case "Set Temperature":
                                        cell.temperature = value;
                                        break;
                                    case "Set Sunlight":
                                        cell.sunlight = value;
                                        break;
                                    case "Set Moisture":
                                        cell.moisture = value;
                                        break;
                                    case "Set Elevation":
                                        cell.elevation = value;
                                        break;
                                }

                                // **CRITICAL STEP**: After changing a factor, recompute viability
                                cell.computeViability();
                                for (int i = 0; i < cell.plantCounter; i++) {
                                    Plant plant = cell.plants[i];
                                    plant.roulletteWheel();
                                    plant.growthFunction(maxAge);
                                }
                                // **CRITICAL STEP**: Update all plants within this modified cell
                            }
                        }
                    }
                }
            }
            // Changes are stored in the plant objects; redraw happens on confirm.
        } catch (NumberFormatException e) {
            showAlert("Invalid Brush Value", "Please enter a valid number for the brush value.");
        }
    }

    // Utility methods

    @FXML
    private void onBrushActionComboBox() {
        String action = (String) brushActionComboBox.getValue();
        switch (action) {
            case "Set New Max Age":
                brushValueSlider.setMin(0);
                brushValueMin.setText("0");
                brushValueSlider.setMax(1000);
                brushValueMax.setText("1000");
                break;
            case "Set Age":
                brushValueSlider.setMin(0);
                brushValueMin.setText("0");
                brushValueSlider.setMax(1000);
                brushValueMax.setText("1000");
                break;

            case "Set Height":
                brushValueSlider.setMin(0);
                brushValueMin.setText("0");
                brushValueSlider.setMax(50);
                brushValueMax.setText("50");
                break;

            case "Set CanopyRadius":
                brushValueSlider.setMin(0);
                brushValueMin.setText("0");
                brushValueSlider.setMax(25);
                brushValueMax.setText("25");
                break;
            case "Set Temperature":
                brushValueSlider.setMin(-20);
                brushValueMin.setText("-20");
                brushValueSlider.setMax(60);
                brushValueMax.setText("60");
                break;
            case "Set Sunlight":
                brushValueSlider.setMin(0);
                brushValueMin.setText("0");
                brushValueSlider.setMax(20);
                brushValueMax.setText("20");
                break;
            case "Set Moisture":
                brushValueSlider.setMin(0);
                brushValueMin.setText("0");
                brushValueSlider.setMax(2000);
                brushValueMax.setText("2000");
                break;
            case "Set Elevation":
                brushValueSlider.setMin(PNG.minElevation);
                brushValueMin.setText(String.valueOf(PNG.minElevation));
                brushValueSlider.setMax(PNG.maxElevation);
                brushValueMax.setText(String.valueOf(PNG.maxElevation));
                break;
        }
    }

    @FXML
    private void onMouseMoveForUpdate() {
        double brushValue = brushValueSlider.getValue();
        brushValueCurrent.setText(String.format("%.2f", brushValue));
    }

    @FXML
    private void onCanvasMouseMoved(MouseEvent event) {
        lastMouseX = event.getX();
        lastMouseY = event.getY();

        drawCanvas();

        Plant closestPlant = findClosestPlant(event.getX(), event.getY());
        if (closestPlant != null) {
            detailsLabel.setText(String.format(
                    "Species: %s\nScientific Name: %s\nForm: %s\nAge: %.2f years\nHeight: %.2f m\nCanopy Radius: %.2f m\nPosition: (%d, %d)",
                    closestPlant.species.name,
                    closestPlant.species.scientificName,
                    closestPlant.species.form,
                    closestPlant.age,
                    closestPlant.height,
                    closestPlant.canopyRadius,
                    closestPlant.x,
                    closestPlant.y));
        } else {
            detailsLabel.setText("Hover over a plant to see its details.");
        }
    }

    @FXML
    private void onCanvasMousePressed(MouseEvent event) {
        applyBrushAction(event.getX(), event.getY());
        addTrailPoint(event.getX(), event.getY());
    }

    @FXML
    private void onCanvasMouseDragged(MouseEvent event) {
        applyBrushAction(event.getX(), event.getY());
        onCanvasMouseMoved(event);
        addTrailPoint(event.getX(), event.getY());
    }

    @FXML
    private void onCanvasMouseReleased() {
        // Recalculate plant growth and update the canvas when mouse is released
        drawCanvas();
        updateSpeciesFilter();

        String action = (String) brushActionComboBox.getValue();
        if (action.equals("Set Temperature"))
            png.drawTemperature();
        else if (action.equals("Set Sunlight"))
            png.drawSunlight();
        else if (action.equals("Set Moisture"))
            png.drawMoisture();
        else if (action.equals("Set Elevation"))
            png.drawElevation();
    }

    private void drawBrushIndicator(GraphicsContext gc, double x, double y) {
        double brushRadius = brushSizeSlider.getValue();
        gc.setStroke(Color.rgb(0, 255, 0, 0.5));
        gc.setLineWidth(2);
        gc.strokeOval(x - brushRadius, y - brushRadius, brushRadius * 2, brushRadius * 2);
    }

    private void drawBrushTrail(GraphicsContext gc) {
        if (brushTrail.isEmpty())
            return;

        long currentTime = System.currentTimeMillis();
        final long TRAIL_DURATION = 3000; // Trail visible for 3 seconds

        // Remove old trail points
        brushTrail.removeIf(point -> currentTime - point.timestamp > TRAIL_DURATION);

        // Draw trail points with fading effect
        for (TrailPoint point : brushTrail) {
            long age = currentTime - point.timestamp;
            double fadeRatio = 1.0 - (double) age / TRAIL_DURATION;

            // Create fading effect - more transparent as it ages
            double alpha = fadeRatio * 0.3; // Max alpha of 0.3
            gc.setFill(Color.rgb(173, 216, 230, alpha)); // Blue with transparency

            // Draw filled circle for the affected area
            gc.fillOval(point.x - point.radius, point.y - point.radius,
                    point.radius * 2, point.radius * 2);
        }
    }

    private void addTrailPoint(double x, double y) {
        double brushRadius = brushSizeSlider.getValue();
        brushTrail.add(new TrailPoint(x, y, brushRadius));

        // Limit trail size to prevent memory issues
        if (brushTrail.size() > 1000) {
            brushTrail.remove(0);
        }

        drawCanvas(); // Redraw to show the trail
    }

    @FXML
    private void exportPDBbutton() {
        // Create the .pdb file
        PDB pdb = new PDB();
        pdb.createPDB();
    }

    @FXML
    private void handleUndo() {
        Landscape.cells = cells_copy;
        PinkNoise.points = plants_copy;

        plants = plants_copy;

        drawCanvas();
    }

    /**
     * Helper method to convert canvas coordinates to cell coordinates
     */
    private int[] getCanvasToCell(double canvasX, double canvasY) {
        // Convert canvas coordinates to landscape world coordinates
        double worldX = (canvasX / landscapeCanvas.getWidth()) * (Landscape.width * Landscape.SPACING);
        double worldY = (canvasY / landscapeCanvas.getHeight()) * (Landscape.height * Landscape.SPACING);

        // Convert world coordinates to cell indices
        int cellX = (int) (worldX / Landscape.SPACING);
        int cellY = (int) (worldY / Landscape.SPACING);

        // Clamp to valid ranges
        cellX = Math.max(0, Math.min(cellX, Landscape.width - 1));
        cellY = Math.max(0, Math.min(cellY, Landscape.height - 1));

        return new int[] { cellX, cellY };
    }

    // Helper Methods

    private Plant findClosestPlant(double mouseX, double mouseY) {
        Plant closest = null;
        double minDistanceSq = 25; // Hover radius (5 pixels squared)

        if (plants == null)
            return null;

        for (Plant p : plants) {
            if (p.species != null) {
                double x = (double) p.x / (Landscape.width * Landscape.SPACING) * landscapeCanvas.getWidth();
                double y = (double) p.y / (Landscape.height * Landscape.SPACING) * landscapeCanvas.getHeight();
                double distSq = (x - mouseX) * (x - mouseX) + (y - mouseY) * (y - mouseY);
                if (distSq < minDistanceSq) {
                    minDistanceSq = distSq;
                    closest = p;
                }
            }
        }
        return closest;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}