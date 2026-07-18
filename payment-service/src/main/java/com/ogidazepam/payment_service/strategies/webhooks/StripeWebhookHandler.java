package com.ogidazepam.payment_service.strategies.webhooks;

import com.ogidazepam.payment_service.services.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StripeWebhookHandler implements PaymentWebhookHandler{

    private final StripeService stripeService;
    private final PaymentCompletionService paymentCompletionService;

    @Override
    public String getProvider() {
        return "stripe";
    }

    @Override
    public void handleWebhook(String payload, String signature) throws SignatureVerificationException {
        Event event = stripeService.constructEvent(payload, signature);

        switch (event.getType()) {

            case "checkout.session.completed":

                Session session = (Session) event.getDataObjectDeserializer()
                        .getObject()
                        .orElse(null);
                if (session != null) {
                    log.info("Payment completed for session {}", session.getId());
                    paymentCompletionService.handleSucceededEvent(session.getId());
                }
                break;
            case "payment_intent.payment_failed":

                var paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
                if(paymentIntent != null){
                    String orderId = paymentIntent.getMetadata().get("orderId");
                    log.warn(
                            "Payment failed for order {}: {}",
                            orderId,
                            paymentIntent.getLastPaymentError().getMessage()
                    );
                    paymentCompletionService.handleFailedEvent(Long.parseLong(orderId));
                }
                break;
            case "checkout.session.expired":
                Session expiredSession = (Session) event.getDataObjectDeserializer()
                        .getObject()
                        .orElse(null);

                if(expiredSession != null){
                    log.warn(
                            "Payment session {} expired",
                            expiredSession.getId()
                    );
                    paymentCompletionService.handleExpirationEvent(expiredSession.getId());
                }
                break;
            default:
                log.debug(
                        "Ignoring unsupported Stripe webhook '{}'",
                        event.getType()
                );
        }
    }
}
