package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.handlers;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details.AuthorizationProblemDetails;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details.BusinessProblemDetails;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details.InternalServerProblemDetails;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details.ValidationProblemDetails;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.InternalServerException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler({BusinessException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BusinessProblemDetails handleBusinessException(BusinessException businessException){
        BusinessProblemDetails details = new BusinessProblemDetails();
        details.setDetail(businessException.getMessage());
        return details;
    }


    @ExceptionHandler({InternalServerException.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public InternalServerProblemDetails handleInternalServerException(InternalServerException internalServerException){
        InternalServerProblemDetails details = new InternalServerProblemDetails();
        details.setDetail(internalServerException.getMessage());
        return details;
    }

    @ExceptionHandler({AuthorizationException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public AuthorizationProblemDetails handleAuthorizationException(AuthorizationException ex) {
        return new AuthorizationProblemDetails(ex.getMessage());
    }

    @ExceptionHandler({io.jsonwebtoken.JwtException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public AuthorizationProblemDetails handleJwtException(io.jsonwebtoken.JwtException ex) {
        return new AuthorizationProblemDetails(ex.getMessage());
    }


    @ExceptionHandler({MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationProblemDetails handleValidationException(MethodArgumentNotValidException exception){
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();

        Map<String,String> errorDetails = new HashMap<>();
        for (FieldError error : fieldErrors){
            String resolved = messageSource.getMessage(error, LocaleContextHolder.getLocale());
            errorDetails.put(error.getField(), resolved);
        }

        ValidationProblemDetails problemDetails = new ValidationProblemDetails();
        problemDetails.setErrors(errorDetails);
        return problemDetails;
    }
}