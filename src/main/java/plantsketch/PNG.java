package plantsketch;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

public class PNG {
    // Drawing variables to paint landscape
    static double minElevation = Double.MAX_VALUE, maxElevation = Double.MIN_VALUE,
            minSunlight = Double.MAX_VALUE, maxSunlight = Double.MIN_VALUE,
            minTemperature = Double.MAX_VALUE, maxTemperature = Double.MIN_VALUE,
            minMoisture = Double.MAX_VALUE, maxMoisture = Double.MIN_VALUE;

    PNG() {
        ;
    }

    // *Creates .png images to visualise the landscape */
    public void draw() {
        int width = Landscape.width;
        int height = Landscape.height;

        // Topographical wetness index moisture .png
        int numColors = 8;
        double[] filterTWI = new double[width * height];
        int counter = 0;

        BufferedImage elevationImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage sunlightImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage temperatureImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage moistureImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage TWI_image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Finding the range of values of the abiotic conditions across the landscape
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = Landscape.cells[x][y];

                if (cell.elevation < minElevation)
                    PNG.minElevation = cell.elevation;
                if (cell.elevation > maxElevation)
                    PNG.maxElevation = cell.elevation;
                if (cell.sunlight < minSunlight)
                    PNG.minSunlight = cell.sunlight;
                if (cell.sunlight > maxSunlight)
                    PNG.maxSunlight = cell.sunlight;
                if (cell.temperature < minTemperature)
                    PNG.minTemperature = cell.temperature;
                if (cell.temperature > maxTemperature)
                    PNG.maxTemperature = cell.temperature;
                if (cell.moisture < minMoisture)
                    PNG.minMoisture = cell.moisture;
                if (cell.moisture > maxMoisture)
                    PNG.maxMoisture = cell.moisture;

                if (Double.isFinite(cell.TWI))
                    filterTWI[counter++] = cell.TWI;// Remove TWI values that are infinite or NaN
            }
        }

        // sort the TWI ArrayList
        double[] TWIs = Arrays.copyOf(filterTWI, counter);
        Arrays.parallelSort(TWIs);

        // Divide the TWI values into numColors equal sections and calculate a
        // normalized color for that section
        // ChatGPT
        double[] normalizedColors = new double[numColors + 1];
        normalizedColors[0] = Double.NEGATIVE_INFINITY;
        for (int i = 1; i < numColors; i++) {
            int normalizedColor = Math.round(i * (TWIs.length - 1) / numColors);
            normalizedColors[i] = TWIs[normalizedColor];
        }
        normalizedColors[numColors] = Double.POSITIVE_INFINITY;

        IntStream.range(0, Landscape.height).parallel().forEach(y -> {
            for (int x = 0; x < width; x++) {
                Cell cell = Landscape.cells[y][x];

                // Calculate the appropriate color given the range of possible values
                // ChatGPT formula
                double normalizedGrey = (cell.elevation - minElevation) / (maxElevation - minElevation) * 255;
                double normalizedYellow = (cell.sunlight - minSunlight) / (maxSunlight - minSunlight) * 255;
                double normalizedOrange = (cell.temperature - minTemperature) / (maxTemperature - minTemperature) * 255;
                double normalizedBlue = (cell.moisture - minMoisture) / (maxMoisture - minMoisture) * 255;

                int grey = (int) normalizedGrey;
                int yellow = (int) normalizedYellow;
                int orange = (int) normalizedOrange;
                int blue = (int) normalizedBlue;

                // Find a normalized color for each TWI
                // ChatGPT formula
                int TWI_ARGB = Color.BLUE.getRGB();
                if (cell.moisture <= (maxMoisture * 0.50)) {
                    int normalizedColor = 0;
                    for (int i = 0; i < numColors; i++) {
                        if (cell.TWI >= normalizedColors[i] && cell.TWI <= normalizedColors[i + 1]) {
                            normalizedColor = i;
                            break;
                        }
                    }
                    double gradient = normalizedColor / (double) (numColors - 1);
                    int TWI_blue = (int) (70 + 185 * gradient); // 70..255
                    int TWI_green = (int) (190 - 120 * gradient); // 190..70
                    int TWI_red = (int) (240 - 120 * gradient); // 240..120
                    TWI_blue = Math.max(0, Math.min(255, TWI_blue));
                    TWI_green = Math.max(0, Math.min(255, TWI_green));
                    TWI_red = Math.max(0, Math.min(255, TWI_red));
                    TWI_ARGB = (TWI_red << 16) | (TWI_green << 8) | TWI_blue;
                }

                // ARGB values
                int elevationARGB = (0xFF << 24) | (grey << 16) | (grey << 8) | grey;
                int sunlightARGB = (0xFF << 24) | (yellow << 16) | (yellow << 8) | 0;
                int temperatureARGB = (0xFF << 24) | (255 << 16) | (orange << 8) | 0;
                int moistureARGB = (0xFF << 24) | (0 << 16) | (0 << 8) | blue;

                elevationImage.setRGB(x, y, elevationARGB);
                sunlightImage.setRGB(x, y, sunlightARGB);
                temperatureImage.setRGB(x, y, temperatureARGB);
                moistureImage.setRGB(x, y, moistureARGB);
                TWI_image.setRGB(x, y, TWI_ARGB);
            }
        });

        // Write the final results to a .png file
        try {
            ImageIO.write(elevationImage, "png", new File("PNGS/landscape.png"));
            ImageIO.write(sunlightImage, "png", new File("PNGS/sunlight.png"));
            ImageIO.write(temperatureImage, "png", new File("PNGS/temperature.png"));
            ImageIO.write(moistureImage, "png", new File("PNGS/moisture.png"));
            ImageIO.write(TWI_image, "png", new File("PNGS/TWI.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void drawElevation() {
        int width = Landscape.width;
        int height = Landscape.height;

        BufferedImage elevationImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        IntStream.range(0, Landscape.height).parallel().forEach(y -> {
            for (int x = 0; x < width; x++) {
                Cell cell = Landscape.cells[y][x];

                // Calculate the appropriate color given the range of possible values
                // ChatGPT formula
                double normalizedGrey = (cell.elevation - minElevation) / (maxElevation - minElevation) * 255;

                int grey = (int) normalizedGrey;

                // ARGB values
                int elevationARGB = (0xFF << 24) | (grey << 16) | (grey << 8) | grey;

                elevationImage.setRGB(x, y, elevationARGB);
            }
        });

        // Write the final results to a .png file
        try {
            ImageIO.write(elevationImage, "png", new File("PNGS/landscape.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void drawSunlight() {
        int width = Landscape.width;
        int height = Landscape.height;

        BufferedImage sunlightImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        IntStream.range(0, Landscape.height).parallel().forEach(y -> {
            for (int x = 0; x < width; x++) {
                Cell cell = Landscape.cells[y][x];

                // Calculate the appropriate color given the range of possible values
                // ChatGPT formula
                double normalizedYellow = (cell.sunlight - minSunlight) / (maxSunlight - minSunlight) * 255;

                int yellow = (int) normalizedYellow;

                // ARGB values
                int sunlightARGB = (0xFF << 24) | (yellow << 16) | (yellow << 8) | 0;

                sunlightImage.setRGB(x, y, sunlightARGB);
            }
        });

        // Write the final results to a .png file
        try {
            ImageIO.write(sunlightImage, "png", new File("PNGS/sunlight.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void drawMoisture() {
        int width = Landscape.width;
        int height = Landscape.height;

        BufferedImage moistureImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        IntStream.range(0, Landscape.height).parallel().forEach(y -> {
            for (int x = 0; x < width; x++) {
                Cell cell = Landscape.cells[y][x];

                // Calculate the appropriate color given the range of possible values
                // ChatGPT formula
                double normalizedBlue = (cell.moisture - minMoisture) / (maxMoisture - minMoisture) * 255;

                int blue = (int) normalizedBlue;

                // ARGB values
                int moistureARGB = (0xFF << 24) | (0 << 16) | (0 << 8) | blue;

                moistureImage.setRGB(x, y, moistureARGB);
            }
        });

        // Write the final results to a .png file
        try {
            ImageIO.write(moistureImage, "png", new File("PNGS/moisture.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void drawTemperature() {
        int width = Landscape.width;
        int height = Landscape.height;

        BufferedImage temperatureImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        IntStream.range(0, Landscape.height).parallel().forEach(y -> {
            for (int x = 0; x < width; x++) {
                Cell cell = Landscape.cells[y][x];

                // Calculate the appropriate color given the range of possible values
                // ChatGPT formula
                double normalizedOrange = (cell.temperature - minTemperature) / (maxTemperature - minTemperature) * 255;

                int orange = (int) normalizedOrange;

                // ARGB values
                int temperatureARGB = (0xFF << 24) | (255 << 16) | (orange << 8) | 0;

                temperatureImage.setRGB(x, y, temperatureARGB);
            }
        });

        // Write the final results to a .png file
        try {
            ImageIO.write(temperatureImage, "png", new File("PNGS/temperature.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}