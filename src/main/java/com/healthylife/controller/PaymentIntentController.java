package com.healthylife.controller;

import com.healthylife.model.Cita;
import com.healthylife.model.StripePaymentRequest;
import com.healthylife.model.StripePaymentResponse;
import com.healthylife.model.Users;
import com.healthylife.repository.CitaRepository;
import com.healthylife.repository.UserRepository;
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
import java.util.Optional;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import com.healthylife.model.Users;

@RestController
public class PaymentIntentController {
	
	@Autowired
    private CitaRepository citaRepository;
	@Autowired
	private UserRepository userRepository;

	@PostMapping("/create-payment-intent")
	public StripePaymentResponse realizarPago(@RequestBody @Valid StripePaymentRequest stripeRequest,
			Authentication authentication) throws StripeException {
		
		Optional<Users> doctor = userRepository.findById(Integer.parseInt(stripeRequest.getId_doctor())); //obtenemos el id del doctor y pasrseamos
		Optional<Users> paciente = userRepository.findById(Integer.parseInt(stripeRequest.getId_paciente())); //**
		
        Cita cita = new Cita(); 
        cita.setId_doctor(doctor.get());
        cita.setId_paciente(paciente.get());
        cita.setTriaje(false);
        cita.setEstado(false);
        cita.setPrecio(stripeRequest.getAmount());
        cita.setFecha_cita_creada(new Date());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
        String fecha_cita = stripeRequest.getDate_cita();
        try {
            cita.setFecha_de_cita(dateFormat.parse(fecha_cita));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        citaRepository.save(cita);
		
		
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