package ch.vinos3.backend.exception;

public record ApiErrorResponse(
        String code,
        String message
) {
}
