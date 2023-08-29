package com.healthylife.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;

import com.healthylife.model.Cita;
import com.healthylife.model.Horarios;
import com.healthylife.model.TipoUser;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.HorariosService;
import com.healthylife.service.TriajeService;
import com.healthylife.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Controller
@RequestMapping("/healthylife")
public class AdministradorController {

	@Autowired
	private UserService userService;
	@Autowired
	private HorariosService horarioService;
	@Autowired
	private CitaService citaService;
	@Autowired
	private TriajeService triajeService;

	@GetMapping("/administrador")
	public String home(Model model, HttpServletRequest request, Authentication authentication) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		String currentUrl = request.getRequestURI();

		List<Users> listaDoc = userService.ListarUserDoc();
		List<Users> listaEfer = userService.ListarUserEfr();
		int cantEfr = contar(listaEfer);
		int cantDoc = contar(listaDoc);
		model.addAttribute("cantEfr", cantEfr);
		model.addAttribute("cantDoc", cantDoc);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/index.html");
		return "layout";

	}

	public static int contar(List<Users> listaUser) {
		return listaUser.size();
	}

	@GetMapping("/administrador/horario")
	public String horarios(Model model, HttpServletRequest request, Authentication authentication) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		String currentUrl = request.getRequestURI();

		List<Horarios> listaHoraUsers = horarioService.ListarAllHorario();
		List<Users> doctores = userService.ListarUserDoc();

		Set<String> yourSet = new HashSet<>();
		List<Users> lista = userService.ListarUserDoc();
		for (Users doctor : lista) {
			yourSet.add(doctor.getEspecialidad());
		}
		model.addAttribute("yourSet", yourSet);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("doctores", doctores);
		model.addAttribute("listaHoraUsers", listaHoraUsers);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Horarios");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/horarios.html");
		return "layout";
	}

	@PostMapping("/administrador/crear-horario")
	public String savehorario(Model model, @Validated @ModelAttribute("hora") Horarios hora, HttpServletRequest request,
			Authentication authentication) {

		Users id_dotor = hora.getId_doctor();
		String horario_entrada = hora.getHorario_entrada();
		String horario_salida = hora.getHorario_salida();
		String turno = hora.getTurno();
		LocalDate dia = hora.getDia();

		Horarios newHorario = new Horarios();
		newHorario.setHorario_entrada(horario_entrada);
		newHorario.setHorario_salida(horario_salida);
		newHorario.setTurno(turno);
		newHorario.setDia(dia);
		newHorario.setId_doctor(id_dotor);

		horarioService.saveHorariosWithCheck(newHorario);

		return "redirect:/healthylife/administrador/horario";

	}

	@GetMapping("/administrador/doctores")
	public String doctor(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchTerm", required = false) String searchTerm,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		Pageable pageable = PageRequest.of(page, size);
		Page<Users> listaUsers;
		
		if(searchTerm == null) {
			
			listaUsers = userService.PageUserDoc(pageable);
			model.addAttribute("listaUsers", listaUsers);
		}else {
			listaUsers = userService.serchUsersDoc(searchTerm, pageable);
			model.addAttribute("listaUsers", listaUsers);
		}
		
		model.addAttribute("searchTerm", searchTerm);
		
		/* Page<Users> listasUser = userService.serchUsersDoc(searchTerm, pageable); */
		/* List<Users> listaUsers = userService.ListarUserDoc(); */

		String currentUrl = request.getRequestURI();
		
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Doctores");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/doctores.html");
		return "layout";
	}
	
	@GetMapping("/administrador/pacientes")
	public String pacienite(Model model, HttpServletRequest request, Authentication authentication) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Users> listaUsers = userService.ListarUserPac();
		

		String currentUrl = request.getRequestURI();
		model.addAttribute("listaUsers", listaUsers);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Pacientes");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/pacientes.html");
		return "layout";
	}
	
	@GetMapping("/administrador/searchpac")
	public String searchUsersP(@RequestParam("searchPac") String searchTerm, Model model,
			Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Users> listaUsers = userService.serchUsersPac(searchTerm);
		if (listaUsers.isEmpty()) {
			return "redirect:/healthylife/administrador/pacientes";
		} else {
			model.addAttribute("listaUsers", listaUsers);
		}

		model.addAttribute("subtitle", "Doctores");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/pacientes.html");
		return "layout";
	}
	@GetMapping("/administrador/citas")
	public String listCita(Model model, HttpServletRequest request, Authentication authentication) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Cita> listaUsers = citaService.ListarAllCita();
		
		String currentUrl = request.getRequestURI();
		model.addAttribute("listaUsers", listaUsers);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "His.Citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/hisCitas.html");
		return "layout";
	}

	@GetMapping("/administrador/searchcita")
	public String searchCita(@RequestParam("searchCita") String searchTerm, Model model,
			Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Cita> listasUser = citaService.searchCita(searchTerm);
		if (listasUser.isEmpty()) {
			return "redirect:/healthylife/administrador/citas";
		} else {
			model.addAttribute("listaUsers", listasUser);
		}

		model.addAttribute("subtitle", "His.Citas");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/hisCitas.html");
		return "layout";
	}
	
	
	
	
	@GetMapping("/administrador/search")
	public String searchUsersD(@RequestParam("searchDoc") String searchTerm, Model model,
			Authentication authentication,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "1") int size) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		Pageable pageable = PageRequest.of(page, size); 
		Page<Users> listasUser = userService.serchUsersDoc(searchTerm, pageable);
		if (listasUser.isEmpty()) {
			return "redirect:/healthylife/administrador/doctores";
		} else {
			model.addAttribute("listaUsers", listasUser);
		}

		model.addAttribute("subtitle", "Doctores");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/doctores.html");
		model.addAttribute("searchTerm", searchTerm);
		return "layout";
	}
	
	@GetMapping("/administrador/searchEfr")
	public String searchUsersEf(@RequestParam("searchEfr") String searchTerm, Model model,
			Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Users> ListaUserEfr = userService.serchUsersEfr(searchTerm);
		if (ListaUserEfr.isEmpty() || ListaUserEfr == null) {
			return "redirect:/healthylife/administrador/enfermeras";
		} else {
			model.addAttribute("ListaUserEfr", ListaUserEfr);
		}

		model.addAttribute("subtitle", "Enfermeras");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/enfermeras.html");
		return "layout";
	}

	@GetMapping("/administrador/searchHo")
	public String searchHorario(@RequestParam("searchDocH") String searchTerm, Model model,
			Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Horarios>listaHoraUsers = horarioService.serchHora(searchTerm);
		
		if (listaHoraUsers.isEmpty()) {
			return "redirect:/healthylife/administrador/horario";
		} else {
			model.addAttribute("listaHoraUsers", listaHoraUsers);
		}

		model.addAttribute("subtitle", "Horarios");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/horarios.html");
		return "layout";
	}
	
	@GetMapping("/administrador/searchHoFh")
	public String searcFecha(@RequestParam("searchDocHFh") String searchTerm, Model model,
			Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		LocalDate searchDate = null;
		try {
	        searchDate = LocalDate.parse(searchTerm); // Intentamos parsear searchTerm como fecha
	    } catch (DateTimeParseException e) {
	        // Si no es una fecha válida, la excepción será capturada y searchDate permanecerá en null
	    }
	    if (searchDate != null) {
	    	List<Horarios> listaHoraUsers = horarioService.searchFecha(searchDate);
	    	if(listaHoraUsers.isEmpty() || listaHoraUsers==null) {
	    		return "redirect:/healthylife/administrador/horario";
	    	}else {
	    		model.addAttribute("listaHoraUsers", listaHoraUsers);
	    	}
	    	
		}else {
			return "redirect:/healthylife/administrador/horario";
		}
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/horarios.html");
		return "layout";
	}
	
	

	@PreAuthorize("isAnonymous()")
	@GetMapping("/administrador/registrar")
	public String registro(@RequestParam(required = false) String error_field,
			@RequestParam(required = false) String error_email_unique,
			@RequestParam(required = false) String error_dni_unique, @RequestParam(required = false) String error_dni,
			@RequestParam(required = false) String error_phone, @RequestParam(required = false) String error_password,
			Model model, Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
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

		model.addAttribute("subtitle", "Doctores");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/doctores.html");
		model.addAttribute("userapi", new Users());
		return "layout";
	}

	@PostMapping("/administrador/crear-doctor")
	public String regisDoc(@Validated @ModelAttribute("users") Users users,
			@RequestParam("repeat_password") String r_password, BindingResult result, Model model,
			HttpSession session) {

		try {

			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmpty(users)) {
				String firstEmptyField = getFirstEmptyField(users);
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registrar?error_field=" + firstEmptyField;
			}

			TipoUser tipoUser = new TipoUser();
			tipoUser.setId(1);

			String nombre = users.getNombre();
			String apellido = users.getApellido();
			Integer dni = users.getDni();
			String email = users.getEmail();
			String direccion = users.getDireccion();
			String especialidad = users.getEspecialidad();
			Integer telefono = users.getTelefono();
			String password = users.getPassword();

			// Crear un encriptador BCrypt
			BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

			// Encriptar la contraseña
			String encryptedPassword = passwordEncoder.encode(password);

			Users newUser = new Users();
			newUser.setNombre(nombre);
			newUser.setApellido(apellido);
			newUser.setDni(dni);
			newUser.setEmail(email);
			newUser.setDireccion(direccion);
			newUser.setEspecialidad(especialidad);
			newUser.setTelefono(telefono);
			newUser.setFecha_registro(new Date());
			newUser.setPassword(encryptedPassword);
			newUser.setId_tipouser(tipoUser);

			// Validar el número de teléfono
			if (String.valueOf(users.getTelefono()).length() < 9) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registrar?error_phone";
			}

			// Validar el DNI
			if (String.valueOf(users.getDni()).length() < 8) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registrar?error_dni";
			}

			// Validar contraseñas
			if (!r_password.equals(users.getPassword())) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registrar?error_password";
			}

			userService.create(newUser);

			return "redirect:/healthylife/administrador/doctores";

		} catch (HttpClientErrorException.BadRequest ex) {

			// Validar dni y email unicos
			String errorMessage = ex.getResponseBodyAsString();
			if (errorMessage.contains("user with this dni already exists.")) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registrar?error_dni_unique";
			} else if (errorMessage.contains("user with this email already exists.")) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registrar?error_email_unique";
			} else {
				return errorMessage;
			}
		}

	}

	@GetMapping("/administrador/enfermeras")
	public String enfermeras(Model model, HttpServletRequest request, Authentication authentication) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<Users> ListaUserEfr = userService.ListarUserEfr();

		String currentUrl = request.getRequestURI();

		model.addAttribute("ListaUserEfr", ListaUserEfr);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Enfermeras");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/enfermeras.html");
		return "layout";
	}

	@PreAuthorize("isAnonymous()")
	@GetMapping("/administrador/registro")
	public String registrar(@RequestParam(required = false) String error_field,
			@RequestParam(required = false) String error_email_unique,
			@RequestParam(required = false) String error_dni_unique, @RequestParam(required = false) String error_dni,
			@RequestParam(required = false) String error_phone, @RequestParam(required = false) String error_password,
			Model model, Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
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

		model.addAttribute("subtitle", "Enfermeras");
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/enfermeras.html");
		model.addAttribute("userapi", new Users());
		return "layout";
	}

	@PostMapping("/administrador/crear-enfermera")
	public String regisEfr(@Validated @ModelAttribute("users") Users users,
			@RequestParam("repeat_password") String r_password, BindingResult result, Model model,
			HttpSession session) {

		try {

			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmpty(users)) {
				String firstEmptyField = getFirstEmptyField(users);
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registro?error_field=" + firstEmptyField;
			}

			TipoUser tipoUser = new TipoUser();
			tipoUser.setId(2);

			String nombre = users.getNombre();
			String apellido = users.getApellido();
			Integer dni = users.getDni();
			String email = users.getEmail();
			String direccion = users.getDireccion();
			Integer telefono = users.getTelefono();
			String password = users.getPassword();

			// Crear un encriptador BCrypt
			BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

			// Encriptar la contraseña
			String encryptedPassword = passwordEncoder.encode(password);

			Users newUser = new Users();
			newUser.setNombre(nombre);
			newUser.setApellido(apellido);
			newUser.setDni(dni);
			newUser.setEmail(email);
			newUser.setDireccion(direccion);
			newUser.setTelefono(telefono);
			newUser.setFecha_registro(new Date());
			newUser.setPassword(encryptedPassword);
			newUser.setId_tipouser(tipoUser);

			// Validar el número de teléfono
			if (String.valueOf(users.getTelefono()).length() < 9) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registro?error_phone";
			}

			// Validar el DNI
			if (String.valueOf(users.getDni()).length() < 8) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registro?error_dni";
			}

			// Validar contraseñas
			if (!r_password.equals(users.getPassword())) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registro?error_password";
			}

			userService.create(newUser);

			return "redirect:/healthylife/administrador/enfermeras";

		} catch (HttpClientErrorException.BadRequest ex) {

			// Validar dni y email unicos
			String errorMessage = ex.getResponseBodyAsString();
			if (errorMessage.contains("user with this dni already exists.")) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registro?error_dni_unique";
			} else if (errorMessage.contains("user with this email already exists.")) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/registro?error_email_unique";
			} else {
				return errorMessage;
			}
		}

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
