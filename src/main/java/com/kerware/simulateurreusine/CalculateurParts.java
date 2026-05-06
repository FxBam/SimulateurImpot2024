package com.kerware.simulateurreusine;

import com.kerware.simulateur.SituationFamiliale;

public final class CalculateurParts {

    private static final int ZERO = 0;
    private static final int NB_PREMIERS_ENFANTS = 2;
    private static final int NB_PARTS_DECLARANT_SEUL = 1;
    private static final int NB_PARTS_DECLARANT_COUPLE = 2;
    private static final double DEMI_PART = 0.5;

    public int calculerPartsDeclarants(SituationFamiliale situation, int nbEnfants) {
        if (situation.estCouple()) {
            return NB_PARTS_DECLARANT_COUPLE;
        }
        if (situation.estVeuf() && nbEnfants > ZERO) {
            return NB_PARTS_DECLARANT_COUPLE;
        }
        return NB_PARTS_DECLARANT_SEUL;
    }

    public double calculerPartsFoyer(
            int partsDeclarants,
            int nbEnfants,
            int nbEnfantsHandicapes,
            boolean parentIsole) {
        double parts = partsDeclarants;
        parts += calculerPartsEnfants(nbEnfants);
        parts += nbEnfantsHandicapes * DEMI_PART;
        if (parentIsole && nbEnfants > ZERO) {
            parts += DEMI_PART;
        }
        return parts;
    }

    private double calculerPartsEnfants(int nbEnfants) {
        if (nbEnfants <= NB_PREMIERS_ENFANTS) {
            return nbEnfants * DEMI_PART;
        }
        double partsPremiers = NB_PREMIERS_ENFANTS * DEMI_PART;
        return partsPremiers + (nbEnfants - NB_PREMIERS_ENFANTS);
    }
}
