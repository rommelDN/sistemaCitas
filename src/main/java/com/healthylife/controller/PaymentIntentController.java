package com.healthylife.controller;

import com.healthylife.model.StripePaymentRequest;
import com.healthylife.model.StripePaymentResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class PaymentIntentController {

	@PostMapping("/create-payment-intent")
	public StripePaymentResponse realizarPago(@RequestBody @Valid StripePaymentRequest stripeRequest,
			Authentication authentication) throws StripeException {
		
		PaymentIntentCreateParams.Builder builder = PaymentIntentCreateParams.builder()
				.setAmount(stripeRequest.getAmount() * 100L)
				.setCurrency("usd")
				.setAutomaticPaymentMethods(
						PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build()
						);

		builder.putMetadata("productName", stripeRequest.getProductName())
				.putMetadata("id_paciente", stripeRequest.getId_paciente())
				.putMetadata("id_doctor", stripeRequest.getId_doctor())
				.putMetadata("date_cita", stripeRequest.getDate_cita());

		PaymentIntentCreateParams params = builder.build();
		PaymentIntent intent = PaymentIntent.create(params);
		// Devuelve el client secret y el ID del intent
		return new StripePaymentResponse(intent.getId(), intent.getClientSecret());
	}
}
