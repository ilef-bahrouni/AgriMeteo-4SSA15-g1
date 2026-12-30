package com.agrimeteo.sensorservice.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/** Toutes les erreurs sortent au format Problem Details (application/problem+json). */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, "Conflit", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadRequest(IllegalArgumentException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Requete invalide", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleForbidden(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "Acces refuse", "Vous n'avez pas le droit d'effectuer cette action.");
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrity(org.springframework.dao.DataIntegrityViolationException ex) {
        return problem(HttpStatus.CONFLICT, "Conflit", "L'operation viole une contrainte d'integrite des donnees.");
    }

    // ----- Erreurs des appels OpenFeign (atelier communication synchrone) -----

    @ExceptionHandler(feign.FeignException.NotFound.class)
    public ProblemDetail handleRemoteNotFound(feign.FeignException.NotFound ex) {
        return problem(HttpStatus.NOT_FOUND, "Ressource distante introuvable",
                "La ressource demandee n'existe pas dans le service distant.");
    }

    @ExceptionHandler(feign.FeignException.Forbidden.class)
    public ProblemDetail handleRemoteForbidden(feign.FeignException.Forbidden ex) {
        return problem(HttpStatus.FORBIDDEN, "Acces refuse", "Cette parcelle appartient a un autre utilisateur.");
    }

    @ExceptionHandler(feign.codec.DecodeException.class)
    public ProblemDetail handleDecode(feign.codec.DecodeException ex) {
        return problem(HttpStatus.BAD_GATEWAY, "Reponse distante illisible",
                "Le service distant a renvoye une reponse inattendue.");
    }

    @ExceptionHandler(feign.FeignException.class)
    public ProblemDetail handleRemote(feign.FeignException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible",
                "Un service necessaire a l'operation ne repond pas. Reessayez plus tard.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Donnees invalides",
                "Un ou plusieurs champs sont invalides.");
        detail.setProperty("errors", errors);
        return handleExceptionInternal(ex, detail, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
