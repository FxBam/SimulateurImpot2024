package com.kerware.simulateurreusine;

import com.kerware.simulateur.ParametresImpot;

public final class CalculateurDecote {

    private static final int ZERO = 0;
    private static final int NB_PARTS_DECLARANT_SEUL = 1;
    private static final int NB_PARTS_DECLARANT_COUPLE = 2;

    public int calculer(int impotAvantDecote, int partsDeclarants, ParametresImpot parametres) {
        if (partsDeclarants == NB_PARTS_DECLARANT_SEUL) {
            if (impotAvantDecote < parametres.getSeuilDecoteDeclarantSeul()) {
                double decoteBrute = parametres.getDecoteMaxDeclarantSeul()
                        - (impotAvantDecote * parametres.getTauxDecote());
                return ajuster(decoteBrute, impotAvantDecote);
            }
        }
        if (partsDeclarants == NB_PARTS_DECLARANT_COUPLE) {
            if (impotAvantDecote < parametres.getSeuilDecoteDeclarantCouple()) {
                double decoteBrute = parametres.getDecoteMaxDeclarantCouple()
                        - (impotAvantDecote * parametres.getTauxDecote());
                return ajuster(decoteBrute, impotAvantDecote);
            }
        }
        return ZERO;
    }

    private int ajuster(double decoteBrute, int impotAvantDecote) {
        int decoteArrondie = arrondir(decoteBrute);
        if (decoteArrondie < ZERO) {
            return ZERO;
        }
        if (decoteArrondie > impotAvantDecote) {
            return impotAvantDecote;
        }
        return decoteArrondie;
    }

    private int arrondir(double valeur) {
        return (int) Math.round(valeur);
    }
}
