package com.healthylife.controller;

import com.healthylife.service.UserApiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.UserApi;
import com.healthylife.model.ApiIP.API;

import jakarta.validation.Valid;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/healthylife")
public class LoginControlador {
	// Cambiar ip de Internet si no funiona
	API api = new API();

	@Autowired
	private UserApiService userApiService;

	@Autowired
	private AuthenticationManager authenticationManager;

	@GetMapping("")
	public String home(Model model, Authentication authentication) {
		model.addAttribute("title", "Healthylife");
		model.addAttribute("content", "index.html");
		if (authentication != null && authentication.isAuthenticated()) {
			String username = authentication.getName();
			model.addAttribute("loginUser", username);
		} else {
			model.addAttribute("loginUser", "Iniciar sesión");
		}
		return "index";
	}

	@PreAuthorize("isAnonymous()")
	@GetMapping("/login")
	public String login(
			@RequestParam(required = false) String logout,
			@RequestParam(required = false) String error,
			@RequestParam(required = false) String rol_unknown,
			@RequestParam(required = false) String authentication_failed,
			@RequestParam(required = false) String success,
			Model model) {

			if (logout != null) {
				model.addAttribute("showNotificationWarning", true);
				model.addAttribute("notificationMessage", "Sesión cerrada correctamente");
			}
			if (error != null) {
				model.addAttribute("showNotificationDanger", true);
				model.addAttribute("notificationMessage", "Credenciales inválidas. Por favor, inténtalo nuevamente.");
			}
			if (rol_unknown != null) {
				model.addAttribute("showNotificationDanger", true);
				model.addAttribute("notificationMessage", "Rol desconocido");
			}
			if (authentication_failed != null) {
				model.addAttribute("showNotificationDanger", true);
				model.addAttribute("notificationMessage", "Fallo en la autenticación, intentalo de nuevo");
			}
			if (success != null) {
				model.addAttribute("showNotificationSuccess", true);
				model.addAttribute("notificationMessage", "Usuario creado correctamente");
			}
			model.addAttribute("title", "Login");
			model.addAttribute("content", "login/login.html");
			return "layout_login";

	}

	@PreAuthorize("isAnonymous()")
	@GetMapping("/registro")
	public String registro(
			@RequestParam(required = false) String error_field,
			@RequestParam(required = false) String error_email_unique,
			@RequestParam(required = false) String error_dni_unique,
			@RequestParam(required = false) String error_dni,
			@RequestParam(required = false) String error_phone,
			@RequestParam(required = false) String error_password,
			Model model) {

		if (error_field != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "El campo " + error_field + " esta vacio");
		}
		if (error_email_unique != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "El email ya se encuentra registrado");
		}
		if (error_dni_unique != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "El dni ya se encuentra registrado");
		}
		if (error_dni != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "El dni lleva 8 digitos");
		}
		if (error_phone != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "El telefono lleva 9 digitos");
		}
		if (error_password != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "Las contraseñas no coinciden");
		}
		model.addAttribute("title", "Registro");
		model.addAttribute("content", "login/registro.html");
		model.addAttribute("userapi", new UserApi());
		return "layout_login";
	}
	
	@PostMapping("/registrar")
	public String registerClient(@Validated @ModelAttribute("userapi") UserApi userapi,
			 @RequestParam("repeat_password") String r_password,
			 BindingResult result,
			 Model model,
			 HttpSession session) {

		try {

			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmpty(userapi)) {
				String firstEmptyField = getFirstEmptyField(userapi);
				session.setAttribute("userapi", userapi);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_field=" + firstEmptyField;
			}

			RestTemplate restTemplate = new RestTemplate();
			String apiUrl = api.getIP() + "/api/users/";

			String nombre = userapi.getNombre();
			String apellido = userapi.getApellido();
			Integer dni = userapi.getDni();
			String email = userapi.getEmail();
			String direccion = userapi.getDireccion();
			Integer telefono = userapi.getTelefono();
			String password = userapi.getPassword();

			JSONObject json = new JSONObject();
			json.put("id_user", 3);
			json.put("nombre", nombre);
			json.put("apellido", apellido);
			json.put("dni", dni);
			json.put("email", email);
			json.put("direccion", direccion);
			json.put("telefono", telefono);
			json.put("password", password);

			// Validar el número de teléfono
			if (String.valueOf(userapi.getTelefono()).length() < 9) {
				session.setAttribute("userapi", userapi);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_phone";
			}

			// Validar el DNI
			if (String.valueOf(userapi.getDni()).length() < 8) {
				session.setAttribute("userapi", userapi);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_dni";
			}

			// Validar contraseñas
			if (!r_password.equals(userapi.getPassword())) {
				session.setAttribute("userapi", userapi);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_password";
			}


			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> requestEntity = new HttpEntity<>(json.toString(), headers);
			ResponseEntity<String> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.POST, requestEntity,String.class);


			return "redirect:/healthylife/login?success";

		} catch (HttpClientErrorException.BadRequest ex) {

			// Validar dni y email unicos
			String errorMessage = ex.getResponseBodyAsString();
			if (errorMessage.contains("user with this dni already exists.")) {
				session.setAttribute("userapi", userapi);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_dni_unique";
			} else if (errorMessage.contains("user with this email already exists.")) {
				session.setAttribute("userapi", userapi);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_email_unique";
			} else {
				return errorMessage;
			}
		}

	}

	private boolean isAnyFieldEmpty(UserApi userapi) {
		return userapi.getNombre().isEmpty()
				|| userapi.getApellido().isEmpty()
				|| userapi.getEmail().isEmpty()
				|| userapi.getDni() == null
				|| userapi.getTelefono() == null
				|| userapi.getDireccion().isEmpty()
				|| userapi.getPassword().isEmpty();
	}

	private String getFirstEmptyField(UserApi userapi) {
		if (userapi.getNombre().isEmpty()) {
			return "nombre";
		} else if (userapi.getApellido().isEmpty()) {
			return "apellido";
		} else if (userapi.getEmail().isEmpty()) {
			return "email";
		}  else if (null == userapi.getDni()) {
			return "dni";
		} else if (userapi.getTelefono() == null) {
			return "telefono";
		} else if (userapi.getDireccion().isEmpty()) {
			return "direccion";
		} else if (userapi.getPassword().isEmpty()) {
			return "password";
		}
		return "";
	}
}

