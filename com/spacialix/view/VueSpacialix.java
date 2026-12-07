package com.spacialix.view;

import com.spacialix.model.PlateauSpatial;
import com.spacialix.observer.Observer;

public class VueSpacialix implements Observer {

    private PlateauSpatial plateau;
    private int scoreAffiche;
    private boolean ecranFinAffiche;

    /**
     * Construit la vue et l'inscrit automatiquement comme observateur du plateau.
     *
     * @param plateau modele observe
     */
    public VueSpacialix(PlateauSpatial plateau) {
        this.plateau = plateau;
        this.scoreAffiche = plateau.getScore();
        this.ecranFinAffiche = plateau.isPartieTerminee();
        this.plateau.add(this);
    }

    /**
     * Synchronise les donnees d'affichage des que le modele notifie un changement.
     */
    @Override
    public void update() {
        this.scoreAffiche = this.plateau.getScore();
        this.ecranFinAffiche = this.plateau.isPartieTerminee();
    }

    public int getScoreAffiche() {
        return this.scoreAffiche;
    }

    public boolean isEcranFinAffiche() {
        return this.ecranFinAffiche;
    }
}
