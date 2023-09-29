package com.healthylife.controller;

import com.healthylife.model.StripePaymentRequest;
import com.healthylife.model.StripePaymentResponse;
import com.healthylife.model.Users;
import com.healthylife.service.UserService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.HashMap;

import com.healthylife.model.Users;

@RestController
public class PaymentIntentController {

	@Autowired
	private UserService userService;

	@PostMapping("/create-payment-intent")
	public StripePaymentResponse realizarPago(@RequestBody @Valid StripePaymentRequest stripeRequest,
			Authentication authentication) throws StripeException {
		// Obtén el ID del paciente desde tu base de datos (reemplaza esto con tu lógica
		// real)
		PaymentIntentCreateParams.Builder builder = PaymentIntentCreateParams.builder()
				.setAmount(stripeRequest.getAmount() * 100L).setCurrency("usd").setAutomaticPaymentMethods(
						PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build());

		// Agregar los campos adicionales en los metadatos
		builder.putMetadata("productName", stripeRequest.getProductName())
				.putMetadata("id_paciente", stripeRequest.getId_paciente())
				.putMetadata("id_doctor", stripeRequest.getId_doctor())
				.putMetadata("date_cita", stripeRequest.getDate_cita());
		// .putMetadata("id_cita", stripeRequest.getId_cita().toString());

		PaymentIntentCreateParams params = builder.build();

		PaymentIntent intent = PaymentIntent.create(params);

		// Devuelve el client secret y el ID del intent
		return new StripePaymentResponse(intent.getId(), intent.getClientSecret());
	}
}
//Crear los parámetros para el PaymentIntent
/*
 * PaymentIntentCreateParams.Builder builder =
 * PaymentIntentCreateParams.builder() .setAmount(stripeRequest.getAmount()) //
 * Monto en centavos .setCurrency("usd") // Cambia a tu moneda local
 * .setDescription(stripeRequest.getProductName()).setReceiptEmail(stripeRequest
 * .getEmail());
 * 
 * // Agregar el ID del paciente a los metadatos builder =
 * builder.putMetadata("pacienteId", pacienteId); // Usar el ID del paciente
 * real
 * 
 * // Crear el PaymentIntent con los parámetros PaymentIntentCreateParams
 * createParams = builder.build();
 */