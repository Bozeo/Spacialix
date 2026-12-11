package com.spacialix.factory;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.spacialix.model.ZoneInterface;

public class TiledMapFactory extends AbstractMapFactory {

    private int tileSize = 32;

    public TiledMapFactory(String filePath) {
        super(filePath);
    }

    public int getTileSize() {
        return this.tileSize;
    }

    /**
     * Reads the TMX file and returns the integer matrix corresponding to the CSV layer.
     *
     * @return 2D array representing tile identifiers
     * @throws TiledMapException if the file is missing, unreadable, or malformed
     */
    @Override
    public int[][] build() throws TiledMapException {
        if (Gdx.files == null || !Gdx.files.internal(this.filePath).exists()) {
            throw new TiledMapException("Fichier TMX introuvable : " + this.filePath);
        }

        List<int[]> matrixRows = new ArrayList<int[]>();
        boolean csvReadingActive = false;

        try (BufferedReader reader = new BufferedReader(Gdx.files.internal(this.filePath).reader("UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String cleanLine = line.trim();

                if (cleanLine.startsWith("<map ") && cleanLine.contains("tilewidth=\"")) {
                    this.tileSize = extractInt(cleanLine, "tilewidth=\"");
                } else if (cleanLine.startsWith("<data") && cleanLine.contains("encoding=\"csv\"")) {
                    csvReadingActive = true;
                } else if (cleanLine.startsWith("</data>")) {
                    csvReadingActive = false;
                } else if (csvReadingActive && !cleanLine.isEmpty()) {
                    matrixRows.add(parseCsvLine(cleanLine));
                }
            }
        } catch (IOException e) {
            throw new TiledMapException("Erreur d'entree/sortie sur le fichier : " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new TiledMapException("Donnees CSV invalides dans le fichier TMX : " + e.getMessage());
        }

        if (matrixRows.isEmpty()) {
            throw new TiledMapException("Aucune donnee CSV trouvee dans : " + this.filePath);
        }

        this.matrix = convertToArray(matrixRows);
        return this.matrix;
    }

    /**
     * Extracts a named rectangular zone (plateau, suivante, score) from the TMX file
     * and converts its coordinates into LibGDX coordinate space (origin at bottom-left).
     * We used the French names "plateau", "suivante", and "score" because we named them
     * that way in the Tiled file.
     *
     * @param zoneName name of the object in Tiled
     * @return the corresponding ZoneInterface
     * @throws TiledMapException if the file is unreadable or the zone is missing
     */
    @Override
    public ZoneInterface readZone(String zoneName) throws TiledMapException {
        if (Gdx.files == null || !Gdx.files.internal(this.filePath).exists()) {
            throw new TiledMapException("Fichier TMX introuvable : " + this.filePath);
        }

        int mapHeightPx = 640;

        try (BufferedReader reader = new BufferedReader(Gdx.files.internal(this.filePath).reader("UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String cleanLine = line.trim();

                if (cleanLine.startsWith("<map ")) {
                    int tileRows = extractInt(cleanLine, "height=\"");
                    this.tileSize = extractInt(cleanLine, "tileheight=\"");
                    mapHeightPx = tileRows * this.tileSize;
                } else if (cleanLine.startsWith("<object ") && cleanLine.contains("name=\"" + zoneName + "\"")) {
                    float x = extractFloat(cleanLine, "x=\"");
                    float yTiled = extractFloat(cleanLine, "y=\"");
                    float width = extractFloat(cleanLine, "width=\"");
                    float height = extractFloat(cleanLine, "height=\"");
                    float yLibGdx = mapHeightPx - yTiled - height;
                    return new ZoneInterface(x, yLibGdx, width, height);
                }
            }
        } catch (IOException e) {
            throw new TiledMapException("Erreur lecture de la zone " + zoneName + " : " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new TiledMapException("Coordonnees invalides pour la zone " + zoneName + " : " + e.getMessage());
        }

        throw new TiledMapException("Zone introuvable dans le fichier TMX : " + zoneName);
    }

    /**
     * Converts a comma-separated line of values into an integer array.
     *
     * @param csvLine raw line extracted from the data tag
     * @return integer array for the row
     */
    private int[] parseCsvLine(String csvLine) {
        String withoutTrailingComma = csvLine.endsWith(",")
                ? csvLine.substring(0, csvLine.length() - 1)
                : csvLine;
        String[] parts = withoutTrailingComma.split(",");
        int[] values = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            values[i] = Integer.parseInt(parts[i].trim());
        }
        return values;
    }

    private int[][] convertToArray(List<int[]> rows) {
        int rowCount = rows.size();
        int colCount = rows.get(0).length;
        int[][] result = new int[rowCount][colCount];

        for (int i = 0; i < rowCount; i++) {
            result[i] = rows.get(i);
        }
        return result;
    }

    /**
     * Extracts the integer value associated with an XML attribute on a line.
     *
     * @param line XML line
     * @param key  attribute prefix (e.g., height=")
     * @return parsed integer value
     */
    private int extractInt(String line, String key) {
        int start = line.indexOf(key) + key.length();
        int end = line.indexOf("\"", start);
        return Integer.parseInt(line.substring(start, end));
    }

    /**
     * Extracts the float value associated with an XML attribute on a line.
     *
     * @param line XML line
     * @param key  attribute prefix (e.g., x=")
     * @return parsed float value
     */
    private float extractFloat(String line, String key) {
        int start = line.indexOf(key) + key.length();
        int end = line.indexOf("\"", start);
        return Float.parseFloat(line.substring(start, end));
    }
}
