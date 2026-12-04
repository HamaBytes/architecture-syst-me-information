package tn.esprit.autoloc.exception;

public class MultiChoicesException extends RuntimeException {
    public MultiChoicesException(String ressource, String field, Object value) {
        super(ressource +" trouve plusieurs fois avec " + field + "'" + value+ "'");
    }
}