package com.kerware.simulateurreusine;

import com.kerware.simulateur.ICalculateurImpot;
import com.kerware.simulateur.ParametresImpot;
import com.kerware.simulateur.ParametresImpot2024;
import com.kerware.simulateur.SituationFamiliale;
import com.kerware.simulateur.ValidationImpot;

/**
 * Adaptateur pour le code réusiné.
 * On utilise le design pattern Adapter ici pour qu'on puisse substituer
 * l'ancien code par le nouveau sans casser les tests existants.
 * Parfait pour garantir que les calculs de 2024 et les tests CSV passent 
 * de la même manière sur l'ancien et le nouveau système.
 */
public final class AdaptateurCodeReusine implements ICalculateurImpot {

    private final Simulateur simulateur;
    private final ParametresImpot parametres;

    private int revenuNetDeclarant1;
    private int revenuNetDeclarant2;
    private SituationFamiliale situationFamiliale;
    private int nbEnfants;
    private int nbEnfantsHandicapes;
    private boolean parentIsole;

    public AdaptateurCodeReusine() {
        this.parametres = ParametresImpot2024.build();
        this.simulateur = new Simulateur(parametres);
    }

    @Override
    public void setRevenusNetDeclarant1(int rn) {
        this.revenuNetDeclarant1 = rn;
    }

    @Override
    public void setRevenusNetDeclarant2(int rn) {
        this.revenuNetDeclarant2 = rn;
    }

    @Override
    public void setSituationFamiliale(SituationFamiliale sf) {
        this.situationFamiliale = sf;
    }

    @Override
    public void setNbEnfantsACharge(int nbe) {
        this.nbEnfants = nbe;
    }

    @Override
    public void setNbEnfantsSituationHandicap(int nbesh) {
        this.nbEnfantsHandicapes = nbesh;
    }

    @Override
    public void setParentIsole(boolean pi) {
        this.parentIsole = pi;
    }

    @Override
    public int calculImpotSurRevenuNet() {
        ValidationImpot.valider(
                revenuNetDeclarant1,
                revenuNetDeclarant2,
                situationFamiliale,
                nbEnfants,
                nbEnfantsHandicapes,
                parentIsole,
                parametres);
        return simulateur.calculerImpot(
                revenuNetDeclarant1,
                revenuNetDeclarant2,
                situationFamiliale,
                nbEnfants,
                nbEnfantsHandicapes,
                parentIsole);
    }

    @Override
    public int getRevenuFiscalReference() {
        return simulateur.getRevenuFiscalReference();
    }

    @Override
    public int getAbattement() {
        return simulateur.getAbattement();
    }

    @Override
    public double getNbPartsFoyerFiscal() {
        return simulateur.getNbPartsFoyerFiscal();
    }

    @Override
    public int getImpotAvantDecote() {
        return simulateur.getImpotAvantDecote();
    }

    @Override
    public int getDecote() {
        return simulateur.getDecote();
    }

    @Override
    public int getImpotSurRevenuNet() {
        return simulateur.getImpotSurRevenuNet();
    }
}
