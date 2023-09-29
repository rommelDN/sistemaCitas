package com.healthylife.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.stripe.model.Event;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.net.Webhook;
import com.stripe.model.PaymentIntent;
import org.springframework.web.servlet.view.RedirectView;

import com.healthylife.model.Cita;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.UserService;

@RestController
@RequestMapping
public class StripeWebhookController {

	@Autowired
	private UserService userService;
	@Autowired
	private CitaService citaService;

	@PostMapping("/webhook/stripe")
	public ResponseEntity<String> handleStripeEvent(@RequestBody String payload,
			@RequestHeader("Stripe-Signature") String signature) {
		// Verificar la firma de Stripe para asegurarse de que la solicitud proviene de
		// Stripe
		if (verificarFirma(payload, signature)) {
			// Analizar el evento de Stripe desde el payload
			Event event = Event.GSON.fromJson(payload, Event.class);

			// Verificar que el evento sea un pago exitoso (puedes ajustar esto según tus
			// necesidades)
			if ("payment_intent.succeeded".equals(event.getType())) {
				// Obtener el objeto raw del evento y luego verificar si es un PaymentIntent
				Object rawObject = event.getData();

				if (rawObject instanceof PaymentIntent) {
					PaymentIntent paymentIntent = (PaymentIntent) rawObject;

					// Obtener el ID del paciente directamente de los metadatos del PaymentIntent
					String pacienteIdStr = paymentIntent.getMetadata().get("id_paciente");
					String doctorIdStr = paymentIntent.getMetadata().get("id_doctor");
					String citaDateIdStr = paymentIntent.getMetadata().get("date_cita");

					if (pacienteIdStr != null) {

						Integer pacienteId = Integer.parseInt(pacienteIdStr);
						Integer doctorId = Integer.parseInt(doctorIdStr);

						Cita nuevaCita = new Cita();
						nuevaCita.setId_paciente(userService.findByid(pacienteId));
						nuevaCita.setId_doctor(userService.findByid(doctorId));
						nuevaCita.setEstado(false);
						nuevaCita.setFecha_cita_creada(new Date());
						nuevaCita.setFecha_cita_creada(new Date());
						nuevaCita.setTriaje(false);
						SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
						try {
							nuevaCita.setFecha_de_cita(dateFormat.parse(citaDateIdStr));
						} catch (ParseException e) {
							e.printStackTrace();
						}
						// Guardar la cita en la base de datos
						citaService.create(nuevaCita);

						// Enviar una respuesta exitosa a Stripe
						return ResponseEntity.ok("Evento de Stripe manejado exitosamente.");
					}
				}
			}
		}

		// Enviar una respuesta de error a Stripe
		return ResponseEntity.badRequest().body("Error en el manejo del evento de Stripe.");
	}

	// Método para verificar la firma de Stripe (debes implementarlo)
	private boolean verificarFirma(String payload, String signature) {
		try {
			// Implementa la verificación de firma aquí
			// Utiliza la clave secreta de webhook de Stripe
			String secretKey = "whsec_657bd960932a2cc9b32795c615bab255426d157d7a77b936e0f5a700d1302f60";
			// Utiliza la librería de Stripe para verificar la firma
			boolean firmaValida = Webhook.Signature.verifyHeader(payload, signature, secretKey,0);

			return firmaValida; // La firma es válida
		} catch (SignatureVerificationException e) {
			e.printStackTrace(); // Manejo de errores
			return false; // La firma no es válida
		}
	}
}
