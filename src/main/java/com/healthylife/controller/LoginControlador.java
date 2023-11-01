package com.healthylife.controller;

import jakarta.servlet.http.HttpSession;
import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import com.healthylife.model.TipoUser;
import com.healthylife.model.Users;
import com.healthylife.service.TipoUserService;
import com.healthylife.service.UserService;

@Controller
@RequestMapping("/healthylife")
public class LoginControlador {

	@Autowired
	private UserService userService;

	@Autowired
	private TipoUserService tipoUserService;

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
	public String login(@RequestParam(required = false) String logout, @RequestParam(required = false) String error,
			@RequestParam(required = false) String rol_unknown,
			@RequestParam(required = false) String authentication_failed,
			@RequestParam(required = false) String success, Model model) {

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
	public String registro(@RequestParam(required = false) String error_field,
			@RequestParam(required = false) String error_email_unique,
			@RequestParam(required = false) String error_dni_unique, @RequestParam(required = false) String error_dni,
			@RequestParam(required = false) String error_phone, @RequestParam(required = false) String error_password,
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
		model.addAttribute("userapi", new Users());
		return "layout_login";
	}

	@PostMapping("/registrar")
	public String registerClient(@Validated @ModelAttribute("users") Users users,
			@RequestParam("repeat_password") String r_password, BindingResult result, Model model,
			HttpSession session) {


			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmpty(users)) {
				String firstEmptyField = getFirstEmptyField(users);
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_field=" + firstEmptyField;
			}

			TipoUser tipoUser = new TipoUser();
			tipoUser.setId(3);

			// Crear un encriptador BCrypt
			BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

			Users newUser = new Users();
			newUser.setNombre(users.getNombre());
			newUser.setApellido(users.getApellido());
			newUser.setDni(users.getDni());
			newUser.setEmail(users.getEmail());
			newUser.setDireccion(users.getDireccion());
			newUser.setTelefono(users.getTelefono());
			newUser.setFecha_registro(new Date());
			newUser.setPassword(passwordEncoder.encode(users.getPassword()));
			newUser.setId_tipouser(tipoUser);

			// Validar el número de teléfono
			if (String.valueOf(users.getTelefono()).length() < 9) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_phone";
			}

			// Validar el DNI
			if (String.valueOf(users.getDni()).length() < 8 ) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_dni";
			}

			// Validar contraseñas
			if (!r_password.equals(users.getPassword())) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_password";
			}
			
			
			Users searchUserEmail = userService.getUserByEmail(users.getEmail());
			Optional<Users> searchUserDNI = userService.findBydniUnique(users.getDni());
			
			if(searchUserEmail != null) { //si devuelve un objeto es porque si existe anteriormente.
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_email_unique";
			}else if(searchUserDNI.isPresent()) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/registro?error_dni_unique";
			}

			userService.create(newUser);
			return "redirect:/healthylife/login?success";
	}

	private boolean isAnyFieldEmpty(Users users) {
		return users.getNombre().isEmpty() || users.getApellido().isEmpty() || users.getEmail().isEmpty()
				|| users.getDni() == null || users.getTelefono() == null || users.getDireccion().isEmpty()
				|| users.getPassword().isEmpty();
	}

	private String getFirstEmptyField(Users users) {
		if (users.getNombre().isEmpty()) {
			return "nombre";
		} else if (users.getApellido().isEmpty()) {
			return "apellido";
		} else if (users.getEmail().isEmpty()) {
			return "email";
		} else if (null == users.getDni()) {
			return "dni";
		} else if (users.getTelefono() == null) {
			return "telefono";
		} else if (users.getDireccion().isEmpty()) {
			return "direccion";
		} else if (users.getPassword().isEmpty()) {
			return "password";
		}
		return "";
	}
}
