package com.example.claims.common;

import com.example.claims.assessment.ApprovedAmountChangedException;
import com.example.claims.assessment.AssessmentIncompleteException;
import com.example.claims.assignment.NotAssignedException;
import com.example.claims.claim.ClaimNotFoundException;
import com.example.claims.claim.InvalidClaimStatusException;
import com.example.claims.claim.WrongAnswerException;
import com.example.claims.question.QuestionNotFoundException;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** The parent class already returns standard error responses for Spring's own exceptions. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail handleBadCredentials(BadCredentialsException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ExceptionHandler(ClaimNotFoundException.class)
    ProblemDetail handleClaimNotFound(ClaimNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(QuestionNotFoundException.class)
    ProblemDetail handleQuestionNotFound(QuestionNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(WrongAnswerException.class)
    ProblemDetail handleWrongAnswer(WrongAnswerException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(NotAssignedException.class)
    ProblemDetail handleNotAssigned(NotAssignedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(InvalidClaimStatusException.class)
    ProblemDetail handleInvalidClaimStatus(InvalidClaimStatusException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(AssessmentIncompleteException.class)
    ProblemDetail handleAssessmentIncomplete(AssessmentIncompleteException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(ApprovedAmountChangedException.class)
    ProblemDetail handleApprovedAmountChanged(ApprovedAmountChangedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    /** Two people changed the same record at once, and this one was second. */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail handleConcurrentChange() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Someone else has just changed this. Reload the page and try again.");
    }

    /** Adds which fields were invalid, so the frontend can show each message beside its field. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        Map<String, String> errors = new TreeMap<>();
        exception.getFieldErrors().forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = exception.getBody();
        problem.setProperty("errors", errors);
        return handleExceptionInternal(exception, problem, headers, status, request);
    }
}
