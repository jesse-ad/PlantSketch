package plantsketch;

import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.util.StringTokenizer;
import java.util.stream.IntStream;

import javafx.scene.control.Alert;

import java.io.FileNotFoundException;
import java.io.IOException;

//*Landscape class creates the PlantSketch landscape */

public class Landscape implements Runnable {
    static Cell[][] cells;
    static int width, height;
    static final int SPACING = 10;// Each cell in the landscape is size 10m x 10m
    static final int CELL_AREA = SPACING * SPACING;

    // Variables to compute the topographical wetness index (extension)
    private final int[] dx = { -1, 0, 1, -1, 1, -1, 0, 1 };
    private final int[] dy = { -1, -1, -1, 0, 0, 1, 1, 1 };
    private final double SQRT_TWO = Math.sqrt(2), DIAGONAL_SPACING = SPACING * SQRT_TWO;

    Thread thread;

    Landscape() {
        cells = null;
        width = 0;
        height = 0;
    }

    public void startThread() {
        thread = new Thread(this);
        thread.start();
    }

    // Reads in the data files and creates the landscape
    public void readFile(File folder) {
        // Paths to abiotic files
        String filePath = folder + File.separator + folder.getName();
        String elevationFile = filePath + ".elv";
        String sunlightFile = filePath + "_sun.txt";
        String temperatureFile = filePath + "_temp.txt";
        String moistureFile = filePath + "_wet.txt";

        try {
            // Open abiotic files
            BufferedReader elevationReader = new BufferedReader(new FileReader(new File(elevationFile)));
            BufferedReader sunlightReader = new BufferedReader(new FileReader(new File(sunlightFile)));
            BufferedReader temperatureReader = new BufferedReader(new FileReader(new File(temperatureFile)));
            BufferedReader moistureReader = new BufferedReader(new FileReader(new File(moistureFile)));

            // Read in abiotic data
            StringTokenizer elevationData = new StringTokenizer(elevationReader.readLine());
            StringTokenizer sunlightData = new StringTokenizer(sunlightReader.readLine());
            StringTokenizer temperatureData = new StringTokenizer(temperatureReader.readLine());
            StringTokenizer moistureData = new StringTokenizer(moistureReader.readLine());

            // Create the landscape
            width = Integer.parseInt(elevationData.nextToken());
            height = Integer.parseInt(elevationData.nextToken());
            cells = new Cell[height][width];

            // Skips to the next line of input containing the data
            elevationData = new StringTokenizer(elevationReader.readLine());
            sunlightData = new StringTokenizer(sunlightReader.readLine());
            temperatureData = new StringTokenizer(temperatureReader.readLine());
            moistureData = new StringTokenizer(moistureReader.readLine());

            // Create each cell in the landscape
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    double elevation = Double.parseDouble(elevationData.nextToken());
                    double sunlight = 0;
                    double temperature = 0;
                    double moisture = 0;

                    // Average sunlight, temperature and moisture over 12 months
                    for (int month = 0; month < 12; month++) {
                        sunlight += Double.parseDouble(sunlightData.nextToken());
                        temperature += Double.parseDouble(temperatureData.nextToken());
                        moisture += Double.parseDouble(moistureData.nextToken());
                    }
                    sunlight /= 12;
                    temperature /= 12;
                    moisture /= 12;

                    // Add the cell to the landscape
                    Cell cell = new Cell(x, y, elevation, sunlight, temperature, moisture);
                    cells[y][x] = cell;
                }
            }
            elevationReader.close();
            sunlightReader.close();
            temperatureReader.close();
            moistureReader.close();
        } catch (FileNotFoundException e) {
            showAlert(filePath + " does not contain the correct abiotic files\n" + e.getMessage());
        } // Temporary
        catch (IOException e) {
            e.printStackTrace();
        } // Temporary

        // Calculate the slope of every cell and compute its viability
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = cells[y][x];

                double slope = calculateSlope(cell);
                cell.slope = slope;

                // *Calculates the slope of an individual cell */
                if (cell.alpha == CELL_AREA) // Only start from the peaks of the landscape
                    findDownSlope(cell);
            }
        }
        File pngsDir = new File("PNGS"); 
        if (!pngsDir.exists()) {
           if (!pngsDir.mkdirs()) { // Use mkdirs() to create parent directories if needed
               // This is a critical failure, as image saving will fail
               System.err.println("CRITICAL ERROR: Failed to create PNGS directory.");
               showAlert("CRITICAL ERROR: Failed to create the 'PNGS' directory. Cannot save images.");
               return; // Stop execution if directory creation fails
           }
    }
        startThread();
        joinThread();
    }

    // *Calculates the slope of an individual cell */
    public double calculateSlope(Cell cell) {
        int x = cell.x;
        int y = cell.y;

        double dzdx, dzdy;

        // X direction
        if (y == 0)
            dzdx = cells[y + 1][x].elevation - cell.elevation;
        else if (y == height - 1)
            dzdx = cell.elevation - cells[y - 1][x].elevation;
        else
            dzdx = (cells[y + 1][x].elevation - cells[y - 1][x].elevation) / 2.0;

        // Y direction
        if (x == 0)
            dzdy = cells[y][x + 1].elevation - cell.elevation;
        else if (x == width - 1)
            dzdy = cell.elevation - cells[y][x - 1].elevation;
        else
            dzdy = (cells[y][x + 1].elevation - cells[y][x - 1].elevation) / 2.0;

        dzdx /= SPACING;
        dzdy /= SPACING;

        double gradientMagnitude = Math.sqrt(dzdx * dzdx + dzdy * dzdy + 1);
        double theta = Math.acos(1.0 / gradientMagnitude);
        double slope = Math.toDegrees(theta);

        return slope;
    }

    // *Find the down slope neighbour of a cell (extension)*/
    public void findDownSlope(Cell cell) {
        while (true) {
            Cell downSlopeNeighbor = null;
            double maxDownSlope = -1;

            // Find the neighboring cells
            // ChatGPT D8 neighbors
            for (int i = 0; i < dx.length; i++) {
                int nx = cell.x + dx[i];
                int ny = cell.y + dy[i];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    Cell neighbor = cells[ny][nx];

                    if (neighbor.elevation < cell.elevation) { // If the neighbour is underneath the cell
                        double distance = SPACING;
                        if (i == 0 || i == 2 || i == 5 || i == 7) // If the neighbor is diagonal to the cell
                            distance = DIAGONAL_SPACING;

                        double slopeToNeighbor = (cell.elevation - neighbor.elevation) / distance;
                        if (slopeToNeighbor > maxDownSlope) {
                            maxDownSlope = slopeToNeighbor;
                            downSlopeNeighbor = neighbor;
                        }
                    }
                }
            }
            if (downSlopeNeighbor == null) { // Reached sink or flat area
                break;
            }
            downSlopeNeighbor.alpha += cell.alpha;
            cell = downSlopeNeighbor; // Move downstream
        }
    }

    public void run() {
        // Calculate the topographical wetness index of each cell (extension)
        IntStream.range(0, Landscape.height).parallel().forEach(y -> {
            for (int x = 0; x < width; x++) {
                Cell cell = cells[y][x];

                cell.TWI = (int) Math.log(cell.alpha / cell.slope); // TWI formula
            }
        });

        PNG pngs = new PNG();
        pngs.draw();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("An Error Occured");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    public void joinThread() {
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    public Cell[][] copy(){
        Cell[][] copy = new Cell[width][height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = cells[y][x];
                copy[y][x] = new Cell(cell.x, cell.y , cell.plantCounter, cell.TWI, cell.elevation, cell.sunlight, cell.temperature, cell.moisture, cell.slope, cell.sumViabilities, cell.maxViability, cell.alpha, cell.viabilities, cell.plants);
            }
        }
        return cells;
    }
}