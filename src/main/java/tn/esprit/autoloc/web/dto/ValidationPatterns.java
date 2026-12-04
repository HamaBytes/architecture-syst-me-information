package tn.esprit.autoloc.web.dto;

/** Expressions régulières partagées par les validations des DTO. */
public final class ValidationPatterns {
    public static final String TELEPHONE = "^\\+?[0-9 ]{8,20}$";
    public static final String IMMATRICULATION = "^[A-Z0-9 -]{4,20}$";

    private ValidationPatterns() {
    }
}
