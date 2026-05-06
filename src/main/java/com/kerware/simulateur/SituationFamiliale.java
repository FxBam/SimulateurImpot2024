package com.kerware.simulateur;

public enum SituationFamiliale {
    CELIBATAIRE,
    PACSE,
    MARIE,
    DIVORCE,
    VEUF

    ;

    public boolean estCouple() {
        return this == MARIE || this == PACSE;
    }

    public boolean estVeuf() {
        return this == VEUF;
    }
}
