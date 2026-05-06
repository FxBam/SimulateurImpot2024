package com.kerware.simulateur;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExigencesImpotTest {

    private static final int REVENU_ABATTEMENT_MAX = 200000;
    private static final int REVENU_ABATTEMENT_MIN = 1000;
    private static final int REVENU_PARTS = 30000;
    private static final int REVENU_PROGRESSIF = 35000;
    private static final int REVENU_CEHR = 564171;
    private static final int REVENU_COUPLE_1 = 80000;
    private static final int REVENU_COUPLE_2 = 60000;
    private static final int NB_ENFANTS_TROIS = 3;
    private static final int NB_ENFANTS_UN = 1;
    private static final int NB_ENFANTS_HANDICAP_UN = 1;
    private static final double PARTS_VEUF_ATTENDUES = 3.5;
    private static final int ZERO = 0;
    private static final double DELTA = 0.0001;
    private static final int NB_PARTS_DECLARANT_SEUL = 1;
    private static final int NB_PARTS_DECLARANT_COUPLE = 2;

    // EXG_IMPOT_02
    @DisplayName("Abattement min et max par declarant")
    @Test
    void calcule_abattement_min_max() {
        ParametresImpot parametres = TestSupport.parametres();
        int attendu = parametres.getAbattementMax() + parametres.getAbattementMin();

        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            calculateur.setRevenusNetDeclarant1(REVENU_ABATTEMENT_MAX);
            calculateur.setRevenusNetDeclarant2(REVENU_ABATTEMENT_MIN);
            calculateur.setSituationFamiliale(SituationFamiliale.MARIE);
            calculateur.setNbEnfantsACharge(ZERO);
            calculateur.setNbEnfantsSituationHandicap(ZERO);
            calculateur.setParentIsole(false);
            calculateur.calculImpotSurRevenuNet();
            assertEquals(attendu, calculateur.getAbattement());
        }
    }

    // EXG_IMPOT_03
    @DisplayName("Parts veuf avec enfant, handicap et parent isole")
    @Test
    void calcule_parts_fiscales() {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            calculateur.setRevenusNetDeclarant1(REVENU_PARTS);
            calculateur.setRevenusNetDeclarant2(ZERO);
            calculateur.setSituationFamiliale(SituationFamiliale.VEUF);
            calculateur.setNbEnfantsACharge(NB_ENFANTS_UN);
            calculateur.setNbEnfantsSituationHandicap(NB_ENFANTS_HANDICAP_UN);
            calculateur.setParentIsole(true);
            calculateur.calculImpotSurRevenuNet();
            assertEquals(PARTS_VEUF_ATTENDUES, calculateur.getNbPartsFoyerFiscal(), DELTA);
        }
    }

    // EXG_IMPOT_04
    @DisplayName("Bareme progressif sur 1 part")
    @Test
    void calcule_impot_progressif() {
        ParametresImpot parametres = TestSupport.parametres();
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            calculateur.setRevenusNetDeclarant1(REVENU_PROGRESSIF);
            calculateur.setRevenusNetDeclarant2(ZERO);
            calculateur.setSituationFamiliale(SituationFamiliale.CELIBATAIRE);
            calculateur.setNbEnfantsACharge(ZERO);
            calculateur.setNbEnfantsSituationHandicap(ZERO);
            calculateur.setParentIsole(false);
            calculateur.calculImpotSurRevenuNet();

            int rfr = calculateur.getRevenuFiscalReference();
            int attendu = TestSupport.calculerImpotPourParts(
                    rfr,
                    NB_PARTS_DECLARANT_SEUL,
                    parametres);
            assertEquals(attendu, calculateur.getImpotAvantDecote());
        }
    }

    // EXG_IMPOT_05
    @DisplayName("Plafond du gain d impot par demi-part")
    @Test
    void applique_plafond_quotient_familial() {
        ParametresImpot parametres = TestSupport.parametres();
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            calculateur.setRevenusNetDeclarant1(REVENU_COUPLE_1);
            calculateur.setRevenusNetDeclarant2(REVENU_COUPLE_2);
            calculateur.setSituationFamiliale(SituationFamiliale.MARIE);
            calculateur.setNbEnfantsACharge(NB_ENFANTS_TROIS);
            calculateur.setNbEnfantsSituationHandicap(ZERO);
            calculateur.setParentIsole(false);
            calculateur.calculImpotSurRevenuNet();

            int rfr = calculateur.getRevenuFiscalReference();
            double partsFoyer = calculateur.getNbPartsFoyerFiscal();
            int attendu = TestSupport.calculerImpotAvecPlafond(
                    rfr,
                    NB_PARTS_DECLARANT_COUPLE,
                    partsFoyer,
                    parametres);
            assertEquals(attendu, calculateur.getImpotAvantDecote());
        }
    }

    // EXG_IMPOT_06
    @DisplayName("Decote pour faibles montants")
    @Test
    void calcule_decote() {
        ParametresImpot parametres = TestSupport.parametres();
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            calculateur.setRevenusNetDeclarant1(REVENU_PARTS);
            calculateur.setRevenusNetDeclarant2(ZERO);
            calculateur.setSituationFamiliale(SituationFamiliale.CELIBATAIRE);
            calculateur.setNbEnfantsACharge(ZERO);
            calculateur.setNbEnfantsSituationHandicap(ZERO);
            calculateur.setParentIsole(false);
            calculateur.calculImpotSurRevenuNet();

            int attendu = TestSupport.calculerDecote(
                    calculateur.getImpotAvantDecote(),
                    NB_PARTS_DECLARANT_SEUL,
                    parametres);
            assertEquals(attendu, calculateur.getDecote());
        }
    }

    // EXG_IMPOT_07
    @DisplayName("Contribution exceptionnelle hauts revenus")
    @Test
    void calcule_contribution_exceptionnelle() {
        ParametresImpot parametres = TestSupport.parametres();
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            calculateur.setRevenusNetDeclarant1(REVENU_CEHR);
            calculateur.setRevenusNetDeclarant2(ZERO);
            calculateur.setSituationFamiliale(SituationFamiliale.CELIBATAIRE);
            calculateur.setNbEnfantsACharge(ZERO);
            calculateur.setNbEnfantsSituationHandicap(ZERO);
            calculateur.setParentIsole(false);
            calculateur.calculImpotSurRevenuNet();

            int rfr = calculateur.getRevenuFiscalReference();
            int attendu = TestSupport.calculerContribution(
                    rfr,
                    NB_PARTS_DECLARANT_SEUL,
                    parametres);
            int base = calculateur.getImpotAvantDecote() - calculateur.getDecote();
            int contribution = calculateur.getImpotSurRevenuNet() - base;
            assertEquals(attendu, contribution);
        }
    }
}
