package plantsketch;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

//*PinkNoise class places plants across the landscape */

public class PinkNoise {
    static Plant[] points;
    static int numPlants;
    final int MIN_DISTANCE = 2, NEIGHBOUR_RADIUS = 20, MIN_DISTANCE_SQ = MIN_DISTANCE * MIN_DISTANCE,
            NEIGHBOUR_RADIUS_SQ = NEIGHBOUR_RADIUS * NEIGHBOUR_RADIUS;

    // Keeps track of neighbouring points
    int cellSize = NEIGHBOUR_RADIUS;
    static Map<Point, List<Plant>> grid;

    PinkNoise() {
        ;
    }

    // *Performs pink noise sampling*/
    public void dartThrow(int numPoints) {
        Random random = new Random();

        numPlants = 0;
        int counter = 0;
        points = new Plant[numPoints]; // Creates a list of pink noise points

        // Divide the landscape into smaller cells
        grid = new HashMap<>();

        int widthRange = (int) (Landscape.width * Landscape.SPACING);
        int heightRange = (int) (Landscape.height * Landscape.SPACING);

        while (counter < numPoints) {
            int x = random.nextInt(widthRange);
            int y = random.nextInt(heightRange);

            Plant point = new Plant(x, y);

            if (!(point.inRiver())) {
                if (isValid(point)) {
                    points[counter] = point;

                    if (point.treePresence()) {
                        point.roulletteWheel();
                        numPlants++;
                        updateDensity(point);
                    }

                    // Place the point into it's smaller cell
                    // ChatGPT
                    Point cellKey = new Point(x / cellSize, y / cellSize);
                    grid.computeIfAbsent(cellKey, k -> new ArrayList<>()).add(point);

                    counter++;
                }
            }
        }
    }

    // *Checks if the point isn't too close to any existing points */
    public boolean isValid(Plant point) {
        int col = point.x / cellSize;
        int row = point.y / cellSize;

        // Find the neighbouring smaller cells and check if they contain any points
        // ChatGPT
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                Point neighborKey = new Point(c, r);
                List<Plant> neighbors = grid.get(neighborKey);

                // Calculate the distance between the points
                if (neighbors != null) {
                    for (Plant neighbor : neighbors) {
                        double dx = point.x - neighbor.x;
                        double dy = point.y - neighbor.y;
                        double distance = dx * dx + dy * dy;
                        if (distance < MIN_DISTANCE_SQ)
                            return false; // Too close
                    }
                }
            }
        }
        return true;
    }

    // *Update the density of the plant */
    public void updateDensity(Plant point) {
        int col = point.x / cellSize;
        int row = point.y / cellSize;

        // Update the density of the plant
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                Point neighborKey = new Point(c, r);
                List<Plant> neighbors = grid.get(neighborKey);

                if (neighbors != null) {
                    for (Plant neighbor : neighbors) {
                        // Calculate the distance between the points
                        double dx = point.x - neighbor.x;
                        double dy = point.y - neighbor.y;
                        double distance = dx * dx + dy * dy;
                        if (distance < NEIGHBOUR_RADIUS_SQ) {
                            // Increment their density
                            neighbor.density++;
                            point.density++;
                        }
                    }
                }
            }
        }
    }

    // *Logistic growth function */
    public void logisticGrowth(int age) {
        Arrays.stream(points).parallel().forEach(plant -> {
            if (plant.species != null)
                plant.growthFunction(age);
        });
    }


    public Plant[] copy(){
        int counter = 0;
        Plant[] copy = new Plant[points.length];
        for(Plant p: points){
            copy[counter] = new Plant(p.x, p.y, p.density, p.height, p.canopyRadius, p.age, p.vigour, p.species, p.cell);
        }
        return copy;
    }
}
