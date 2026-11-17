package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.handlers;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details.*;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.*;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    @ExceptionHandler({DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public BusinessProblemDetails handleDataIntegrityViolationException(DataIntegrityViolationException ex) {

        BusinessProblemDetails details = new BusinessProblemDetails();
        details.setDetail("Database constraint violation.");
        return details;
    }

    @ExceptionHandler({AuthorizationException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public AuthorizationProblemDetails handleAuthorizationException(AuthorizationException ex) {
        return new AuthorizationProblemDetails(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({io.jsonwebtoken.JwtException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public AuthorizationProblemDetails handleJwtException(io.jsonwebtoken.JwtException ex) {
        return new AuthorizationProblemDetails(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler({AuthenticationException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public AuthorizationProblemDetails handleAuthenticationException(AuthenticationException ex) {
        return new AuthorizationProblemDetails(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler({NotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public NotFoundProblemDetails handleNotFoundException(NotFoundException ex) {
        NotFoundProblemDetails details = new NotFoundProblemDetails();
        details.setDetail(ex.getMessage());
        return details;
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
        // Mobil taraf tek bir mesaj gösterebilsin diye ilk hatayı "detail" alanına da yazıyoruz
        if (!fieldErrors.isEmpty()) {
            problemDetails.setDetail(errorDetails.get(fieldErrors.get(0).getField()));
        }
        return problemDetails;
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, ConversionFailedException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationProblemDetails handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Map<String, String> errors = new HashMap<>();
        String field = ex.getName() != null ? ex.getName() : "parameter";
        String resolved = messageSource.getMessage("validation.invalid", null, LocaleContextHolder.getLocale());
        errors.put(field, resolved);

        ValidationProblemDetails pd = new ValidationProblemDetails();
        pd.setErrors(errors);
        return pd;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationProblemDetails handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        Map<String, String> errors = new HashMap<>();
        Throwable cause = ex.getMostSpecificCause();

        if (cause instanceof InvalidFormatException ife) {
            String field = "request";
            for (JsonMappingException.Reference ref : ife.getPath()) {
                if (ref.getFieldName() != null) {
                    field = ref.getFieldName();
                }
            }

            if (ife.getTargetType() != null && ife.getTargetType().isEnum()) {
                Object[] constants = ife.getTargetType().getEnumConstants();
                String resolved = messageSource.getMessage("validation.enum.invalid",
                        new Object[]{field, Arrays.stream(constants).map(Object::toString).toList()},
                        LocaleContextHolder.getLocale());
                errors.put(field, resolved);
            } else {
                String resolved = messageSource.getMessage("validation.invalid",
                        null, LocaleContextHolder.getLocale());
                errors.put(field, resolved);
            }
        } else {
            String resolved = messageSource.getMessage("validation.invalid",
                    null, LocaleContextHolder.getLocale());
            errors.put("request", resolved);
        }

        ValidationProblemDetails pd = new ValidationProblemDetails();
        pd.setErrors(errors);
        return pd;
    }

    // Olmayan adres -> 404 (önceden genel handler'a düşüp 500 dönüyordu)
    @ExceptionHandler({NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public NotFoundProblemDetails handleNoResourceFound(NoResourceFoundException ex) {
        NotFoundProblemDetails details = new NotFoundProblemDetails();
        details.setDetail("Endpoint bulunamadı.");
        return details;
    }

    // Adres var ama yanlış metot (ör. GET yerine POST) -> 405
    @ExceptionHandler({HttpRequestMethodNotSupportedException.class})
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public BusinessProblemDetails handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        BusinessProblemDetails details = new BusinessProblemDetails();
        details.setDetail("Bu istek metodu desteklenmiyor.");
        return details;
    }

    @ExceptionHandler({Exception.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public InternalServerProblemDetails handleUnexpectedException(Exception ex) {
        logger.error("Unexpected application error", ex);

        InternalServerProblemDetails details = new InternalServerProblemDetails();
        details.setDetail("Unexpected application error.");
        return details;
    }

}