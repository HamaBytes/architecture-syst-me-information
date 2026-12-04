package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Object id) {
        this(resource + " introuvable avec l'identifiant " + id);
    }
    public ResourceNotFoundException(String resource, String field, String value ) {
        super(resource + " introuvable avec  " + field +'"'+ value + '"' );
    }
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
