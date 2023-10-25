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
import org.springframework.format.annotation.DateTimeFormat;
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
import com.healthylife.model.Especialidad;
import com.healthylife.model.Horarios;
import com.healthylife.model.TipoUser;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.EspecialidadService;
import com.healthylife.service.HorariosService;
//import com.healthylife.service.TriajeService;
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
	private EspecialidadService especialidadService;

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
	public String horarios(Model model, HttpServletRequest request, Authentication authentication,
		@RequestParam(value = "searchHorario", required = false) String searchHorario,
		@RequestParam(value = "searchDocHFh", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate searchDocHFh,
		@RequestParam(name = "page", defaultValue = "0") int page,
	    @RequestParam(name = "size", defaultValue = "10") int size
		) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		String currentUrl = request.getRequestURI();
		
		Pageable pageable = PageRequest.of(page, size);
		Page<Horarios> listaHoraUsers;
		
		if(searchHorario != null) {
			listaHoraUsers = horarioService.PageserchHora(searchHorario, pageable);
			model.addAttribute("listaHoraUsers", listaHoraUsers);
		}else if (searchDocHFh != null){
			listaHoraUsers = horarioService.PagesearchFecha(searchDocHFh, pageable);
			model.addAttribute("listaHoraUsers", listaHoraUsers);
		}else {
			listaHoraUsers = horarioService.PageAllHorarios(pageable);
			model.addAttribute("listaHoraUsers", listaHoraUsers);
		}
		
		// For create : horario
		List<Users> doctores = userService.ListarUserDoc();

		Set<String> yourSet = new HashSet<>();
		List<Users> lista = userService.ListarUserDoc();
		for (Users doctor : lista) {
			yourSet.add(doctor.getId_esp().getNom_esp());
		}
		
		model.addAttribute("searchHorario", searchHorario); //parametro para buscar
		model.addAttribute("searchDocHFh", searchDocHFh);
		
		model.addAttribute("yourSet", yourSet);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("doctores", doctores);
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

	@GetMapping("/administrador/especialidad")
	public String especialidad(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchEsp", required = false) String searchEsp/*,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size*/) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		//Pageable pageable = PageRequest.of(page, size);
		//Page<Especialidad> listaEsps;
		
		/*if(searchEsp == null) {
			
			listaEsps = especialidadService.PageEspecialidad(pageable);
			model.addAttribute("listaEsps", listaEsps);
		}else {
			listaEsps = especialidadService.serchEspecialidad(searchEsp, pageable);
			model.addAttribute("listaEsps", listaEsps);
		}*/
		List<Especialidad>listaEsps = especialidadService.ListarAllEsp();
		model.addAttribute("listaEsps", listaEsps);
		model.addAttribute("searchEsp", searchEsp);
		
		String currentUrl = request.getRequestURI();
		
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Especialidad");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/especialidad.html");
		return "layout";
	}
	
	@PostMapping("/administrador/crear-esp")
	public String regisEsp(@Validated @ModelAttribute("esps") Especialidad esps,Model model) {

			String esp = esps.getNom_esp();
			
			Especialidad newEsp = new Especialidad();
			newEsp.setNom_esp(esp);

			especialidadService.create(newEsp);

			return "redirect:/healthylife/administrador/especialidad";

	}

	
	
	@GetMapping("/administrador/doctores")
	public String doctor(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchDoc", required = false) String searchDoc,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		Pageable pageable = PageRequest.of(page, size);
		Page<Users> listaUsers;
		
		if(searchDoc == null) {
			
			listaUsers = userService.PageUserDoc(pageable);
			model.addAttribute("listaUsers", listaUsers);
		}else {
			listaUsers = userService.serchUsersDoc(searchDoc, pageable);
			model.addAttribute("listaUsers", listaUsers);
		}
		List<Especialidad>listaEsps = especialidadService.ListarAllEsp();
		model.addAttribute("listaEsps",listaEsps);
		model.addAttribute("searchDoc", searchDoc);
		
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
	public String paciente(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchPac", required = false) String searchPac,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size
			) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		Pageable pageable = PageRequest.of(page, size);
		Page<Users> listaUsers;
		
		if(searchPac == null) {
			
			listaUsers = userService.PageListarUserPac(pageable);
			model.addAttribute("listaUsers", listaUsers);
		}else {
			listaUsers = userService.serchUsersPac(searchPac, pageable);
			model.addAttribute("listaUsers", listaUsers);
		}
		
		model.addAttribute("searchPac", searchPac);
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
	
	@GetMapping("/administrador/citas")
	public String listCita(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchCita", required = false) String searchCita,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "7") int size) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		Pageable pageable = PageRequest.of(page, size);
		Page<Cita> listaCita; 
		
		if(searchCita == null) {
			
			listaCita = citaService.ListarAllCitas(pageable);
			model.addAttribute("listaCita", listaCita);
		}else {
			listaCita = citaService.searchCita(searchCita, pageable);
			model.addAttribute("listaCita", listaCita);
		}
		
		model.addAttribute("searchCita", searchCita);
		String currentUrl = request.getRequestURI();
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "His.Citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/hisCitas.html");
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
	public String regisDoc(@Validated @ModelAttribute("users") Users users,@RequestParam String id_esp,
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
			String dni = users.getDni();
			String email = users.getEmail();
			String direccion = users.getDireccion();
			Integer telefono = users.getTelefono();
			String password = users.getPassword();
			
			
			Integer idEsp = Integer.parseInt(id_esp);
			Especialidad especialidad = especialidadService.FindById(idEsp) ;
			
			//String especialidad = users.getId_esp();
			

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
			newUser.setId_esp(especialidad);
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
	public String enfermeras(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchEfr", required = false) String searchEfr,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		Pageable pageable = PageRequest.of(page, size);
		Page<Users> ListaUserEfr;
		
		if(searchEfr == null) {
			
			ListaUserEfr = userService.PageUserEfr(pageable);
			model.addAttribute("listaUsers", ListaUserEfr);
		}else {
			ListaUserEfr = userService.serchUsersEfr(searchEfr, pageable);
			model.addAttribute("listaUsers", ListaUserEfr);
		}

		List<Especialidad>listaEsps = especialidadService.ListarAllEsp();
		model.addAttribute("listaEsps",listaEsps);
		String currentUrl = request.getRequestURI();
		model.addAttribute("searchEfr", searchEfr);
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
			String dni = users.getDni();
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
			newUser.setId_esp(users.getId_esp());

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
