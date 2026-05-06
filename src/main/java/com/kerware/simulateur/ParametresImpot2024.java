package com.kerware.simulateur;

public final class ParametresImpot2024 {

    private static final int TRANCHE_0 = 0;
    private static final int TRANCHE_1 = 11294;
    private static final int TRANCHE_2 = 28797;
    private static final int TRANCHE_3 = 82341;
    private static final int TRANCHE_4 = 177106;
    private static final int TRANCHE_5 = Integer.MAX_VALUE;

    private static final double TAUX_0 = 0.0;
    private static final double TAUX_1 = 0.11;
    private static final double TAUX_2 = 0.30;
    private static final double TAUX_3 = 0.41;
    private static final double TAUX_4 = 0.45;

    private static final double TAUX_ABATTEMENT = 0.10;
    private static final int ABATTEMENT_MAX = 14171;
    private static final int ABATTEMENT_MIN = 495;

    private static final double PLAFOND_DEMI_PART = 1759;

    private static final int SEUIL_DECOTE_DECLARANT_SEUL = 1929;
    private static final int SEUIL_DECOTE_DECLARANT_COUPLE = 3191;

    private static final int DECOTE_MAX_DECLARANT_SEUL = 873;
    private static final int DECOTE_MAX_DECLARANT_COUPLE = 1444;
    private static final double TAUX_DECOTE = 0.4525;

    private static final int CEHR_SEUIL1_CELIBATAIRE = 250000;
    private static final int CEHR_SEUIL2_CELIBATAIRE = 500000;
    private static final int CEHR_SEUIL1_COUPLE = 500000;
    private static final int CEHR_SEUIL2_COUPLE = 1000000;
    private static final double CEHR_TAUX1 = 0.03;
    private static final double CEHR_TAUX2 = 0.04;

    private static final int MAX_ENFANTS = 7;

    private ParametresImpot2024() {
    }

    public static ParametresImpot build() {
        int[] limites = new int[] {
            TRANCHE_0,
            TRANCHE_1,
            TRANCHE_2,
            TRANCHE_3,
            TRANCHE_4,
            TRANCHE_5
        };
        double[] taux = new double[] {
            TAUX_0,
            TAUX_1,
            TAUX_2,
            TAUX_3,
            TAUX_4
        };
        return new ParametresImpot(
                limites,
                taux,
                TAUX_ABATTEMENT,
                ABATTEMENT_MAX,
                ABATTEMENT_MIN,
                PLAFOND_DEMI_PART,
                SEUIL_DECOTE_DECLARANT_SEUL,
                SEUIL_DECOTE_DECLARANT_COUPLE,
                DECOTE_MAX_DECLARANT_SEUL,
                DECOTE_MAX_DECLARANT_COUPLE,
                TAUX_DECOTE,
                CEHR_SEUIL1_CELIBATAIRE,
                CEHR_SEUIL2_CELIBATAIRE,
                CEHR_SEUIL1_COUPLE,
                CEHR_SEUIL2_COUPLE,
                CEHR_TAUX1,
                CEHR_TAUX2,
                MAX_ENFANTS);
    }
}
