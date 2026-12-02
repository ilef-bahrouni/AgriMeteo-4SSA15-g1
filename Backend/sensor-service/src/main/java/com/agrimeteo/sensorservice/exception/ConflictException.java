package com.agrimeteo.sensorservice.exception;

/** -> 409 Conflict : la requete est valide mais contredit l'etat actuel des donnees. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
