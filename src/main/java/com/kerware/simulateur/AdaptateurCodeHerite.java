package com.kerware.simulateur;

public final class AdaptateurCodeHerite implements ICalculateurImpot {

    private final Simulateur simulateur;
    private final ParametresImpot parametres;

    private int revenuNetDeclarant1;
    private int revenuNetDeclarant2;
    private SituationFamiliale situationFamiliale;
    private int nbEnfants;
    private int nbEnfantsHandicapes;
    private boolean parentIsole;

    public AdaptateurCodeHerite() {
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
        return simulateur.calculImpot(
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
