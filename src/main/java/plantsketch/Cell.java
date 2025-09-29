package plantsketch;

//*Cell represents a cell inside the landscape */

public class Cell {
    int x, y, plantCounter, TWI;
    double elevation, sunlight, temperature, moisture, slope, sumViabilities, maxViability, alpha; // Used to compute
                                                                                                   // the topographical
                                                                                                   // wetness index
                                                                                                   // (extenstion)
    double[] viabilities; // List of viabilities for each species
    Plant[] plants; // List of the plants contained within the cell
    final double STRESS_VALUE = 0.2, LOG_TWO = Math.log(0.2);
    final int MAX_NUM_PLANTS = 12;
    final Species[] SPECIES = Species.values();

    Cell(int x, int y, double elevation, double sunlight, double temperature, double moisture) {
        this.x = x;
        this.y = y;
        this.elevation = elevation;
        this.sunlight = sunlight;
        this.temperature = temperature;
        this.moisture = moisture;

        plantCounter = 0;
        TWI = 0;
        alpha = Landscape.CELL_AREA;
        plants = new Plant[MAX_NUM_PLANTS];
        viabilities = null;
    }

    //*Copy constructor */
    Cell(int x, int y , int plantCounter, int TWI, double elevation, double sunlight, double temperature, double moisture, double slope, double sumViabilities, double maxViability, double alpha, double[] viabilities, Plant[] plants){
        this.x = x;
        this.y = y;
        this.plantCounter = plantCounter;
        this.TWI = TWI;
        this.elevation = elevation;
        this.sunlight = sunlight;
        this.temperature = temperature;
        this.moisture = moisture;
        this.slope = slope;
        this.sumViabilities = sumViabilities;
        this.maxViability = maxViability;
        this.alpha = alpha;
        this.viabilities = viabilities;
        this.plants = plants;
    }

    // *Calculate the viabilities of a cell */
    public void computeViability() {
        viabilities = new double[SPECIES.length];
        maxViability = 0;

        int counter = 0;
        for (Species species : SPECIES) {
            // Calculte sunlight viability
            double ds = Math.abs(sunlight - species.sunlightC);
            double fs = (1 + STRESS_VALUE) * Math.exp(Math.pow(ds / species.sunlightR, 4.5) * LOG_TWO)
                    - STRESS_VALUE;

            // Calculate temperature viability
            double dt = Math.abs(temperature - species.temperatureC);
            double ft = (1 + STRESS_VALUE) * Math.exp(Math.pow(dt / species.temperatureR, 4.5) * LOG_TWO)
                    - STRESS_VALUE;

            // Calculate moisture viability
            double dm = Math.abs(moisture - species.moistureC);
            double fm = (1 + STRESS_VALUE) * Math.exp(Math.pow(dm / species.moistureR, 4.5) * LOG_TWO)
                    - STRESS_VALUE;

            // Calculate slope viability
            double dslope = Math.abs(slope - species.slopeC);
            double fslope = (1 + STRESS_VALUE) * Math.exp(Math.pow(dslope / species.slopeR, 4.5) * LOG_TWO)
                    - STRESS_VALUE;

            double viability = Math.min(Math.min(Math.min(fs, ft), fm), fslope);

            if (viability >= 0) {
                viabilities[counter] = viability;

                sumViabilities += viability; // Sum the viabilities
                if (viability > maxViability)
                    maxViability = viability; // Find the highest viability
            } else
                viabilities[counter] = 0; // Set negative viabilities to 0

            counter++;
        }
    }
}
