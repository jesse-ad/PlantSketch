package plantsketch;

import javafx.scene.paint.Color;

//*Species class represents the species of a plant */

public enum Species {
    // *Species and their attributes */
    Boxwood("Boxwood", "Buxus sempervirens", "buse", "Shrub/Tree", 3.75, 4.25, 11.75, 23.35, 27.5, 12.5, 0, 80, 9, 
    9,
            0.42, 0.42,
            300, -5, Color.CYAN),
    SnowyMespilus("Snowy Mespilus", "Amelanchier ovalis", "amov", "Shrub", 7, 5, 19.25, 15.75, 31, 9, 0, 80, 6, 
    6, 0.41,
            0.17, 50, -4,
            Color.YELLOW),
    MountainPine("Mountain Pine", "Pinus uncinata", "pimu", "Tree", 7, 5, 11.75, 23.25, 21.5, 18.5, 0, 80, 15, 
    20, 0.16,
            0.14, 400, -4,
            Color.BLUE),
    SilverFir("Silver Fir", "Abies alba", "abal", "Tree ", 5, 3, 11.75, 23.25, 31, 9, 0, 80, 40, 
    50, 0.12, 0.07, 550,
            -6,
            Color.MAGENTA),
    SilverBirch("Silver Birch", "Betula pendula", "bepe", "Tree ", 8.25, 3.75, 19.25, 15.75, 27.5, 12.5, 0, 70, 18, 
    25,
            0.2, 0.1, 120,
            -4, Color.RED),
    SessileOak("Sessile Oak", "Quercus petraea", "qupe", "Tree ", 5, 3, 19.25, 15.75, 37.5, 22.5, 0, 70, 30, 
    45, 0.38,
            0.21, 600, -7,
            Color.ORANGE),
    EuropeanBeech("European Beech", "Fagus sylvatica", "fasy", "Tree ", 5.75, 6.25, 19.25, 15.75, 37.5, 22.5, 0, 70, 35,
            50, 0.3, 0.13,
            400, -4, Color.GREEN);

    final String name, scientificName, mnemonic, form;
    double sunlightC, sunlightR, temperatureC, temperatureR, moistureC, moistureR, slopeC, slopeR, maxHeightO,
            maxHeightC, canopyRadiusO, canopyRadiusC, maxAge;
    final int q;
    final Color color;

    Species(String name, String scientificName, String mnemonic, String form, double sunlightC, double sunlightR,
            double temperatureC, double temperatureR, double moistureC, double moistureR, double slopeC, double slopeR,
            double maxHeightO, double maxHeightC, double canopyRadiusO, double canopyRadiusC, double maxAge, int q,
            Color color) {
        this.name = name;
        this.scientificName = scientificName;
        this.mnemonic = mnemonic;
        this.form = form;
        this.sunlightC = sunlightC;
        this.sunlightR = sunlightR;
        this.temperatureC = temperatureC;
        this.temperatureR = temperatureR;
        this.moistureC = moistureC;
        this.moistureR = moistureR;
        this.slopeC = slopeC;
        this.slopeR = slopeR;
        this.maxHeightO = maxHeightO;
        this.maxHeightC = maxHeightC;
        this.canopyRadiusO = canopyRadiusO;
        this.canopyRadiusC = canopyRadiusC;
        this.maxAge = maxAge;
        this.q = q;
        this.color = color;
    }

    // *Finds the species object from a species name */
    public static Species findSpecies(String speciesName) {
        Species[] SPECIES = values();
        for (Species species : SPECIES) {
            if (species.name().equalsIgnoreCase(speciesName)) {
                return species;
            }
        }
        return null;
    }

    // *Tunes the attributes of a species */
    public void setParameter(String parameterName, double value) {
        switch (parameterName.toLowerCase()) {
            case "sunlightc":
                this.sunlightC = value;
                break;
            case "sunlightr":
                this.sunlightR = value;
                break;
            case "temperaturec":
                this.temperatureC = value;
                break;
            case "temperaturer":
                this.temperatureR = value;
                break;
            case "moisturec":
                this.moistureC = value;
                break;
            case "moisturer":
                this.moistureR = value;
                break;
            case "slopec":
                this.slopeC = value;
                break;
            case "sloper":
                this.slopeR = value;
                break;
            default:
                ; // Temporary
        }
    }
}