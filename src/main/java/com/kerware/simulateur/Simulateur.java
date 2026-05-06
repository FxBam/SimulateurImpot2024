package com.kerware.simulateur;

/**
 * Calculateur d'impôt d'origine (legacy).
 * Ce code était très monolithique avec pas mal de soucis Checkstyle au départ 
 * (Magic numbers, hidden fields). Le nettoyage a été fait en douceur 
 * pour le préparer sans casser la logique métier d'origine.
 */
public final class Simulateur {

    private static final int ZERO = 0;
    private static final int NB_PREMIERS_ENFANTS = 2;
    private static final int NB_PARTS_DECLARANT_SEUL = 1;
    private static final int NB_PARTS_DECLARANT_COUPLE = 2;
    private static final double DEMI_PART = 0.5;
    private static final int EXEMPLE_REVENU_COUPLE = 65000;
    private static final int EXEMPLE_REVENU_PARENT = 35000;
    private static final int EXEMPLE_REVENU_CELIB = 200000;
    private static final int EXEMPLE_NB_ENFANTS_TROIS = 3;
    private static final int EXEMPLE_NB_ENFANTS_UN = 1;

    private final ParametresImpot parametres;
    private final int[] limites;
    private final double[] taux;

    private int revenuNetDeclarant1;
    private int revenuNetDeclarant2;
    private SituationFamiliale situationFamiliale;
    private int nbEnfants;
    private int nbEnfantsHandicapes;
    private boolean parentIsole;

    private int revenuFiscalReference;
    private int abattementTotal;
    private int nbPartsDeclarants;
    private double nbPartsFoyer;
    private int impotAvantDecote;
    private int decote;
    private int contributionExceptionnelle;
    private int impotSurRevenuNet;

    public Simulateur() {
        this(ParametresImpot2024.build());
    }

    public Simulateur(ParametresImpot parametresImpot) {
        this.parametres = parametresImpot;
        this.limites = parametresImpot.getLimitesTranches();
        this.taux = parametresImpot.getTauxTranches();
    }

    // Fonction de calcul de l impot sur le revenu net en France en 2024
    public int calculImpot(
            int revNet1,
            int revNet2,
            SituationFamiliale sitFam,
            int nbEnfantsACharge,
            int nbEnfantsHandicap,
            boolean parentIsoleInput) {
        ValidationImpot.valider(
                revNet1,
                revNet2,
                sitFam,
                nbEnfantsACharge,
                nbEnfantsHandicap,
                parentIsoleInput,
                parametres);

        this.revenuNetDeclarant1 = revNet1;
        this.revenuNetDeclarant2 = revNet2;
        this.situationFamiliale = sitFam;
        this.nbEnfants = nbEnfantsACharge;
        this.nbEnfantsHandicapes = nbEnfantsHandicap;
        this.parentIsole = parentIsoleInput;

        // EXG_IMPOT_02: abattement 10% par declarant
        this.abattementTotal = calculerAbattementTotal();
        this.revenuFiscalReference = (revNet1 + revNet2) - abattementTotal;

        // EXG_IMPOT_03: parts fiscales
        this.nbPartsDeclarants = calculerPartsDeclarants();
        this.nbPartsFoyer = calculerPartsFoyer();

        // EXG_IMPOT_04 + EXG_IMPOT_05: bareme progressif et plafond
        this.impotAvantDecote = calculerImpotAvecPlafond();

        // EXG_IMPOT_06: decote
        this.decote = calculerDecote();
        int impotApresDecote = impotAvantDecote - decote;

        // EXG_IMPOT_07: contribution exceptionnelle hauts revenus
        this.contributionExceptionnelle = calculerContributionExceptionnelle();

        // EXG_IMPOT_01: arrondi a l euro le plus proche
        this.impotSurRevenuNet = arrondir(impotApresDecote + contributionExceptionnelle);

        return impotSurRevenuNet;
    }

    private int calculerAbattementTotal() {
        int abt1 = calculerAbattementPour(revenuNetDeclarant1);
        int abt2 = ZERO;
        if (situationFamiliale.estCouple()) {
            abt2 = calculerAbattementPour(revenuNetDeclarant2);
        }
        return abt1 + abt2;
    }

    private int calculerAbattementPour(int revenuNet) {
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

    private int calculerPartsDeclarants() {
        if (situationFamiliale.estCouple()) {
            return NB_PARTS_DECLARANT_COUPLE;
        }
        if (situationFamiliale.estVeuf() && nbEnfants > ZERO) {
            return NB_PARTS_DECLARANT_COUPLE;
        }
        return NB_PARTS_DECLARANT_SEUL;
    }

    private double calculerPartsFoyer() {
        double parts = nbPartsDeclarants;
        parts += calculerPartsEnfants();
        parts += nbEnfantsHandicapes * DEMI_PART;
        if (parentIsole && nbEnfants > ZERO) {
            parts += DEMI_PART;
        }
        return parts;
    }

    private double calculerPartsEnfants() {
        if (nbEnfants <= NB_PREMIERS_ENFANTS) {
            return nbEnfants * DEMI_PART;
        }
        double partsPremiers = NB_PREMIERS_ENFANTS * DEMI_PART;
        return partsPremiers + (nbEnfants - NB_PREMIERS_ENFANTS);
    }

    private int calculerImpotAvecPlafond() {
        double impotDeclarants = calculerImpotPourParts(nbPartsDeclarants);
        double impotFoyer = calculerImpotPourParts(nbPartsFoyer);
        double baisseImpot = impotDeclarants - impotFoyer;

        double ecartParts = nbPartsFoyer - nbPartsDeclarants;
        double plafond = (ecartParts / DEMI_PART)
                * parametres.getPlafondDemiPart();

        if (baisseImpot >= plafond) {
            impotFoyer = impotDeclarants - plafond;
        }
        return arrondir(impotFoyer);
    }

    private double calculerImpotPourParts(double nbParts) {
        if (nbParts <= ZERO) {
            return ZERO;
        }
        double rfr = Math.max(ZERO, revenuFiscalReference);
        double revenuParPart = rfr / nbParts;
        double impotParPart = calculerImpotProgressif(revenuParPart);
        return impotParPart * nbParts;
    }

    private double calculerImpotProgressif(double revenuParPart) {
        if (revenuParPart <= ZERO) {
            return ZERO;
        }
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

    private int calculerDecote() {
        if (nbPartsDeclarants == NB_PARTS_DECLARANT_SEUL) {
            if (impotAvantDecote < parametres.getSeuilDecoteDeclarantSeul()) {
                double decoteBrute = parametres.getDecoteMaxDeclarantSeul()
                        - (impotAvantDecote * parametres.getTauxDecote());
                return ajusterDecote(decoteBrute);
            }
        }
        if (nbPartsDeclarants == NB_PARTS_DECLARANT_COUPLE) {
            if (impotAvantDecote < parametres.getSeuilDecoteDeclarantCouple()) {
                double decoteBrute = parametres.getDecoteMaxDeclarantCouple()
                        - (impotAvantDecote * parametres.getTauxDecote());
                return ajusterDecote(decoteBrute);
            }
        }
        return ZERO;
    }

    private int ajusterDecote(double decoteBrute) {
        int decoteArrondie = arrondir(decoteBrute);
        if (decoteArrondie < ZERO) {
            return ZERO;
        }
        if (decoteArrondie > impotAvantDecote) {
            return impotAvantDecote;
        }
        return decoteArrondie;
    }

    private int calculerContributionExceptionnelle() {
        int rfr = Math.max(ZERO, revenuFiscalReference);
        int seuil1 = parametres.getCehrSeuil1Celibataire();
        int seuil2 = parametres.getCehrSeuil2Celibataire();
        if (nbPartsDeclarants == NB_PARTS_DECLARANT_COUPLE) {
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

    private int arrondir(double valeur) {
        return (int) Math.round(valeur);
    }

    public int getRevenuFiscalReference() {
        return revenuFiscalReference;
    }

    public int getAbattement() {
        return abattementTotal;
    }

    public double getNbPartsFoyerFiscal() {
        return nbPartsFoyer;
    }

    public int getImpotAvantDecote() {
        return impotAvantDecote;
    }

    public int getDecote() {
        return decote;
    }

    public int getImpotSurRevenuNet() {
        return impotSurRevenuNet;
    }

    public static void main(String[] args) {
        Simulateur simulateur = new Simulateur();
        System.out.println("Debut simulation impots 2024");

        int impot = simulateur.calculImpot(
            EXEMPLE_REVENU_COUPLE,
            EXEMPLE_REVENU_COUPLE,
            SituationFamiliale.MARIE,
            EXEMPLE_NB_ENFANTS_TROIS,
            ZERO,
            false);
        afficherResultat("Couple 3 enfants", simulateur, impot);

        impot = simulateur.calculImpot(
            EXEMPLE_REVENU_PARENT,
            ZERO,
            SituationFamiliale.DIVORCE,
            EXEMPLE_NB_ENFANTS_UN,
            ZERO,
            true);
        afficherResultat("Divorce parent isole", simulateur, impot);

        impot = simulateur.calculImpot(
            EXEMPLE_REVENU_CELIB,
            ZERO,
            SituationFamiliale.CELIBATAIRE,
            ZERO,
            ZERO,
            false);
        afficherResultat("Celibataire", simulateur, impot);
    }

    private static void afficherResultat(String label, Simulateur simulateur, int impot) {
        System.out.println("Cas: " + label);
        System.out.println("RFR: " + simulateur.getRevenuFiscalReference());
        System.out.println("Abattement: " + simulateur.getAbattement());
        System.out.println("Parts: " + simulateur.getNbPartsFoyerFiscal());
        System.out.println("Impot avant decote: " + simulateur.getImpotAvantDecote());
        System.out.println("Decote: " + simulateur.getDecote());
        System.out.println("Impot net: " + impot);
        System.out.println("---");
    }
}
