package com.vegapunk.dompetku.error.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // -- General Category (GEN) --
    GEN_INTERNAL_SERVER_ERROR("GEN_INTERNAL_SERVER_ERROR", "An internal server error occurred. Please try again later.", HttpStatus.INTERNAL_SERVER_ERROR),
    GEN_REQUEST_VALIDATION_FAILED("GEN_REQUEST_VALIDATION_FAILED", "The provided input is invalid. Please check the details.", HttpStatus.BAD_REQUEST),
    GEN_UNAUTHORIZED("GEN_UNAUTHORIZED", "You are not authorized to access this resource. Invalid or expired token.", HttpStatus.UNAUTHORIZED),
    GEN_FORBIDDEN("GEN_FORBIDDEN", "You do not have permission to perform this action.", HttpStatus.FORBIDDEN),

    // -- Authentication Category (AUTH) --
    AUTH_INVALID_CREDENTIALS("AUTH_INVALID_CREDENTIALS", "The email or password you entered is incorrect. Please try again.", HttpStatus.UNAUTHORIZED),
    AUTH_INVALID_OTP("AUTH_INVALID_OTP", "The OTP you entered is incorrect or has expired.", HttpStatus.BAD_REQUEST),
    AUTH_INVALID_REFRESH_TOKEN("AUTH_INVALID_REFRESH_TOKEN", "The refresh token is invalid or has expired.", HttpStatus.UNAUTHORIZED),

    // -- JWT Category (JWT) --
    JWT_TOKEN_INVALID("JWT_TOKEN_INVALID", "Authentication token is invalid or could not be processed. Please log in again.", HttpStatus.UNAUTHORIZED),

    // ACCOUNT EXCEPTION
    ACCOUNT_ALREADY_EXISTS("ACCOUNT_ALREADY_EXISTS", "Account already exists.", HttpStatus.CONFLICT),
    TOKEN_EXPIRED("Your session has expired. Please log in again", "A token has expired.", HttpStatus.UNAUTHORIZED),
    ACCOUNT_NOT_FOUND("ACCOUNT_NOT_FOUND", "Account not found.", HttpStatus.NOT_FOUND),

    // CATEGORY EXCEPTION
    CATEGORY_ALREADY_EXISTS("CATEGORY_ALREADY_EXISTS", "Category already exists.", HttpStatus.CONFLICT),
    CATEGORY_NOT_FOUND("CATEGORY_NOT_FOUND", "Category not found.", HttpStatus.NOT_FOUND),

    // BUDGET EXCEPTION
    BUDGET_ALREADY_EXISTS("BUDGET_ALREADY_EXISTS", "Budget already exists.", HttpStatus.CONFLICT),

    // Transaction Exception
    TRANSACTION_NOT_FOUND("TRANSACTION_NOT_FOUND", "Transaction not found.", HttpStatus.NOT_FOUND),
    INSUFFICIENT_FUNDS("INSUFFICIENT_FUNDS", "Insufficient funds.", HttpStatus.BAD_REQUEST),
    INVALID_TRANSFER_SELF("INVALID_TRANSFER_SELF", "The source and destination accounts cannot be the same for a transfer", HttpStatus.BAD_REQUEST),

    // Debt Exception
    DEBT_NOT_FOUND("DEBT_NOT_FOUND", "Debt not found.", HttpStatus.NOT_FOUND),
    DEBT_BEEN_PAID("DEBT_BEEN_PAID", "Debt has been paid.", HttpStatus.BAD_REQUEST),

    // Budget Exception
    BUDGET_NOT_FOUND("BUDGET_NOT_FOUND", "Budget not found.", HttpStatus.NOT_FOUND),

    // Onboarding setup
    ONBOARDING_SETUP_NOT_ALLOWED("ONBOARDING_SETUP_NOT_ALLOWED", "Onboarding setup is not allowed.", HttpStatus.BAD_REQUEST),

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