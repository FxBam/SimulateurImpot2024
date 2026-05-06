package com.kerware.simulateurreusine;

import com.kerware.simulateur.ParametresImpot;
import com.kerware.simulateur.ParametresImpot2024;
import com.kerware.simulateur.SituationFamiliale;
import com.kerware.simulateur.ValidationImpot;

/**
 * Moteur de calcul des impôts (Version réusinée).
 * Cette classe a été restructurée pour respecter le principe de responsabilité unique (SRP).
 * Chaque étape du calcul est déléguée à un calculateur spécifique pour réduire la complexité
 * cyclomatique et faciliter la lecture.
 * 
 * @author J'ai entièrement revu la logique monolithique initiale ici.
 */
public final class Simulateur {

    private static final int ZERO = 0;
    private static final double DEMI_PART = 0.5;

    private final ParametresImpot parametres;
    private final CalculateurAbattement calculateurAbattement;
    private final CalculateurParts calculateurParts;
    private final CalculateurImpotProgressif calculateurImpot;
    private final CalculateurDecote calculateurDecote;
    private final CalculateurContributionExceptionnelle calculateurContribution;

    private int revenuNetDeclarant1;
    private int revenuNetDeclarant2;
    private SituationFamiliale situationFamiliale;
    private int nbEnfants;
    private int nbEnfantsHandicapes;
    private boolean parentIsole;

    private int revenuFiscalReference;
    private int abattementTotal;
    private int nbPartsDeclarants;
    private double nbPartsFoyer;
    private int impotAvantDecote;
    private int decote;
    private int contributionExceptionnelle;
    private int impotSurRevenuNet;

    public Simulateur() {
        this(ParametresImpot2024.build());
    }

    public Simulateur(ParametresImpot parametresImpot) {
        this.parametres = parametresImpot;
        this.calculateurAbattement = new CalculateurAbattement();
        this.calculateurParts = new CalculateurParts();
        this.calculateurImpot = new CalculateurImpotProgressif();
        this.calculateurDecote = new CalculateurDecote();
        this.calculateurContribution = new CalculateurContributionExceptionnelle();
    }

    public int calculerImpot(
            int revNet1,
            int revNet2,
            SituationFamiliale sitFam,
            int nbEnfantsACharge,
            int nbEnfantsHandicap,
            boolean parentIsoleInput) {
        ValidationImpot.valider(
                revNet1,
                revNet2,
                sitFam,
                nbEnfantsACharge,
                nbEnfantsHandicap,
                parentIsoleInput,
                parametres);

        this.revenuNetDeclarant1 = revNet1;
        this.revenuNetDeclarant2 = revNet2;
        this.situationFamiliale = sitFam;
        this.nbEnfants = nbEnfantsACharge;
        this.nbEnfantsHandicapes = nbEnfantsHandicap;
        this.parentIsole = parentIsoleInput;

        // EXG_IMPOT_02
        this.abattementTotal = calculateurAbattement.calculerTotal(
            revNet1,
            revNet2,
            sitFam.estCouple(),
            parametres);
        this.revenuFiscalReference = (revNet1 + revNet2) - abattementTotal;

        // EXG_IMPOT_03
        this.nbPartsDeclarants = calculateurParts.calculerPartsDeclarants(
            sitFam,
            nbEnfantsACharge);
        this.nbPartsFoyer = calculateurParts.calculerPartsFoyer(
                nbPartsDeclarants,
            nbEnfantsACharge,
            nbEnfantsHandicap,
            parentIsoleInput);

        // EXG_IMPOT_04 + EXG_IMPOT_05
        this.impotAvantDecote = calculerImpotAvecPlafond();

        // EXG_IMPOT_06
        this.decote = calculateurDecote.calculer(
                impotAvantDecote,
                nbPartsDeclarants,
                parametres);
        int impotApresDecote = impotAvantDecote - decote;

        // EXG_IMPOT_07
        this.contributionExceptionnelle = calculateurContribution.calculer(
                revenuFiscalReference,
                nbPartsDeclarants,
                parametres);

        // EXG_IMPOT_01
        this.impotSurRevenuNet = arrondir(impotApresDecote + contributionExceptionnelle);

        return impotSurRevenuNet;
    }

    private int calculerImpotAvecPlafond() {
        double impotDeclarants = calculerImpotPourParts(nbPartsDeclarants);
        double impotFoyer = calculerImpotPourParts(nbPartsFoyer);
        double baisseImpot = impotDeclarants - impotFoyer;

        double ecartParts = nbPartsFoyer - nbPartsDeclarants;
        double plafond = (ecartParts / DEMI_PART)
                * parametres.getPlafondDemiPart();

        if (baisseImpot >= plafond) {
            impotFoyer = impotDeclarants - plafond;
        }
        return arrondir(impotFoyer);
    }

    private double calculerImpotPourParts(double nbParts) {
        if (nbParts <= ZERO) {
            return ZERO;
        }
        double rfr = Math.max(ZERO, revenuFiscalReference);
        double revenuParPart = rfr / nbParts;
        double impotParPart = calculateurImpot.calculerParPart(revenuParPart, parametres);
        return impotParPart * nbParts;
    }

    private int arrondir(double valeur) {
        return (int) Math.round(valeur);
    }

    public int getRevenuFiscalReference() {
        return revenuFiscalReference;
    }

    public int getAbattement() {
        return abattementTotal;
    }

    public double getNbPartsFoyerFiscal() {
        return nbPartsFoyer;
    }

    public int getImpotAvantDecote() {
        return impotAvantDecote;
    }

    public int getDecote() {
        return decote;
    }

    public int getImpotSurRevenuNet() {
        return impotSurRevenuNet;
    }
}
