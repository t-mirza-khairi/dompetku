package com.vegapunk.dompetku.error.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // -- General Category (GEN) --
    GEN_INTERNAL_SERVER_ERROR("GEN_INTERNAL_SERVER_ERROR", "An internal server error occurred. Please try again later.", HttpStatus.INTERNAL_SERVER_ERROR),
    GEN_REQUEST_VALIDATION_FAILED("GEN_REQUEST_VALIDATION_FAILED", "The provided input is invalid. Please check the details.", HttpStatus.BAD_REQUEST),
    GEN_RESOURCE_NOT_FOUND("GEN_RESOURCE_NOT_FOUND", "The requested resource was not found.", HttpStatus.NOT_FOUND),
    GEN_UNAUTHORIZED("GEN_UNAUTHORIZED", "You are not authorized to access this resource. Invalid or expired token.", HttpStatus.UNAUTHORIZED),
    GEN_FORBIDDEN("GEN_FORBIDDEN", "You do not have permission to perform this action.", HttpStatus.FORBIDDEN),

    // -- Authentication Category (AUTH) --
    AUTH_EMAIL_ALREADY_EXISTS("AUTH_EMAIL_ALREADY_EXISTS", "The email address you entered is already registered. Please use a different email or log in.", HttpStatus.CONFLICT),
    AUTH_ROLE_NOT_FOUND("AUTH_ROLE_NOT_FOUND", "Default user role not found. Please contact the administrator.", HttpStatus.INTERNAL_SERVER_ERROR),
    AUTH_INVALID_OTP("AUTH_INVALID_OTP", "The OTP you entered is incorrect or has expired.", HttpStatus.BAD_REQUEST),
    AUTH_INVALID_RESET_TOKEN("AUTH_INVALID_RESET_TOKEN", "The password reset token is invalid or has expired.", HttpStatus.BAD_REQUEST),
    AUTH_INVALID_REFRESH_TOKEN("AUTH_INVALID_REFRESH_TOKEN", "The refresh token is invalid or has expired.", HttpStatus.UNAUTHORIZED),
    AUTH_INVALID_CREDENTIALS("AUTH_INVALID_CREDENTIALS", "The email or password you entered is incorrect. Please try again.", HttpStatus.UNAUTHORIZED),
    AUTH_ACCOUNT_DISABLED("AUTH_ACCOUNT_DISABLED", "Your account has been disabled. Please contact support.", HttpStatus.FORBIDDEN),
    AUTH_PASSWORD_SAME_AS_OLD("AUTH_PASSWORD_SAME_AS_OLD", "The new password cannot be the same as the old password.", HttpStatus.BAD_REQUEST),
    AUTH_USER_NOT_FOUND_FOR_ACTION("AUTH_USER_NOT_FOUND_FOR_ACTION", "User not found for the requested action.", HttpStatus.NOT_FOUND),
    AUTH_OAUTH2_PROCESSING_ERROR("AUTH_OAUTH2_PROCESSING_ERROR", "An error occurred while processing the OAuth2 login. User data might be incomplete or missing.", HttpStatus.INTERNAL_SERVER_ERROR),

    // -- JWT Category (JWT) --
    JWT_TOKEN_EXPIRED("JWT_TOKEN_EXPIRED", "Your session has expired. Please log in again.", HttpStatus.UNAUTHORIZED),
    JWT_TOKEN_INVALID_SIGNATURE("JWT_TOKEN_INVALID_SIGNATURE", "Authentication token has an invalid signature. Please log in again.", HttpStatus.UNAUTHORIZED),
    JWT_TOKEN_MALFORMED("JWT_TOKEN_MALFORMED", "Authentication token is malformed. Please log in again.", HttpStatus.UNAUTHORIZED),
    JWT_TOKEN_UNSUPPORTED("JWT_TOKEN_UNSUPPORTED", "Authentication token format is not supported. Please log in again.", HttpStatus.UNAUTHORIZED),
    JWT_TOKEN_INVALID("JWT_TOKEN_INVALID", "Authentication token is invalid or could not be processed. Please log in again.", HttpStatus.UNAUTHORIZED),

    // -- Email Category (MAIL) --
    MAIL_SENDING_FAILED("MAIL_SENDING_FAILED", "Failed to send email. Please try again later or contact support.", HttpStatus.INTERNAL_SERVER_ERROR),

    // ACCOUNT EXCEPTION
    ACCOUNT_ALREADY_EXISTS("ACCOUNT_ALREADY_EXISTS", "Account already exists.", HttpStatus.CONFLICT),
    TOKEN_EXPIRED("Your session has expired. Please log in again", "A token has expired.", HttpStatus.UNAUTHORIZED),

    ;

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}