package plantsketch;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

//s*PDB class creates the .pdb file */
public class PDB{
    static String results;
    static int id;

    PDB() {
        id = 0;
        results = null;
    }

    public void createPDB() {
        StringBuilder sb = new StringBuilder();
        sb.append("3.0\n");
        sb.append(Landscape.width * Landscape.SPACING).append(' ').append(Landscape.height * Landscape.SPACING).append('\n');
        sb.append("1\n");
        sb.append(PinkNoise.numPlants).append('\n');

        int localId = 0;
        if (PinkNoise.points != null) {
            for (Plant plant : PinkNoise.points) {
                if (plant != null && plant.species != null) {
                    localId++;
                    sb.append(localId).append(' ')
                            .append(plant.species.mnemonic).append(' ')
                            .append(plant.x).append(' ')
                            .append(plant.y).append(' ')
                            .append(plant.height).append(' ')
                            .append(plant.canopyRadius).append(' ')
                            .append(0).append(' ')
                            .append(0).append('\n');
                }
            }
        }
        sb.append("0");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("PNGS\\PDB.pdb"))) {
            writer.write(sb.toString());
        } catch (IOException e) {
            e.printStackTrace(); // Temporary
        }
    }
}
