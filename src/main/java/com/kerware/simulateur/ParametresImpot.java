package com.kerware.simulateur;

import java.util.Arrays;

public final class ParametresImpot {

    private final int[] limitesTranches;
    private final double[] tauxTranches;
    private final double tauxAbattement;
    private final int abattementMax;
    private final int abattementMin;
    private final double plafondDemiPart;
    private final int seuilDecoteDeclarantSeul;
    private final int seuilDecoteDeclarantCouple;
    private final int decoteMaxDeclarantSeul;
    private final int decoteMaxDeclarantCouple;
    private final double tauxDecote;
    private final int cehrSeuil1Celibataire;
    private final int cehrSeuil2Celibataire;
    private final int cehrSeuil1Couple;
    private final int cehrSeuil2Couple;
    private final double cehrTaux1;
    private final double cehrTaux2;
    private final int maxEnfants;

    public ParametresImpot(
            int[] limitesTranchesParam,
            double[] tauxTranchesParam,
            double tauxAbattementParam,
            int abattementMaxParam,
            int abattementMinParam,
            double plafondDemiPartParam,
            int seuilDecoteDeclarantSeulParam,
            int seuilDecoteDeclarantCoupleParam,
            int decoteMaxDeclarantSeulParam,
            int decoteMaxDeclarantCoupleParam,
            double tauxDecoteParam,
            int cehrSeuil1CelibataireParam,
            int cehrSeuil2CelibataireParam,
            int cehrSeuil1CoupleParam,
            int cehrSeuil2CoupleParam,
            double cehrTaux1Param,
            double cehrTaux2Param,
            int maxEnfantsParam) {
        this.limitesTranches = Arrays.copyOf(
                limitesTranchesParam,
                limitesTranchesParam.length);
        this.tauxTranches = Arrays.copyOf(tauxTranchesParam, tauxTranchesParam.length);
        this.tauxAbattement = tauxAbattementParam;
        this.abattementMax = abattementMaxParam;
        this.abattementMin = abattementMinParam;
        this.plafondDemiPart = plafondDemiPartParam;
        this.seuilDecoteDeclarantSeul = seuilDecoteDeclarantSeulParam;
        this.seuilDecoteDeclarantCouple = seuilDecoteDeclarantCoupleParam;
        this.decoteMaxDeclarantSeul = decoteMaxDeclarantSeulParam;
        this.decoteMaxDeclarantCouple = decoteMaxDeclarantCoupleParam;
        this.tauxDecote = tauxDecoteParam;
        this.cehrSeuil1Celibataire = cehrSeuil1CelibataireParam;
        this.cehrSeuil2Celibataire = cehrSeuil2CelibataireParam;
        this.cehrSeuil1Couple = cehrSeuil1CoupleParam;
        this.cehrSeuil2Couple = cehrSeuil2CoupleParam;
        this.cehrTaux1 = cehrTaux1Param;
        this.cehrTaux2 = cehrTaux2Param;
        this.maxEnfants = maxEnfantsParam;
    }

    public int[] getLimitesTranches() {
        return Arrays.copyOf(limitesTranches, limitesTranches.length);
    }

    public double[] getTauxTranches() {
        return Arrays.copyOf(tauxTranches, tauxTranches.length);
    }

    public double getTauxAbattement() {
        return tauxAbattement;
    }

    public int getAbattementMax() {
        return abattementMax;
    }

    public int getAbattementMin() {
        return abattementMin;
    }

    public double getPlafondDemiPart() {
        return plafondDemiPart;
    }

    public int getSeuilDecoteDeclarantSeul() {
        return seuilDecoteDeclarantSeul;
    }

    public int getSeuilDecoteDeclarantCouple() {
        return seuilDecoteDeclarantCouple;
    }

    public int getDecoteMaxDeclarantSeul() {
        return decoteMaxDeclarantSeul;
    }

    public int getDecoteMaxDeclarantCouple() {
        return decoteMaxDeclarantCouple;
    }

    public double getTauxDecote() {
        return tauxDecote;
    }

    public int getCehrSeuil1Celibataire() {
        return cehrSeuil1Celibataire;
    }

    public int getCehrSeuil2Celibataire() {
        return cehrSeuil2Celibataire;
    }

    public int getCehrSeuil1Couple() {
        return cehrSeuil1Couple;
    }

    public int getCehrSeuil2Couple() {
        return cehrSeuil2Couple;
    }

    public double getCehrTaux1() {
        return cehrTaux1;
    }

    public double getCehrTaux2() {
        return cehrTaux2;
    }

    public int getMaxEnfants() {
        return maxEnfants;
    }
}
