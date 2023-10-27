package com.healthylife.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.google.gson.JsonSyntaxException;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.*;
import com.stripe.net.Webhook;

@Controller
public class ServerWebHook {
	
	@Value("${stripe.webhook.secret}")
    private String webhookSecret; // Debes configurar esta propiedad en tu archivo application.properties o application.yml

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeEvent(@RequestBody String payload,
                                                    @RequestHeader("Stripe-Signature") String signature) {
        try {
            Event event = Webhook.constructEvent(payload, signature, webhookSecret);

            // Deserializa el objeto dentro del evento
            EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
            StripeObject stripeObject = dataObjectDeserializer.getObject().orElse(null);

            // Maneja el evento
            switch (event.getType()) {
                case "payment_intent.succeeded":
                    // Maneja el evento payment_intent.succeeded
                    break;
                // ... maneja otros tipos de eventos
                default:
                    System.out.println("Tipo de evento no manejado: " + event.getType());
            }

            return ResponseEntity.status(HttpStatus.OK).body("Evento de Stripe manejado exitosamente. 200 OK");
        } catch (JsonSyntaxException | SignatureVerificationException e) {
            // Maneja errores de JSON o firma inválida
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error en el manejo del evento de Stripe.");
        } catch (Exception e) {
            // Maneja otros errores
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno del servidor.");
        }
    }

}
