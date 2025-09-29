package plantsketch;

import java.util.Random;

//*Plant represents an individual plant in the landscape*/

public class Plant {
    int x, y, density; // The number of immediately surrounding plants
    double height, canopyRadius, age, vigour;
    Species species;
    Cell cell; // Cell that the plant belongs to
    final int MAX_DENSITY = 2, ETA = 12;

    final Random random = new Random();

    Plant(int x, int y) {
        this.x = x;
        this.y = y;
        density = 0;
        species = null;

        // Find the cell the plant belongs to
        int cellx = x / Landscape.SPACING;
        int celly = y / Landscape.SPACING;
        cell = Landscape.cells[celly][cellx];

        cell.plants[cell.plantCounter++] = this;

        if (cell.viabilities == null) {
            cell.computeViability();
            ;
        }
    }

    //*Copy constructor */
    Plant(int x, int y, int density, double height, double canopyRadius, double age, double vigour, Species species, Cell cell) {
        this.x = x;
        this.y = y;
        this.density = density;
        this.height = height;
        this.canopyRadius = canopyRadius;
        this.age = age;
        this.vigour = vigour;
        this.species = species;
        this.cell = cell;
    }


    // *Perform roullette wheel selection to choose a plant */
    public void roulletteWheel() {
        if(inRiver()){
            return;
        }

        double randomSelection = random.nextDouble() * cell.sumViabilities;

        double total = 0;
        Species[] SPECIES = Species.values();
        for (int i = 0; i < SPECIES.length; i++) {
            double viability = cell.viabilities[i];
            if (viability == 0)
                continue;
            total += viability;
            if (total > randomSelection) {
                species = SPECIES[i];// A species has been succesfully selected
                vigour = cell.viabilities[i];
                break;
            }
        }
    }

    // *Check if the plant is in a river */
    public boolean inRiver() {
        if (cell.sumViabilities == 0) {
            return true; // It is inside a river
        }
        return false;
    }

    // *Tree presence randomizer */
    public boolean treePresence() {
        double treePresence = random.nextInt(ETA) / 100;
        if (cell.maxViability < treePresence) {
            return false;
        }
        return true;
    }

    // *Logistic growth function*/
    public void growthFunction(int age) {
        if (species == null) // Cannot grow an empty point
            return;

        double maxHeight;
        double radiusMultiplier;

        // Check if the plant has open or closed allometry
        if (density >= MAX_DENSITY) {
            maxHeight = species.maxHeightC;
            radiusMultiplier = species.canopyRadiusC;
        } else {
            maxHeight = species.maxHeightO;
            radiusMultiplier = species.canopyRadiusO;
        }

        // Check if the selected age is feasable;
        if (age <= species.maxAge)
            this.age = random.nextInt(age);
        else
            this.age = random.nextInt((int) species.maxAge);

        this.age = this.age * vigour; // Vigour adjusted age

        // Logistic growth
        double exponant = (this.age / species.maxAge) * species.q;
        height = ((2 / (1.0 + Math.exp(exponant))) - 1) * maxHeight;
        canopyRadius = height * radiusMultiplier;
    }

    // *Logistic growth function without age randomization or vigour adjustment*/
    public void growthWithSetAge(int age) {
        if (species == null) // Cannot grow an empty point
            return;

        double maxHeight;
        double radiusMultiplier;

        // Check if the plant has open or closed allometry
        if (density > MAX_DENSITY) {
            maxHeight = species.maxHeightC;
            radiusMultiplier = species.canopyRadiusC;
        } else {
            maxHeight = species.maxHeightO;
            radiusMultiplier = species.canopyRadiusO;
        }

        // Check if the selected age is feasable;
        if (age <= species.maxAge) {
            this.age = age;
        } else {
            this.age = species.maxAge;
        }

        // Logistic growth
        double exponant = (this.age / species.maxAge) * species.q;
        height = ((2 / (1.0 + Math.exp(exponant))) - 1) * maxHeight;
        canopyRadius = height * radiusMultiplier;
    }

    public void growthWithSetHeight(double height) {
        if (species == null) // Cannot grow an empty point
            return;

        double maxHeight;
        double radiusMultiplier;

        // Check if the plant has open or closed allometry
        if (density > MAX_DENSITY) {
            maxHeight = species.maxHeightC;
            radiusMultiplier = species.canopyRadiusC;
        } else {
            maxHeight = species.maxHeightO;
            radiusMultiplier = species.canopyRadiusO;
        }

        // Check if the selected height is feasable;
        if (height <= maxHeight) {
            this.height = height;
        } else {
            this.height = maxHeight;
        }

        double ratio = height / maxHeight;
        double exponent = Math.log((2.0 / (ratio + 1.0)) - 1.0);
        this.age = (exponent / species.q) * species.maxAge;
        canopyRadius = height * radiusMultiplier;
    }

    public void growthWithSetCanopyRadius(double canopyRadius) {
        if (species == null) // Cannot grow an empty point
            return;

        double maxHeight;
        double radiusMultiplier;

        // Check if the plant has open or closed allometry
        if (density > MAX_DENSITY) {
            maxHeight = species.maxHeightC;
            radiusMultiplier = species.canopyRadiusC;
        } else {
            maxHeight = species.maxHeightO;
            radiusMultiplier = species.canopyRadiusO;
        }

        this.height = canopyRadius / radiusMultiplier;
        double ratio = canopyRadius / (radiusMultiplier * maxHeight);
        double exponent = Math.log((2.0 / (ratio + 1.0)) - 1.0);
        this.age = (exponent / species.q) * species.maxAge;
    }

    public boolean equals(Plant plant) {
        boolean b = false;
        if (plant.x == this.x && plant.y == this.y) {
            b = true;
        }
        return b;
    }
}