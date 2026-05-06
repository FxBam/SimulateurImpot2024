package com.kerware.simulateurreusine;

import com.kerware.simulateur.ParametresImpot;

public final class CalculateurContributionExceptionnelle {

    private static final int ZERO = 0;
    private static final int NB_PARTS_DECLARANT_COUPLE = 2;

    public int calculer(
            int revenuFiscalReference,
            int partsDeclarants,
            ParametresImpot parametres) {
        int rfr = Math.max(ZERO, revenuFiscalReference);
        int seuil1 = parametres.getCehrSeuil1Celibataire();
        int seuil2 = parametres.getCehrSeuil2Celibataire();
        if (partsDeclarants == NB_PARTS_DECLARANT_COUPLE) {
            seuil1 = parametres.getCehrSeuil1Couple();
            seuil2 = parametres.getCehrSeuil2Couple();
        }
        double contribution = ZERO;
        if (rfr > seuil1) {
            double base1 = Math.min(rfr, seuil2) - seuil1;
            contribution += base1 * parametres.getCehrTaux1();
        }
        if (rfr > seuil2) {
            double base2 = rfr - seuil2;
            contribution += base2 * parametres.getCehrTaux2();
        }
        return arrondir(contribution);
    }

    private int arrondir(double valeur) {
        return (int) Math.round(valeur);
    }
}
