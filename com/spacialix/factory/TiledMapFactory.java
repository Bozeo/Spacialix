package com.spacialix.factory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.spacialix.model.ZoneInterface;

/**
 * Fabrique concrete chargeant une carte ou une piece depuis un fichier Tiled (.tmx)
 * encode en CSV, ainsi que les zones d'interface definies dans le calque d'objets.
 */
public class TiledMapFactory extends AbstractMapFactory {

    private int tailleTuile = 32;

    public TiledMapFactory(String cheminFichier) {
        super(cheminFichier);
    }

    public int getTailleTuile() {
        return this.tailleTuile;
    }

    @Override
    public int[][] build() throws TiledMapException {
        File fichier = new File(this.cheminFichier);
        if (!fichier.exists() || !fichier.isFile()) {
            throw new TiledMapException("Fichier TMX introuvable : " + this.cheminFichier);
        }

        List<int[]> lignesMatrice = new ArrayList<int[]>();
        boolean lectureCsvActive = false;

        try (BufferedReader lecteur = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                String propre = ligne.trim();

                if (propre.startsWith("<map ") && propre.contains("tilewidth=\"")) {
                    this.tailleTuile = extraireEntier(propre, "tilewidth=\"");
                }

                if (propre.startsWith("<data") && propre.contains("encoding=\"csv\"")) {
                    lectureCsvActive = true;
                } else if (propre.startsWith("</data>")) {
                    lectureCsvActive = false;
                } else if (lectureCsvActive && !propre.isEmpty()) {
                    lignesMatrice.add(convertirLigneCsv(propre));
                }
            }
        } catch (IOException e) {
            throw new TiledMapException("Erreur d'entree/sortie sur le fichier : " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new TiledMapException("Donnees CSV invalides dans le fichier TMX : " + e.getMessage());
        }

        if (lignesMatrice.isEmpty()) {
            throw new TiledMapException("Aucune donnee CSV trouvee dans : " + this.cheminFichier);
        }

        return convertirEnTableau(lignesMatrice);
    }

    @Override
    public ZoneInterface lireZone(String nomZone) throws TiledMapException {
        File fichier = new File(this.cheminFichier);
        if (!fichier.exists() || !fichier.isFile()) {
            throw new TiledMapException("Fichier TMX introuvable : " + this.cheminFichier);
        }

        int hauteurCartePx = 640;

        try (BufferedReader lecteur = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                String propre = ligne.trim();

                if (propre.startsWith("<map ")) {
                    int hTuiles = extraireEntier(propre, "height=\"");
                    int tTuile = extraireEntier(propre, "tileheight=\"");
                    this.tailleTuile = tTuile;
                    hauteurCartePx = hTuiles * tTuile;
                } else if (propre.startsWith("<object ") && propre.contains("name=\"" + nomZone + "\"")) {
                    float x = extraireFlottant(propre, "x=\"");
                    float yTiled = extraireFlottant(propre, "y=\"");
                    float largeur = extraireFlottant(propre, "width=\"");
                    float hauteur = extraireFlottant(propre, "height=\"");
                    float yLibGdx = hauteurCartePx - yTiled - hauteur;
                    return new ZoneInterface(x, yLibGdx, largeur, hauteur);
                }
            }
        } catch (IOException e) {
            throw new TiledMapException("Erreur lecture de la zone " + nomZone + " : " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new TiledMapException("Coordonnees invalides pour la zone " + nomZone + " : " + e.getMessage());
        }

        throw new TiledMapException("Zone introuvable dans le fichier TMX : " + nomZone);
    }

    private int[] convertirLigneCsv(String ligneCsv) {
        String sansVirguleFinale = ligneCsv.endsWith(",")
                ? ligneCsv.substring(0, ligneCsv.length() - 1)
                : ligneCsv;
        String[] morceaux = sansVirguleFinale.split(",");
        int[] valeurs = new int[morceaux.length];

        for (int i = 0; i < morceaux.length; i++) {
            valeurs[i] = Integer.parseInt(morceaux[i].trim());
        }
        return valeurs;
    }

    private int[][] convertirEnTableau(List<int[]> lignes) {
        int nbLignes = lignes.size();
        int nbColonnes = lignes.get(0).length;
        int[][] matrice = new int[nbLignes][nbColonnes];

        for (int i = 0; i < nbLignes; i++) {
            matrice[i] = lignes.get(i);
        }
        return matrice;
    }

    private int extraireEntier(String ligne, String cle) {
        int debut = ligne.indexOf(cle) + cle.length();
        int fin = ligne.indexOf("\"", debut);
        return Integer.parseInt(ligne.substring(debut, fin));
    }

    private float extraireFlottant(String ligne, String cle) {
        int debut = ligne.indexOf(cle) + cle.length();
        int fin = ligne.indexOf("\"", debut);
        return Float.parseFloat(ligne.substring(debut, fin));
    }
}
