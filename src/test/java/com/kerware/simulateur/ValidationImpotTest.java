package com.kerware.simulateur;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidationImpotTest {

    private static final int REVENU_OK = 10000;
    private static final int REVENU_NEGATIF = -1;
    private static final int NB_ENFANTS_UN = 1;
    private static final int NB_ENFANTS_DEUX = 2;
    private static final int ZERO = 0;

    private static final int NB_ENFANTS_MAX_PLUS =
            ParametresImpot2024.build().getMaxEnfants() + NB_ENFANTS_UN;

    // Validation des entrees
    @DisplayName("Revenu net negatif refuse")
    @Test
    void refuse_revenu_negatif() {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            remplirBase(calculateur);
            calculateur.setRevenusNetDeclarant1(REVENU_NEGATIF);
            assertThrows(IllegalArgumentException.class, calculateur::calculImpotSurRevenuNet);
        }
    }

    // Validation des entrees
    @DisplayName("Nombre d enfants a charge invalide")
    @Test
    void refuse_nb_enfants_trop_grand() {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            remplirBase(calculateur);
            calculateur.setNbEnfantsACharge(NB_ENFANTS_MAX_PLUS);
            assertThrows(IllegalArgumentException.class, calculateur::calculImpotSurRevenuNet);
        }
    }

    // Validation des entrees
    @DisplayName("Enfants handicapes > enfants a charge")
    @Test
    void refuse_nb_enfants_handicapes_invalide() {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            remplirBase(calculateur);
            calculateur.setNbEnfantsACharge(NB_ENFANTS_UN);
            calculateur.setNbEnfantsSituationHandicap(NB_ENFANTS_DEUX);
            assertThrows(IllegalArgumentException.class, calculateur::calculImpotSurRevenuNet);
        }
    }

    // Validation des entrees
    @DisplayName("Parent isole avec couple interdit")
    @Test
    void refuse_parent_isole_couple() {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            remplirBase(calculateur);
            calculateur.setSituationFamiliale(SituationFamiliale.MARIE);
            calculateur.setRevenusNetDeclarant2(REVENU_OK);
            calculateur.setParentIsole(true);
            assertThrows(IllegalArgumentException.class, calculateur::calculImpotSurRevenuNet);
        }
    }

    // Validation des entrees
    @DisplayName("Declarant 2 interdit pour personne seule")
    @Test
    void refuse_revenu_declarant2_pour_celibataire() {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            remplirBase(calculateur);
            calculateur.setRevenusNetDeclarant2(REVENU_OK);
            assertThrows(IllegalArgumentException.class, calculateur::calculImpotSurRevenuNet);
        }
    }

    private void remplirBase(ICalculateurImpot calculateur) {
        calculateur.setRevenusNetDeclarant1(REVENU_OK);
        calculateur.setRevenusNetDeclarant2(ZERO);
        calculateur.setSituationFamiliale(SituationFamiliale.CELIBATAIRE);
        calculateur.setNbEnfantsACharge(ZERO);
        calculateur.setNbEnfantsSituationHandicap(ZERO);
        calculateur.setParentIsole(false);
    }
}
