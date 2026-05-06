package com.kerware.simulateur;

public interface ICalculateurImpot {

    void setRevenusNetDeclarant1( int rn );
    void setRevenusNetDeclarant2( int rn );
    void setSituationFamiliale( SituationFamiliale sf );
    void setNbEnfantsACharge( int nbe );
    void setNbEnfantsSituationHandicap( int nbesh );
    void setParentIsole( boolean pi );

    int calculImpotSurRevenuNet();

    int getRevenuFiscalReference();
    int getAbattement();
    double getNbPartsFoyerFiscal();
    int getImpotAvantDecote();
    int getDecote();
    int getImpotSurRevenuNet();

}
