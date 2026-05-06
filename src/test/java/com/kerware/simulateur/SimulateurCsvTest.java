package com.kerware.simulateur;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

class SimulateurCsvTest {

    private static final int LINES_TO_SKIP = 1;
    private static final int ZERO = 0;
    private static final double DELTA = 0.0001;

    // EXG_IMPOT_01, EXG_IMPOT_02, EXG_IMPOT_03, EXG_IMPOT_04, EXG_IMPOT_05, EXG_IMPOT_06
    @DisplayName("Resultats CSV - bareme 2024")
    @ParameterizedTest(name = "Cas {index}: {1}")
    @CsvFileSource(resources = "/donnees_impots.csv", numLinesToSkip = LINES_TO_SKIP)
    void calcule_impot_depuis_csv(
            int revenusNet,
            SituationFamiliale situationFamiliale,
            int nbEnfants,
            int nbEnfantsHandicapes,
            boolean parentIsole,
            int impotAttendu,
            double partsAttendues) {
        List<ICalculateurImpot> calculateurs = TestSupport.createCalculateurs();
        for (ICalculateurImpot calculateur : calculateurs) {
            configurerCalculateur(
                    calculateur,
                    revenusNet,
                    situationFamiliale,
                    nbEnfants,
                    nbEnfantsHandicapes,
                    parentIsole);
            int impotCalcule = calculateur.calculImpotSurRevenuNet();
            assertEquals(impotAttendu, impotCalcule);
            assertEquals(partsAttendues, calculateur.getNbPartsFoyerFiscal(), DELTA);
        }
    }

    private void configurerCalculateur(
            ICalculateurImpot calculateur,
            int revenusNet,
            SituationFamiliale situationFamiliale,
            int nbEnfants,
            int nbEnfantsHandicapes,
            boolean parentIsole) {
        calculateur.setRevenusNetDeclarant1(revenusNet);
        // Le CSV fournit un revenu unique du foyer.
        calculateur.setRevenusNetDeclarant2(ZERO);
        calculateur.setSituationFamiliale(situationFamiliale);
        calculateur.setNbEnfantsACharge(nbEnfants);
        calculateur.setNbEnfantsSituationHandicap(nbEnfantsHandicapes);
        calculateur.setParentIsole(parentIsole);
    }
}
