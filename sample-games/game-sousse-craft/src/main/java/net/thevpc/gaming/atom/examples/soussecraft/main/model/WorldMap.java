package net.thevpc.gaming.atom.examples.soussecraft.main.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.thevpc.gaming.atom.model.CellDef;
import net.thevpc.gaming.atom.model.DefaultSceneEngineModel;
import net.thevpc.gaming.atom.model.Tile;

/** A one-character-per-tile map with a small, documented terrain legend. */
public final class WorldMap {
    public static final String RESOURCE = "/net/thevpc/gaming/atom/examples/soussecraft/world.txt";
    private static final CellDef[] TERRAIN = {
        new CellDef(0, Tile.NO_WALLS, null), // meadow
        new CellDef(1, Tile.NO_WALLS, null), // sand
        new CellDef(2, Tile.WALL_BOX, null), // water
        new CellDef(3, Tile.WALL_BOX, null), // rock
        new CellDef(4, Tile.NO_WALLS, null), // forest
        new CellDef(5, Tile.NO_WALLS, null)  // road
    };

    private WorldMap() {}

    public static DefaultSceneEngineModel load() {
        try (InputStream input = WorldMap.class.getResourceAsStream(RESOURCE)) {
            if (input == null) throw new IllegalStateException("Missing world map: " + RESOURCE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            String header;
            do {
                header = reader.readLine();
            } while (header != null && (header.isEmpty() || header.startsWith("#")));
            if (header == null || !header.matches("size [0-9]+ [0-9]+"))
                throw new IllegalArgumentException("Expected 'size width height' in " + RESOURCE);
            String[] dimensions = header.split(" ");
            int width = Integer.parseInt(dimensions[1]);
            int height = Integer.parseInt(dimensions[2]);
            int[][] cells = new int[height][width];
            for (int row = 0; row < height; row++) {
                String line = reader.readLine();
                if (line == null || line.length() != width)
                    throw new IllegalArgumentException("World row " + row + " must have " + width + " tiles");
                for (int col = 0; col < width; col++) {
                    int terrain = ".:~^*=".indexOf(line.charAt(col));
                    if (terrain < 0) throw new IllegalArgumentException(
                            "Unknown terrain at " + col + "," + row + ": " + line.charAt(col));
                    cells[row][col] = terrain;
                }
            }
            if (reader.readLine() != null)
                throw new IllegalArgumentException("World has more than " + height + " rows");
            return new DefaultSceneEngineModel(cells, TERRAIN, 1, 1);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read world map", e);
        }
    }
}
