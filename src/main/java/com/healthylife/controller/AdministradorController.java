package com.healthylife.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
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
import org.springframework.web.bind.annotation.PathVariable;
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
	
	public static int contar(List<Users> listaUser) {
		return listaUser.size();
	}

	@GetMapping("/administrador")
	public String home(Model model, HttpServletRequest request, Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		model.addAttribute("cantEfr", contar(userService.ListarUserEfr()));
		model.addAttribute("cantDoc", contar(userService.ListarUserDoc()));
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/index.html");
		return "layout";
	}

	@GetMapping("/eliminarHorario/{id}")
	public String eliminarHorario(@PathVariable("id") Integer id, Model model) {
	        horarioService.eliminarHora(id);
	        return "redirect:/healthylife/administrador/horario?delete_succes";
	}
	@GetMapping("/administrador/horario")
	public String horarios(Model model, HttpServletRequest request, Authentication authentication,
		@RequestParam(value = "searchHorario", required = false) String searchHorario,
		@RequestParam(value = "searchDocHFh", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate searchDocHFh,
		@RequestParam(name = "page", defaultValue = "0") int page,
	    @RequestParam(name = "size", defaultValue = "10") int size,
		//@RequestParam(required = false) String delete_error,
		@RequestParam(required = false) String delete_succes,
	    @RequestParam(required = false) String error_field,
		@RequestParam(required = false) String error_fechas,
		@RequestParam(required = false) String error_formato
		) {
		
		

		Users user = userService.getUserByEmail(authentication.getName());

		Page<Horarios> listaHoraUsers;
		if(searchHorario != null) {
			listaHoraUsers = horarioService.PageserchHora(searchHorario, PageRequest.of(page, size));
		}else if (searchDocHFh != null){
			listaHoraUsers = horarioService.PagesearchFecha(searchDocHFh, PageRequest.of(page, size));
		}else {
			listaHoraUsers = horarioService.PageAllHorarios(PageRequest.of(page, size));
		}
		
		model.addAttribute("listaHoraUsers", listaHoraUsers);
		model.addAttribute("searchHorario", searchHorario);
		model.addAttribute("searchDocHFh", searchDocHFh);
		
		List<Users> doctores = userService.ListarUserDoc();
		Set<String> yourSet = new HashSet<>();
		List<Users> lista = userService.ListarUserDoc();
		for (Users doctor : lista) {
			yourSet.add(doctor.getId_esp().getNom_esp());
		}
		/*if (delete_error != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "Existen Citas Con este Horario, No se puede Eliminar");
		}*/
		if (delete_succes != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Horario Eliminado Correctamente");
		}
		
		if (error_field != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "El campo " + error_field + " esta vacio");
		}
		if (error_fechas != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "El campo " + error_fechas + " esta vacio");
		}
		if (error_formato != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "El campo " + error_formato + " esta vacio");
		}
		
		model.addAttribute("yourSet", yourSet);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("doctores", doctores);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Horarios");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/horarios.html");
		return "layout";
	}

	@PostMapping("/administrador/crear-horario")
	public String saveHorarios(@Validated @ModelAttribute("hora") Horarios hora,
			HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "fechasHorario", required = false) List<LocalDate> fechasHorario, Model model,
			BindingResult result, HttpSession session) {

		
			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmptyH(hora)) {
				String firstEmptyField = getFirstEmptyFieldH(hora);
				session.setAttribute("horaapi", hora);
				session.setAttribute("fechasHorario", fechasHorario);
				return "redirect:/healthylife/administrador/horario?error_field=" + firstEmptyField;
			}
			// Validar la lista de fechas
			if (fechasHorario == null || fechasHorario.isEmpty()) {
				session.setAttribute("fechasHorario", fechasHorario);
				return "redirect:/healthylife/administrador/horario?error_fechas" + fechasHorario;

			}

			if (!hora.getHorario_entrada().matches("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")
					|| !hora.getHorario_salida().matches("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")) {
				return "redirect:/healthylife/administrador/horario?error_formato";
			}

			Users id_dotor = hora.getId_doctor();
			String horario_entrada = hora.getHorario_entrada();
			String horario_salida = hora.getHorario_salida();
			String turno = hora.getTurno();

			Integer idDoctor = id_dotor.getId();

			for (LocalDate fecha : fechasHorario) {
				if (!horarioService.existeHorarioParaFechaYDoctor(fecha, idDoctor)) {
					Horarios newHorario = new Horarios();
					newHorario.setHorario_entrada(horario_entrada);
					newHorario.setHorario_salida(horario_salida);
					newHorario.setTurno(turno);
					newHorario.setDia(fecha);
					newHorario.setId_doctor(id_dotor);

					// Guarda el horario en la base de datos utilizando horarioService
					horarioService.saveHorariosWithCheck(newHorario);
				} else {
					return "redirect:/healthylife/administrador/horario?error_HorarioExiste="+fecha ;
				}
			}

			return "redirect:/healthylife/administrador/horario";

	}
	@GetMapping("/eliminarEsp/{id}")
	public String eliminarEsp(@PathVariable("id") Integer id, Model model) {
			List<Users> users = userService.ListarAllUser();
			Especialidad esp = especialidadService.FindById(id);
			Boolean estado = false; //estado para verificar si es posible eliminar la especialidad
			for(Users u : users) {
				if(u.getId_esp() != null && esp != null) {
					if(u.getId_esp().getNom_esp().equals(esp.getNom_esp())) { //si existe un usario con esa esp. el estado es true 
						estado = true;
					}
				}
			}
			if(estado == true) { //si estado es true no se puedo eliminar
				return "redirect:/healthylife/administrador/especialidad?error_usercontains_esp";
			}else { //eliminar
				especialidadService.eliminarEsp(id);
				return "redirect:/healthylife/administrador/especialidad?delete_succes"; 
			}
	}
	

	@GetMapping("/administrador/especialidad")
	public String especialidad(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchEsp", required = false) String searchEsp,
			@RequestParam(required = false) String error,
			@RequestParam(required = false) String save,
			@RequestParam(required = false) String delete_succes,
			@RequestParam(required = false) String campoVacio,
			@RequestParam(required = false, value = "id") Integer id,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size) {
		Users user = userService.getUserByEmail(authentication.getName());
		
		if(id != null) {
			Especialidad esp =  especialidadService.FindById(id);
			model.addAttribute("especialidad_edit", esp);
		}
		
		if (delete_succes != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Especialidad Eliminada Correctamente");
		}
		if (campoVacio != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "Campos Vacios.");
		}
		if (error != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "La especialidad ya existe.");
		}else if(save != null){
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Especialidad creada exitosamente.");
		}
		Page<Especialidad> listaEsps;
		if(searchEsp == null) {
			listaEsps = especialidadService.PageEspecialidad(PageRequest.of(page, size));
		}else {
			listaEsps = especialidadService.serchEspecialidad(searchEsp, PageRequest.of(page, size));
		}
		model.addAttribute("listaEsps", listaEsps);
		model.addAttribute("searchEsp", searchEsp);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Especialidad");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/especialidad.html");
		return "layout";
	}
	
	@PostMapping("/administrador/crear-esp")
	public String regisEsp(@Validated @ModelAttribute("esps") Especialidad esps,BindingResult bindingResult, Model model) {
		
		if (bindingResult.hasErrors()) {
	        return "redirect:/healthylife/administrador/especialidad?error";
	    }
		
		if (esps.getNom_esp() == null || esps.getNom_esp().isEmpty()) {
	        return "redirect:/healthylife/administrador/especialidad?campoVacio";
	    }
		
		Optional<Especialidad> especialidad = especialidadService.VerifyNombEsp(esps.getNom_esp());
		if(especialidad.isPresent()) {
			return "redirect:/healthylife/administrador/especialidad?error";
		}else {
			especialidadService.create(esps);
			return "redirect:/healthylife/administrador/especialidad?save";
		}	
	}
	
	@PostMapping("/administrador/edit/esp")
	public String editEsp(@Validated @ModelAttribute("esps") Especialidad esps,BindingResult bindingResult, Model model) {
		
		if (bindingResult.hasErrors()) {
	        return "redirect:/healthylife/administrador/especialidad?error";
	    }
		
		if (esps.getNom_esp() == null || esps.getNom_esp().isEmpty()) {
	        return "redirect:/healthylife/administrador/especialidad?campoVacio";
	    }
		
		Optional<Especialidad> especialidad = especialidadService.VerifyNombEsp(esps.getNom_esp());
		if(especialidad.isPresent()) {
			return "redirect:/healthylife/administrador/especialidad?error";
		}else {
			especialidadService.create(esps);
			return "redirect:/healthylife/administrador/especialidad?editado";
		}	
	}
	
	@GetMapping("/eliminarUsDoc/{id}")
	public String eliminarUsuarioDoc(@PathVariable("id") Integer id, Model model) {
		List<Cita> citas = citaService.ListarAllCita();
		Users doctor = userService.findByid(id);
		Boolean estado = false;
		for(Cita c : citas) {
			if(c.getId_doctor().getEmail().equals(doctor.getEmail())) {
				estado = true;
			}
		}
		if(estado == true) {
			return "redirect:/healthylife/administrador/doctores?exist_cita_with_doctor";
		}else {
			userService.eliminarUser(id);
			return "redirect:/healthylife/administrador/doctores?delete_success";
		}
	}
	
	
	@GetMapping("/administrador/doctores")
	public String doctor(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchDoc", required = false) String searchDoc,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size,
	        @RequestParam(required = false) String error_field,
			@RequestParam(required = false) String error_email_unique,
			@RequestParam(required = false) String error_dni_unique,
			@RequestParam(required = false) String id_esp_not_present, 
			@RequestParam(required = false) String error_dni,
			@RequestParam(required = false) String delete_succes,
			@RequestParam(required = false) String error_phone, 
			@RequestParam(required = false) String error_password,
			@RequestParam(required = false) String save) {

		Users user = userService.getUserByEmail(authentication.getName());
		String nombreUsuario = user.getNombre() + " " + user.getApellido();

		Pageable pageable = PageRequest.of(page, size);
		Page<Users> listaUsers;
		
		if(searchDoc == null) {
			
			listaUsers = userService.PageUserDoc(pageable);
			model.addAttribute("listaUsers", listaUsers);
		}else {
			listaUsers = userService.serchUsersDoc(searchDoc, pageable);
			model.addAttribute("listaUsers", listaUsers);
		}

		List<Especialidad> listaEsps = especialidadService.ListarAllEsp();
		model.addAttribute("listaEsps", listaEsps);
		model.addAttribute("searchDoc", searchDoc);
		
		if (delete_succes != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Usuario Doctor Eliminado Correctamente");
		}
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
		if (id_esp_not_present != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "Campo Especialidad Vacio");
		}
		if (error_password != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "Las contraseñas no coinciden");
		}
		if(save != null){
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Doctor agregado exitosamente.");
		}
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
		String nombreUsuario = user.getNombre() + " " + user.getApellido();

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
	        @RequestParam(name = "size", defaultValue = "10") int size) {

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

	@PostMapping("/administrador/crear-doctor")
	public String regisDoc(@Validated @ModelAttribute("users") Users users,
			@RequestParam(required = false) String id_esp, @RequestParam("repeat_password") String r_password,
			BindingResult result, Model model, HttpSession session) {
		

			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmpty(users) || id_esp == null || id_esp.isEmpty()) {
				String firstEmptyField = getFirstEmptyField(users);
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/doctores?error_field=" + firstEmptyField;
			}

			TipoUser tipoUser = new TipoUser();
			tipoUser.setId(1);

			// Crear un encriptador BCrypt
			BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

			Users newUser = new Users();
			newUser.setNombre(users.getNombre());
			newUser.setApellido(users.getApellido());
			newUser.setDni(users.getDni());
			newUser.setEmail(users.getEmail());
			newUser.setDireccion(users.getDireccion());
			newUser.setId_esp(especialidadService.FindById(Integer.parseInt(id_esp)));
			newUser.setTelefono(users.getTelefono());
			newUser.setFecha_registro(new Date());
			newUser.setPassword(passwordEncoder.encode(users.getPassword()));
			newUser.setId_tipouser(tipoUser);

			// Validar el número de teléfono
			if (String.valueOf(users.getTelefono()).length() < 9) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/doctores?error_phone";
			}

			// Validar el DNI
			if (String.valueOf(users.getDni()).length() < 8) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/doctores?error_dni";
			}

			// Validar contraseñas
			if (!r_password.equals(users.getPassword())) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/doctores?error_password";
			}
			
			Users searchUserEmail = userService.getUserByEmail(users.getEmail());
			Optional<Users> searchUserDNI = userService.findBydniUnique(users.getDni());
			
			if(searchUserEmail != null) { //si devuelve un objeto es porque si existe anteriormente.
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/doctores?error_email_unique";
			}else if(searchUserDNI.isPresent()) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/doctores?error_dni_unique";
			}
			userService.create(newUser);
			return "redirect:/healthylife/administrador/doctores?save";	

		

	}
	
	@GetMapping("/eliminarUsEfr/{id}")
	public String eliminarUsuarioEfr(@PathVariable("id") Integer id, Model model) {
	    userService.eliminarUser(id);
	    
	    return "redirect:/healthylife/administrador/enfermeras?delete_success";
	}

	@GetMapping("/administrador/enfermeras")
	public String enfermeras(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(value = "searchEfr", required = false) String searchEfr,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size,
	        @RequestParam(required = false) String error_field,
			@RequestParam(required = false) String error_email_unique,
			@RequestParam(required = false) String error_dni_unique,
			@RequestParam(required = false) String id_esp_not_present, 
			@RequestParam(required = false) String error_dni,
			@RequestParam(required = false) String delete_succes,
			@RequestParam(required = false) String error_phone, 
			@RequestParam(required = false) String error_password,
			@RequestParam(required = false) String error_especialidad,
			@RequestParam(required = false) String save) {

		Users user = userService.getUserByEmail(authentication.getName());
	
		Pageable pageable = PageRequest.of(page, size);
		Page<Users> ListaUserEfr;
		
		if(searchEfr == null) {
			
			ListaUserEfr = userService.PageUserEfr(pageable);
			model.addAttribute("listaUsers", ListaUserEfr);
		}else {
			ListaUserEfr = userService.serchUsersEfr(searchEfr, pageable);
			model.addAttribute("listaUsers", ListaUserEfr);
		}
		if (delete_succes != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Usuario Enfermera Eliminado Correctamente");
		}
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
		if (id_esp_not_present != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "Campo Especialidad Vacio");
		}
		if (error_password != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "Las contraseñas no coinciden");
		}
		if (error_especialidad != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "Campo Especialidad Vacio");
		}
		if(save != null){
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "Enfermera agregada exitosamente.");
		}

		model.addAttribute("listaEsps",especialidadService.ListarAllEsp());
		model.addAttribute("searchEfr", searchEfr);
		model.addAttribute("ListaUserEfr", ListaUserEfr);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Enfermeras");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/enfermeras.html");
		return "layout";
	}

	@PostMapping("/administrador/crear-enfermera")
	public String regisEfr(@Validated @ModelAttribute("users") Users users,
			@RequestParam("repeat_password") String r_password, BindingResult result, Model model,
			HttpSession session) {

		

			// Validar campos vacios
			if (result.hasErrors() || isAnyFieldEmpty(users)) {
				String firstEmptyField = getFirstEmptyField(users);
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_field=" + firstEmptyField;
			}
			if(users.getId_esp()==null) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_especialidad";
			}

			TipoUser tipoUser = new TipoUser();
			tipoUser.setId(2);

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
			newUser.setId_esp(users.getId_esp());

			// Validar el número de teléfono
			if (String.valueOf(users.getTelefono()).length() < 9) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_phone";
			}

			// Validar el DNI
			if (String.valueOf(users.getDni()).length() < 8) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_dni";
			}

			// Validar contraseñas
			if (!r_password.equals(users.getPassword())) {
				session.setAttribute("userapi", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_password";
			}
			
			Users searchUserEmail = userService.getUserByEmail(users.getEmail());
			Optional<Users> searchUserDNI = userService.findBydniUnique(users.getDni());
			
			if(searchUserEmail != null) { //si devuelve un objeto es porque si existe anteriormente.
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_email_unique";
			}else if(searchUserDNI.isPresent()) {
				session.setAttribute("users", users);
				session.setAttribute("r_password", r_password);
				return "redirect:/healthylife/administrador/enfermeras?error_dni_unique";
			}
			
			userService.create(newUser);
			return "redirect:/healthylife/administrador/enfermeras?save";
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
	
	private boolean isAnyFieldEmptyH(Horarios hora) {
		return hora.getId_doctor() == null || hora.getHorario_entrada().isEmpty() || hora.getHorario_salida().isEmpty() || hora.getTurno().isEmpty();
	}

	private String getFirstEmptyFieldH(Horarios hora) {
		 if (hora.getId_doctor() == null) {
			return "Doctor";
		}else if (hora.getHorario_entrada().isEmpty()) {
			return "Hora Entrada";
		}else if (hora.getHorario_salida().isEmpty()) {
			return "Hora Salida";
		}else if (hora.getTurno().isEmpty()) {
			return "Turno";
		}
		return "";
	}

}
