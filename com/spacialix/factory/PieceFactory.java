package com.spacialix.factory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.spacialix.model.PlateauSpatial;
import com.spacialix.model.Piece;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Charge toutes les pièces définies dans piece.txt et en tire une au hasard.
 */
public class PieceFactory {

    private final List<int[][]> formesChargees;
    private final Random random;

    public PieceFactory() {
        this("pieces.tmx");
    }

    public PieceFactory(String cheminFichier) {
        this.formesChargees = new ArrayList<int[][]>();
        this.random = new Random();
        chargerPieces(cheminFichier);
    }

    private void chargerPieces(String cheminFichier) {
        if (Gdx.files == null) {
            throw new IllegalStateException("LibGDX non initialisé : impossible de lire " + cheminFichier);
        }
        FileHandle handle = Gdx.files.internal(cheminFichier);
        if (!handle.exists()) {
            throw new IllegalStateException("Fichier introuvable dans assets : " + cheminFichier);
        }

        List<int[]> blocCourant = new ArrayList<int[]>();
        boolean dansDataCsv = false;

        try (BufferedReader lecteur = new BufferedReader(handle.reader("UTF-8"))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                String propre = ligne.trim();

                if (propre.startsWith("<layer ")) {
                    ajouterSiValide(blocCourant);
                    blocCourant.clear();
                } else if (propre.startsWith("<data")) {
                    dansDataCsv = true;
                } else if (propre.startsWith("</data>")) {
                    dansDataCsv = false;
                } else if (propre.startsWith("</layer>") || propre.equals("---") || propre.isEmpty()) {
                    if (!dansDataCsv || propre.startsWith("</layer>")) {
                        ajouterSiValide(blocCourant);
                        blocCourant.clear();
                    }
                } else if (propre.contains(",") || propre.matches("[0-9\\s]+")) {
                    blocCourant.add(parserLigne(propre));
                }
            }
            ajouterSiValide(blocCourant);
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Erreur de lecture de " + cheminFichier + " : " + e.getMessage(), e);
        }

        if (this.formesChargees.isEmpty()) {
            throw new IllegalStateException("Aucune pièce trouvée dans " + cheminFichier);
        }
    }

    /**
     * Choisit une pièce au hasard parmi les calques déjà définis dans le fichier de pièces
     * et la place au bord gauche de la grille.
     */
    public Piece choisirPieceParmiCalques(PlateauSpatial plateau) {
        if (plateau == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas être nul.");
        }
        if (this.formesChargees.isEmpty()) {
            throw new IllegalStateException("Aucun calque de pièce disponible.");
        }

        int indexCalque = this.random.nextInt(this.formesChargees.size());
        int[][] formeCalque = this.formesChargees.get(indexCalque);

        int colDepart = 0;
        int ligneDepart = Math.max(0, (plateau.getNbLignes() - formeCalque.length) / 2);

        return new Piece(formeCalque, colDepart, ligneDepart);
    }

    public int getNombrePieces() {
        return this.formesChargees.size();
    }

    private void ajouterSiValide(List<int[]> lignes) {
        int[][] rognee = rognerBorduresVides(lignes);
        if (rognee != null) {
            this.formesChargees.add(rognee);
        }
    }

    private int[] parserLigne(String texte) {
        String nettoye = texte.endsWith(",") ? texte.substring(0, texte.length() - 1) : texte;
        String[] elements = nettoye.contains(",") ? nettoye.split(",") : nettoye.trim().split("\\s+");
        int[] valeurs = new int[elements.length];
        for (int i = 0; i < elements.length; i++) {
            valeurs[i] = Integer.parseInt(elements[i].trim());
        }
        return valeurs;
    }

    private int[][] rognerBorduresVides(List<int[]> lignes) {
        if (lignes.isEmpty()) {
            return null;
        }
        int nbLignes = lignes.size();
        int nbCols = lignes.get(0).length;
        int minR = nbLignes, maxR = -1, minC = nbCols, maxC = -1;

        for (int r = 0; r < nbLignes; r++) {
            int[] row = lignes.get(r);
            for (int c = 0; c < row.length; c++) {
                if (row[c] != 0) {
                    if (r < minR) minR = r;
                    if (r > maxR) maxR = r;
                    if (c < minC) minC = c;
                    if (c > maxC) maxC = c;
                }
            }
        }
        if (maxR < minR || maxC < minC) {
            return null;
        }

        int h = maxR - minR + 1;
        int l = maxC - minC + 1;
        int[][] resultat = new int[h][l];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < l; c++) {
                resultat[r][c] = lignes.get(minR + r)[minC + c];
            }
        }
        return resultat;
    }
}
