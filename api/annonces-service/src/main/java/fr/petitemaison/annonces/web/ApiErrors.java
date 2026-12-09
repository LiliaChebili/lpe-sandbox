package fr.petitemaison.annonces.web;
import fr.petitemaison.annonces.application.AnnonceService.AnnonceIntrouvable;
import org.springframework.http.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(AnnonceIntrouvable.class)
    ProblemDetail introuvable() { return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Annonce introuvable."); }
    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class, IllegalArgumentException.class})
    ProblemDetail invalide() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Vérifiez le titre (1 à 120 caractères), la description (1 à 3000), le type DON ou TROC et la pagination.");
    }
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail conflit() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Cette annonce a changé. Actualisez la liste.");
    }
}
