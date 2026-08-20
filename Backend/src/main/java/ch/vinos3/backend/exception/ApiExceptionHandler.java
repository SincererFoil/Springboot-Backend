package ch.vinos3.backend.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.security.auth.login.AccountNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        return ResponseEntity
                .status(400)
                .body(new ApiErrorResponse("BAD_REQUEST", exception.getMessage()));
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountLockedException(
            AccountLockedException exception
    ) {
        return ResponseEntity
                .status(423)
                .body(new ApiErrorResponse("ACCOUNT_LOCKED", exception.getMessage()));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailAlreadyExists(
            EmailAlreadyExistsException exception
    ) {
        return ResponseEntity
                .status(409)
                .body(new ApiErrorResponse("EMAIL_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(InvalidTwoFactorCodeException.class)
    public  ResponseEntity<ApiErrorResponse> handleInvalidTwoFactorCode(
        InvalidTwoFactorCodeException exception
    ) {
        return ResponseEntity
                .status(401)
                .body(new ApiErrorResponse("INVALID_TWO_FACTOR_CODE", exception.getMessage()));
    }

    @ExceptionHandler(OutOfStockException.class)
    public  ResponseEntity<ApiErrorResponse> handleOutOfStockException(
            OutOfStockException exception
    ) {
        return ResponseEntity
                .status(409)
                .body(new ApiErrorResponse("OUT_OF_STOCK", exception.getMessage()));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public  ResponseEntity<ApiErrorResponse> handleProductNotFoundException(
            ProductNotFoundException exception
    ) {
        return ResponseEntity
                .status(404)
                .body(new ApiErrorResponse("PRODUCT_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public  ResponseEntity<ApiErrorResponse> handleAccountNotFoundException(
            AccountNotFoundException exception
    ) {
        return ResponseEntity
                .status(404)
                .body(new ApiErrorResponse("ACCOUNT_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(
            Exception exception
    ) {
        return ResponseEntity
                .status(500)
                .body(new ApiErrorResponse(
                        "INTERNAL_SERVER_ERROR",
                        "An unexpected error occurred"
                ));
    }
}
