package com.gusgraujo.atsoptimizer.infrastructure.stripe;

import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;
import com.gusgraujo.atsoptimizer.domain.exception.StripeIntegrationException;
import com.gusgraujo.atsoptimizer.domain.user.UserNamePolicy;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.Event;
import com.stripe.model.Invoice;
import com.stripe.model.StripeObject;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class StripeService {

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    @Value("${stripe.price-ids.pro-monthly:}")
    private String proMonthlyPriceId;

    @Value("${stripe.product-ids.pro-monthly:}")
    private String proMonthlyProductId;

    public record CheckoutResult(String url, String sessionId) {}

    public record WebhookEvent(
            String eventId,
            String type,
            String sessionId,
            String userId,
            String packageId,
            String creditsAmount,
            String paymentStatus,
            String purchaseType,
            String plan,
            String subscriptionId,
            String subscriptionStatus,
            Long currentPeriodEnd,
            String productId,
            String priceId,
            boolean cancelAtPeriodEnd
    ) {}

    public record SubscriptionSnapshot(
            String subscriptionId,
            String status,
            Long currentPeriodEnd,
            String productId,
            String priceId,
            boolean cancelAtPeriodEnd
    ) {}

    public String createCustomer(String email, String name) {
        try {
            String normalizedName = UserNamePolicy.normalizePersistedName(name, email);
            CustomerCreateParams.Builder paramsBuilder = CustomerCreateParams.builder()
                    .setEmail(email);
            if (normalizedName != null) {
                paramsBuilder.setName(normalizedName);
            }
            CustomerCreateParams params = paramsBuilder.build();
            Customer customer = Customer.create(params);
            return customer.getId();
        } catch (StripeException e) {
            throw new StripeIntegrationException("createCustomer", "UNKNOWN", e.getMessage(), e);
        }
    }

    public CheckoutResult createCreditPurchaseSession(String customerId, CreditPackage pkg,
                                                       String userId, String successUrl, String cancelUrl) {
        try {
            long unitAmountCentavos = pkg.price().multiply(java.math.BigDecimal.valueOf(100)).longValue();

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setCustomer(customerId)
                    .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency("brl")
                                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                            .setName(pkg.creditsAmount() + " Créditos — " + pkg.name())
                                            .setDescription("Pacote de créditos CV Striker")
                                            .build())
                                    .setUnitAmount(unitAmountCentavos)
                                    .build())
                            .setQuantity(1L)
                            .build())
                    .setPaymentIntentData(SessionCreateParams.PaymentIntentData.builder()
                            .putMetadata("userId", userId)
                            .putMetadata("packageId", pkg.id())
                            .build())
                    .putMetadata("userId", userId)
                    .putMetadata("packageId", pkg.id())
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .build();

            Session session = Session.create(params);
            return new CheckoutResult(session.getUrl(), session.getId());
        } catch (StripeException e) {
            throw new StripeIntegrationException("createCreditPurchaseSession", "UNKNOWN", e.getMessage(), e);
        }
    }

    public CheckoutResult createCustomCreditPurchaseSession(String customerId, int creditsAmount,
                                                              java.math.BigDecimal totalPrice, String userId,
                                                              String successUrl, String cancelUrl) {
        try {
            long unitAmountCentavos = totalPrice.multiply(java.math.BigDecimal.valueOf(100)).longValue();

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setCustomer(customerId)
                    .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency("brl")
                                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                            .setName(creditsAmount + " Créditos — Personalizado")
                                            .setDescription("Pacote personalizado de créditos CV Striker")
                                            .build())
                                    .setUnitAmount(unitAmountCentavos)
                                    .build())
                            .setQuantity(1L)
                            .build())
                    .setPaymentIntentData(SessionCreateParams.PaymentIntentData.builder()
                            .putMetadata("userId", userId)
                            .putMetadata("creditsAmount", String.valueOf(creditsAmount))
                            .build())
                    .putMetadata("userId", userId)
                    .putMetadata("creditsAmount", String.valueOf(creditsAmount))
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .build();

            Session session = Session.create(params);
            return new CheckoutResult(session.getUrl(), session.getId());
        } catch (StripeException e) {
            throw new StripeIntegrationException("createCustomCreditPurchaseSession", "UNKNOWN", e.getMessage(), e);
        }
    }

    public CheckoutResult createProMonthlySubscriptionSession(String customerId, String userId,
                                                              String successUrl, String cancelUrl) {
        try {
            String configuredPriceId = normalizedConfigValue(proMonthlyPriceId);
            if (configuredPriceId == null) {
                throw new StripeIntegrationException(
                        "createProMonthlySubscriptionSession",
                        "MISSING_PRICE_CONFIGURATION: stripe.price-ids.pro-monthly must be configured"
                );
            }

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                    .setCustomer(customerId)
                    .setClientReferenceId(userId)
                    .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setPrice(configuredPriceId)
                            .setQuantity(1L)
                            .build())
                    .setSubscriptionData(SessionCreateParams.SubscriptionData.builder()
                            .putMetadata("userId", userId)
                            .putMetadata("purchaseType", "subscription")
                            .putMetadata("plan", "pro")
                            .putMetadata("interval", "monthly")
                            .build())
                    .putMetadata("userId", userId)
                    .putMetadata("purchaseType", "subscription")
                    .putMetadata("plan", "pro")
                    .putMetadata("interval", "monthly")
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .build();

            Session session = Session.create(params);
            return new CheckoutResult(session.getUrl(), session.getId());
        } catch (StripeException e) {
            throw new StripeIntegrationException("createProMonthlySubscriptionSession", "UNKNOWN", e.getMessage(), e);
        }
    }

    public SubscriptionSnapshot retrieveSubscriptionSnapshot(String subscriptionId) {
        try {
            return toSnapshot(Subscription.retrieve(subscriptionId));
        } catch (StripeException e) {
            throw new StripeIntegrationException("retrieveSubscription", "UNKNOWN", e.getMessage(), e);
        }
    }

    public void validateProMonthlySubscription(SubscriptionSnapshot snapshot) {
        String configuredPriceId = normalizedConfigValue(proMonthlyPriceId);
        String configuredProductId = normalizedConfigValue(proMonthlyProductId);
        if (snapshot == null
                || configuredPriceId == null
                || configuredProductId == null
                || !configuredPriceId.equals(snapshot.priceId())
                || !configuredProductId.equals(snapshot.productId())) {
            throw new StripeIntegrationException(
                    "validateProMonthlySubscription",
                    "UNEXPECTED_SUBSCRIPTION_PRODUCT: Subscription does not match the configured Pro monthly product and price"
            );
        }
    }

    public String createBillingPortalSession(String customerId, String returnUrl) {
        try {
            com.stripe.param.billingportal.SessionCreateParams params =
                    com.stripe.param.billingportal.SessionCreateParams.builder()
                            .setCustomer(customerId)
                            .setReturnUrl(returnUrl)
                            .build();
            com.stripe.model.billingportal.Session session =
                    com.stripe.model.billingportal.Session.create(params);
            return session.getUrl();
        } catch (StripeException e) {
            throw new StripeIntegrationException("createBillingPortalSession", "UNKNOWN", e.getMessage(), e);
        }
    }

    public WebhookEvent parseWebhook(String payload, String sigHeader) {
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            String type = event.getType();

            String sessionId = null;
            String userId = null;
            String packageId = null;
            String creditsAmount = null;
            String paymentStatus = null;
            String purchaseType = null;
            String plan = null;
            String subscriptionId = null;
            String subscriptionStatus = null;
            Long currentPeriodEnd = null;
            String productId = null;
            String priceId = null;
            boolean cancelAtPeriodEnd = false;

            var deserializer = event.getDataObjectDeserializer();
            StripeObject stripeObject;
            try {
                stripeObject = deserializer.deserializeUnsafe();
            } catch (Exception ex) {
                log.error("Failed to deserialize Stripe event object (type={}, api_version={}): {}",
                        type, event.getApiVersion(), ex.getMessage());
                throw new StripeIntegrationException(
                        "parseWebhook",
                        "DESERIALIZATION_FAILED",
                        "Cannot deserialize event " + type + " (api_version=" + event.getApiVersion() + "): " + ex.getMessage(),
                        ex
                );
            }

            if (stripeObject instanceof Session session) {
                sessionId = session.getId();
                paymentStatus = session.getPaymentStatus();
                if (session.getMetadata() != null) {
                    userId = session.getMetadata().get("userId");
                    packageId = session.getMetadata().get("packageId");
                    creditsAmount = session.getMetadata().get("creditsAmount");
                    purchaseType = session.getMetadata().get("purchaseType");
                    plan = session.getMetadata().get("plan");
                }
                subscriptionId = session.getSubscription();
            } else if (stripeObject instanceof Subscription subscription) {
                SubscriptionSnapshot snapshot = toSnapshot(subscription);
                subscriptionId = snapshot.subscriptionId();
                subscriptionStatus = snapshot.status();
                currentPeriodEnd = snapshot.currentPeriodEnd();
                productId = snapshot.productId();
                priceId = snapshot.priceId();
                cancelAtPeriodEnd = snapshot.cancelAtPeriodEnd();
                if (subscription.getMetadata() != null) {
                    userId = subscription.getMetadata().get("userId");
                    purchaseType = subscription.getMetadata().get("purchaseType");
                    plan = subscription.getMetadata().get("plan");
                }
            } else if (stripeObject instanceof Invoice invoice) {
                subscriptionId = invoice.getSubscription();
            }

            return new WebhookEvent(event.getId(), type, sessionId, userId, packageId, creditsAmount, paymentStatus,
                    purchaseType, plan, subscriptionId, subscriptionStatus, currentPeriodEnd,
                    productId, priceId, cancelAtPeriodEnd);
        } catch (SignatureVerificationException e) {
            throw new IllegalArgumentException("Invalid Stripe webhook signature", e);
        }
    }

    private SubscriptionSnapshot toSnapshot(Subscription subscription) {
        String productId = null;
        String priceId = null;
        if (subscription.getItems() != null
                && subscription.getItems().getData() != null
                && !subscription.getItems().getData().isEmpty()
                && subscription.getItems().getData().getFirst().getPrice() != null) {
            priceId = subscription.getItems().getData().getFirst().getPrice().getId();
            productId = subscription.getItems().getData().getFirst().getPrice().getProduct();
        }
        return new SubscriptionSnapshot(
                subscription.getId(),
                subscription.getStatus(),
                subscription.getCurrentPeriodEnd(),
                productId,
                priceId,
                Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd())
        );
    }

    private String normalizedConfigValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
