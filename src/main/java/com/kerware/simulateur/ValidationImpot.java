package com.kerware.simulateur;

public final class ValidationImpot {

    private static final int ZERO = 0;

    private ValidationImpot() {
    }

    public static void valider(
            int revenuNet1,
            int revenuNet2,
            SituationFamiliale situation,
            int nbEnfants,
            int nbEnfantsHandicapes,
            boolean parentIsole,
            ParametresImpot parametres) {
        if (situation == null) {
            throw new IllegalArgumentException("Situation familiale obligatoire");
        }
        if (revenuNet1 < ZERO) {
            throw new IllegalArgumentException("Revenu net declarant 1 invalide");
        }
        if (revenuNet2 < ZERO) {
            throw new IllegalArgumentException("Revenu net declarant 2 invalide");
        }
        if (nbEnfants < ZERO || nbEnfants > parametres.getMaxEnfants()) {
            throw new IllegalArgumentException("Nombre d enfants a charge invalide");
        }
        if (nbEnfantsHandicapes < ZERO || nbEnfantsHandicapes > nbEnfants) {
            throw new IllegalArgumentException("Nombre d enfants handicapes invalide");
        }
        if (!situation.estCouple() && revenuNet2 != ZERO) {
            throw new IllegalArgumentException("Declarant 2 interdit pour une personne seule");
        }
        if (situation.estCouple() && parentIsole) {
            throw new IllegalArgumentException("Parent isole incompatible avec un couple");
        }
    }
}
