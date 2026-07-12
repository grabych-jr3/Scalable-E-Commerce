package com.ogidazepam.payment_service.strategies.webhooks;

import com.ogidazepam.payment_service.services.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
                    paymentCompletionService.handleSucceededEvent(session.getId());
                    System.out.println("PAID");
                }
                break;
            case "payment_intent.payment_failed":

                var paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
                if(paymentIntent != null){
                    String orderId = paymentIntent.getMetadata().get("orderId");
                    paymentCompletionService.handleFailedEvent(Long.parseLong(orderId));
                    System.out.println("FAILED");
                    System.out.println("Reason: " + paymentIntent.getLastPaymentError().getMessage());
                }
                break;
            case "checkout.session.expired":
                Session expiredSession = (Session) event.getDataObjectDeserializer()
                        .getObject()
                        .orElse(null);

                if(expiredSession != null){
                    paymentCompletionService.handleExpirationEvent(expiredSession.getId());
                }
                break;
        }
    }
}
