package com.kerware.simulateurreusine;

import com.kerware.simulateur.ParametresImpot;

public final class CalculateurAbattement {

    private static final int ZERO = 0;

    public int calculerTotal(
            int revenuNet1,
            int revenuNet2,
            boolean couple,
            ParametresImpot parametres) {
        int abt1 = calculerPourDeclarant(revenuNet1, parametres);
        int abt2 = ZERO;
        if (couple) {
            abt2 = calculerPourDeclarant(revenuNet2, parametres);
        }
        return abt1 + abt2;
    }

    public int calculerPourDeclarant(int revenuNet, ParametresImpot parametres) {
        if (revenuNet == ZERO) {
            return ZERO;
        }
        double abattement = revenuNet * parametres.getTauxAbattement();
        if (abattement > parametres.getAbattementMax()) {
            abattement = parametres.getAbattementMax();
        }
        if (abattement < parametres.getAbattementMin()) {
            abattement = parametres.getAbattementMin();
        }
        return arrondir(abattement);
    }

    private int arrondir(double valeur) {
        return (int) Math.round(valeur);
    }
}
