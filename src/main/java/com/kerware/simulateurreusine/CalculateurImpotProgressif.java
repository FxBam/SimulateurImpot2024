package com.kerware.simulateurreusine;

import com.kerware.simulateur.ParametresImpot;

public final class CalculateurImpotProgressif {

    private static final int ZERO = 0;

    public double calculerParPart(double revenuParPart, ParametresImpot parametres) {
        if (revenuParPart <= ZERO) {
            return ZERO;
        }
        int[] limites = parametres.getLimitesTranches();
        double[] taux = parametres.getTauxTranches();
        double impot = ZERO;
        for (int i = ZERO; i < limites.length - 1; i++) {
            double borneInf = limites[i];
            double borneSup = limites[i + 1];
            if (revenuParPart <= borneInf) {
                break;
            }
            double base = Math.min(revenuParPart, borneSup) - borneInf;
            if (base > ZERO) {
                impot += base * taux[i];
            }
            if (revenuParPart < borneSup) {
                break;
            }
        }
        return impot;
    }
}
