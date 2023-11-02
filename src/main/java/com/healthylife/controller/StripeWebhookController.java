package com.healthylife.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.stripe.model.Event;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.net.Webhook;
import com.stripe.model.PaymentIntent;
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
	
	
	//@Value("${stripe.webhook.secret}")
    private String webhookSecret = "whsec_CdxmpptnC8hZLSXKJqxAkralxNIu03re";
	
	@PostMapping("/webhook/stripe")
	public ResponseEntity<String> handleStripeEvent(@RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) {
        Event event;

        try {
			event = Webhook.constructEvent(payload, signature, webhookSecret);
			switch (event.getType()) {
            case "payment_intent.succeeded":

            	PaymentIntent paymentIntent = (PaymentIntent) event.getData().getObject();
            	
            	String pacienteIdStr = paymentIntent.getMetadata().get("id_paciente");
            	String doctorIdStr = paymentIntent.getMetadata().get("id_doctor");
            	String citaDateIdStr = paymentIntent.getMetadata().get("date_cita");
            	
				Cita nuevaCita = new Cita();
				Users userDoc = userService.findByid(Integer.parseInt(doctorIdStr));
				Users userPac = userService.findByid(Integer.parseInt(pacienteIdStr));
				
				nuevaCita.setId_paciente(userPac);
				nuevaCita.setId_doctor(userDoc);
				nuevaCita.setEstado(false);
				nuevaCita.setFecha_cita_creada(new Date());
				nuevaCita.setTriaje(false);
				nuevaCita.setPrecio((long) 12);
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
				try {
					nuevaCita.setFecha_de_cita(dateFormat.parse(citaDateIdStr));
				} catch (ParseException e) {
					e.printStackTrace();
				}
				citaService.create(nuevaCita);
            	
                break;
            default:
            	System.out.println("Unhandled event type: " + event.getType());
			}
		} catch (SignatureVerificationException e) {
			e.printStackTrace();
		}
        return ResponseEntity.status(HttpStatus.OK).body("Evento manejado exitosamente. ");
        
    }
}
