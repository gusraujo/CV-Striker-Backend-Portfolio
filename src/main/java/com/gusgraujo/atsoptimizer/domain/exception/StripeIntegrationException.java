package com.gusgraujo.atsoptimizer.domain.exception;

public class StripeIntegrationException extends RuntimeException {

    private final String operation;
    private final String stripeErrorCode;
    private final String stripeErrorMessage;

    public StripeIntegrationException(String operation, String message) {
        super(String.format("Stripe operation '%s' failed: %s", operation, message));
        this.operation = operation;
        this.stripeErrorCode = null;
        this.stripeErrorMessage = message;
    }

    public StripeIntegrationException(String operation, String stripeErrorCode, String stripeErrorMessage, Throwable cause) {
        super(String.format("Stripe operation '%s' failed [code=%s]: %s", operation, stripeErrorCode, stripeErrorMessage), cause);
        this.operation = operation;
        this.stripeErrorCode = stripeErrorCode;
        this.stripeErrorMessage = stripeErrorMessage;
    }

    public String getOperation() { return operation; }
    public String getStripeErrorCode() { return stripeErrorCode; }
    public String getStripeErrorMessage() { return stripeErrorMessage; }
}
