package com.csh.errors;

/**
 * Represents an API error response.
 * Used to communicate error information to clients in a structured format.
 */
public class ApiError {
    /** The HTTP status code. */
    public int status;

    /** The error message. */
    public String message;

    /** Additional error details (optional). */
    public String detail;

    /**
     * Creates an ApiError with the specified status and message.
     *
     * @param status the HTTP status code
     * @param message the error message
     * @return the created ApiError instance
     */
    public static ApiError of(int status, String message) {
        var e = new ApiError();
        e.status = status;
        e.message = message;
        return e;
    }

    /**
     * Creates an ApiError from an exception.
     *
     * @param status the HTTP status code
     * @param message the error message
     * @param ex the exception that caused the error
     * @return the created ApiError instance with exception details
     */
    public static ApiError fromException(int status, String message, Exception ex) {
        var e = new ApiError();
        e.status = status;
        e.message = message;
        e.detail = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        return e;
    }
}
