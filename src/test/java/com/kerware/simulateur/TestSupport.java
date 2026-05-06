package com.kerware.simulateur;

import com.kerware.simulateurreusine.AdaptateurCodeReusine;
import java.util.List;

public final class TestSupport {

    private static final int ZERO = 0;
    private static final int NB_PARTS_DECLARANT_SEUL = 1;
    private static final int NB_PARTS_DECLARANT_COUPLE = 2;
    private static final double DEMI_PART = 0.5;

    private TestSupport() {
    }

    public static List<ICalculateurImpot> createCalculateurs() {
        return List.of(new AdaptateurCodeHerite(), new AdaptateurCodeReusine());
    }

    public static ParametresImpot parametres() {
        return ParametresImpot2024.build();
    }

    public static int calculerAbattementPour(int revenuNet, ParametresImpot parametres) {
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

    public static int calculerImpotPourParts(
            int revenuFiscalReference,
            double nbParts,
            ParametresImpot parametres) {
        if (nbParts <= ZERO) {
            return ZERO;
        }
        double rfr = Math.max(ZERO, revenuFiscalReference);
        double revenuParPart = rfr / nbParts;
        double impotParPart = calculerImpotProgressif(revenuParPart, parametres);
        return arrondir(impotParPart * nbParts);
    }

    public static int calculerImpotAvecPlafond(
            int revenuFiscalReference,
            int partsDeclarants,
            double partsFoyer,
            ParametresImpot parametres) {
        double impotDeclarants = calculerImpotPourParts(
                revenuFiscalReference,
                partsDeclarants,
                parametres);
        double impotFoyer = calculerImpotPourParts(
                revenuFiscalReference,
                partsFoyer,
                parametres);
        double baisseImpot = impotDeclarants - impotFoyer;

        double ecartParts = partsFoyer - partsDeclarants;
        double plafond = (ecartParts / DEMI_PART)
                * parametres.getPlafondDemiPart();

        if (baisseImpot >= plafond) {
            impotFoyer = impotDeclarants - plafond;
        }
        return arrondir(impotFoyer);
    }

    public static int calculerDecote(
            int impotAvantDecote,
            int partsDeclarants,
            ParametresImpot parametres) {
        if (partsDeclarants == NB_PARTS_DECLARANT_SEUL) {
            if (impotAvantDecote < parametres.getSeuilDecoteDeclarantSeul()) {
                double decoteBrute = parametres.getDecoteMaxDeclarantSeul()
                        - (impotAvantDecote * parametres.getTauxDecote());
                return ajusterDecote(decoteBrute, impotAvantDecote);
            }
        }
        if (partsDeclarants == NB_PARTS_DECLARANT_COUPLE) {
            if (impotAvantDecote < parametres.getSeuilDecoteDeclarantCouple()) {
                double decoteBrute = parametres.getDecoteMaxDeclarantCouple()
                        - (impotAvantDecote * parametres.getTauxDecote());
                return ajusterDecote(decoteBrute, impotAvantDecote);
            }
        }
        return ZERO;
    }

    public static int calculerContribution(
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

    private static double calculerImpotProgressif(
            double revenuParPart,
            ParametresImpot parametres) {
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

    private static int ajusterDecote(double decoteBrute, int impotAvantDecote) {
        int decoteArrondie = arrondir(decoteBrute);
        if (decoteArrondie < ZERO) {
            return ZERO;
        }
        if (decoteArrondie > impotAvantDecote) {
            return impotAvantDecote;
        }
        return decoteArrondie;
    }

    private static int arrondir(double valeur) {
        return (int) Math.round(valeur);
    }
}
