package fr.petitemaison.utilisateurs.web;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class, IllegalArgumentException.class})
    ProblemDetail invalide() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
            "Vérifiez le nom affiché (1 à 80 caractères), la biographie (1000 maximum) et la ville (100 maximum).");
    }
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    ProblemDetail conflit() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Le profil a changé. Rechargez-le avant de réessayer.");
    }
}
