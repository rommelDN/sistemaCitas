package com.healthylife.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import jakarta.validation.Valid;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import com.healthylife.model.Cita;
import com.healthylife.model.Especialidad;
import com.healthylife.model.Horarios;
import com.healthylife.model.Receta;
import com.healthylife.model.StripePaymentRequest;
import com.healthylife.model.TipoUser;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.EspecialidadService;
import com.healthylife.service.HorariosService;
import com.healthylife.service.RecetaService;
import com.healthylife.service.UserService;

import java.util.ArrayList;
import java.util.Set;


@Controller
@RequestMapping("/healthylife")
public class PacienteControlador {
	
	@Value("${stripe.api.publicKey}")
    private String publicKey;

	@Autowired
	private RecetaService recetaService;
	@Autowired
	private UserService userService;
	@Autowired
	private HorariosService horarioService;
	@Autowired
	private CitaService citaService;
	@Autowired
	private EspecialidadService especialidadService;
	
	

	@GetMapping("/paciente")
	public String home(Model model, HttpServletRequest request, Authentication authentication,
		   @RequestParam(required = false) String error_field,
		   @RequestParam(required = false) String error_date) {

		if (error_field != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "El campo " + error_field + " esta vacio");
		}

		if (error_date != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "La fecha esta desfazada");
		}

		Users user = userService.getUserByEmail(authentication.getName());
		// List<DoctorApi> listaDoctores = doctorServicio.Listar();
		//Set<String> yourSet = new HashSet<>();
		List<Users> listaDoctores = userService.ListarUserDoc();
		List<Horarios> listaHorarios = horarioService.ListarAllHorario();

		/*for (Users doctor : listaDoctores) {
			yourSet.add(doctor.getId_esp().getNom_esp());
		}*/
		List<Especialidad>yourSet=especialidadService.ListarAllEsp();

		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("idPaciente", user.getId());

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("doctores", listaDoctores);
		model.addAttribute("horarios", listaHorarios);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());

		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/index.html");

		return "layout";
	}

	@GetMapping("/paciente/horario")
	public String horarios(Model model, HttpServletRequest request, Authentication authentication,
			HttpSession session) {

		Integer doctorId = (Integer) session.getAttribute("doctorId");
		Date citaDateTime = (Date) session.getAttribute("citaDateTime");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String citaDateTimeString = sdf.format(citaDateTime);

		List<Horarios> listaHorario = horarioService.ListarHorariosById(doctorId);

		Users user = userService.getUserByEmail(authentication.getName());
		Users doctor = userService.findByid(doctorId);

		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		Integer idPac = user.getId();

		String currentUrl = request.getRequestURI();

		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Horarios");
		model.addAttribute("currentUrl", currentUrl);

		model.addAttribute("doctor", doctor);
		model.addAttribute("listaHorario", listaHorario);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("idPaciente", idPac);
		model.addAttribute("citaDateTimeString", citaDateTimeString);

		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/horarios.html");

		return "layout";
	}

	@PostMapping("/paciente/redirect-horario")
	public String horarios(@ModelAttribute("cita") @Validated Cita cita, Model model, BindingResult result, HttpSession session) {

		// Validar campos vacios
		if (result.hasErrors() || isAnyFieldEmpty(cita)) {
			String firstEmptyField = getFirstEmptyField(cita);
			return "redirect:/healthylife/paciente?error_field=" + firstEmptyField;
		}
		// Validar fecha anterior a la fecha actual
		Date date = cita.getFecha_de_cita();
		Instant instant = date.toInstant();
		LocalDate citaDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate currentDate = LocalDate.now();
		if (citaDate.isBefore(currentDate)) {
			return "redirect:/healthylife/paciente?error_date";
		}
		Users IdDOC = cita.getId_doctor();
		Integer doctorId = IdDOC.getId();
		Date citaDateTime = cita.getFecha_de_cita();
		session.setAttribute("doctorId", doctorId);
		session.setAttribute("citaDateTime", citaDateTime);
		return "redirect:/healthylife/paciente/horario";

	}
	

	@PostMapping("/guardar-cita")
	public String guardarCita(@ModelAttribute("cita") @Validated Cita cita,
		  @RequestParam("date_cita") String dateCita, Model model, Authentication authentication) {
		List<Users> listaDoctores = userService.ListarUserDoc();
		model.addAttribute("doctores", listaDoctores);
		Users user = userService.getUserByEmail(authentication.getName());
		Integer idUser = user.getId();
		Users paciente = cita.getId_paciente();
		Users doctor = cita.getId_doctor();
		if(idUser == paciente.getId()) {
			/*Cita newCita = new Cita();
			newCita.setId_paciente(id_paciente);
			newCita.setId_doctor(id_doctor);
			newCita.setEstado(false);
			newCita.setFecha_cita_creada(new Date());
			newCita.setPago_est("Sin_Pagar");

			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
			// String fechaCreacionString = dateFormat.format(fechaCreacion);
			try {
				newCita.setFecha_de_cita(dateFormat.parse(dateCita));
			} catch (ParseException e) {
				e.printStackTrace(); // Manejo apropiado del error en la conversión de la fecha
			}
			newCita.setTriaje(false);
			citaService.create(newCita);*/
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
			// String fechaCreacionString = dateFormat.format(fechaCreacion);
			try {
				model.addAttribute("date_cita",dateFormat.parse(dateCita));
			} catch (ParseException e) {
				e.printStackTrace(); // Manejo apropiado del error en la conversión de la fecha
			}
			
			model.addAttribute("id_paciente",paciente.getId().toString()); //obtenemos el id del objeto paciente
			model.addAttribute("id_doctor",doctor.getId().toString()); //obtenemos el id del objeto doctor
			
			model.addAttribute("email",authentication.getName());
			model.addAttribute("amount",12);
			model.addAttribute("productName","CitaReservada");
			model.addAttribute("publicKey", publicKey);
			return "paciente/checkout";
		}else {
			return null;
		}
	}
	
	/*@GetMapping("/")
    public String prevfrom(Model model, Authentication authentication){
		
        model.addAttribute("request", new StripePaymentRequest());
        return "paciente/prevfrom";
    }*/
	
	@PostMapping("/")
    public String showCard(@ModelAttribute @Valid StripePaymentRequest request,
                               BindingResult bindingResult,
                               Model model){
        model.addAttribute("publicKey", publicKey);
        model.addAttribute("amount", request.getAmount());
        model.addAttribute("email", request.getEmail());
        model.addAttribute("productName", request.getProductName());
        model.addAttribute("id_paciente",request.getId_paciente());
        return "paciente/checkout";
    }


	@GetMapping("/paciente/citas")
	public String citas(Model model, HttpServletRequest request, Authentication authentication,
		@RequestParam(required = false) String especialidad,
		@RequestParam(required = false) String estado,
		@RequestParam(required = false) String triaje,
		@RequestParam(required = false) String order,
		@RequestParam(required = false) String create_success,
		@RequestParam(required = false) String delete_success,
		@RequestParam(name = "page", defaultValue = "0") int page,
		@RequestParam(name = "size", defaultValue = "9") int size) {


		if (create_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "La cita se registro correctamente");
		}

		if (delete_success != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "La cita se cancelo correctamente");
		}

		String currentUrl = request.getRequestURI();
		Users user = userService.getUserByEmail(authentication.getName());
		Pageable pageable = PageRequest.of(page, size);
		
		//Parsear para filtrar
		Boolean estadoParse = Boolean.parseBoolean(estado);
		Boolean triajeParse = Boolean.parseBoolean(triaje);
		
		Page<Cita> citaPage;
		if(especialidad != null  && !especialidad.isEmpty()) {
			citaPage = citaService.PageCitasByEspecialidadAndUser(especialidad, user.getId(), pageable);
		}else if(estado != null && !estado.isEmpty()) {
			citaPage = citaService.PageCitasByEstadoAndUser(estadoParse, user.getId(), pageable);
		} else if(triaje != null && !triaje.isEmpty()) {
			citaPage = citaService.PageCitasByTriajeAndUser(triajeParse, user.getId(), pageable);
		} else if(order != null && !order.isEmpty()) {
			if(order.equals("asc")) {
				citaPage = citaService.PageCitasByFechaAsc(user.getId(), pageable);
			}else {
				citaPage = citaService.PageCitasByFechaDesc(user.getId(), pageable);
			}
		}else {
			citaPage = citaService.ListarByIdPaciente(user.getId(), pageable);
		}
		
		
		model.addAttribute("citaPage", citaPage);
		//atributos para filtrar
		model.addAttribute("especialidad", especialidad);
		model.addAttribute("estado", estado);
		model.addAttribute("triaje", triaje);
		model.addAttribute("order", order);
		
		/* Especialidades de doctores para Filtro*/ 
		List<String> especialidades = userService.listarEspecialidadPaciente(user.getId());
		model.addAttribute("especialidades",especialidades);
		model.addAttribute("currentPage", page);

		/* lista para modal de recetas */
		List<Cita> listaCitas = citaService.ListarByidAllcitas(user.getId());
		listaCitas.sort(Comparator.comparing(Cita::getFecha_de_cita).reversed());
		List<Receta> listaRecetas = recetaService.findByid_paciente(user.getId());
		
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/citas.html");
		return "layout";
	}

	@GetMapping("/paciente/recetas")
	public String recetas(Receta receta, Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(required = false) String especialidad,
			@RequestParam(required = false) String order,
			@RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "9") int size) {
		String currentUrl = request.getRequestURI();
		Users user = userService.getUserByEmail(authentication.getName());

		Pageable pageable = PageRequest.of(page, size);
		/* Page */
		Page<Receta> RecetaPage;
		
		if(especialidad != null && !especialidad.isEmpty()) {
			RecetaPage = recetaService.PageRecetasFilterEsp(user.getId(), especialidad, pageable);
		}else if (order != null && !order.isEmpty()) {
			if(order.equals("asc")){
				RecetaPage = recetaService.PageRecetasOrderAsc(user.getId(), pageable); //lista recetas asc
			}else {
				RecetaPage = recetaService.PageByIdPaciente(user.getId(), pageable); //lista recetas desc
			}
		}else {
			RecetaPage = recetaService.PageByIdPaciente(user.getId(), pageable);
		}
	
		model.addAttribute("RecetaPage", RecetaPage);
		model.addAttribute("especialidad", especialidad);
		model.addAttribute("order", order);

		// Obtener lista de doctores por ID - Obtener especialidades
		List<Cita> listaCitasAll = citaService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userService.espCita(listaCitasAll);
		List<Users> listaDoctores = userService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userService.espDoctor(listaDoctores);

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis recetas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/recetas.html");
		return "layout";
	}

	@GetMapping("/paciente/cuenta")
	public String formularioEditar(Model model,HttpServletRequest request, Authentication authentication,
	   @RequestParam(required = false) String edit_success,
	   @RequestParam(required = false) String number_error) {

		if (edit_success != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "La cuenta se modifico correctamente");
		}

		if (number_error != null) {
			model.addAttribute("showNotificationDanger", true);
			model.addAttribute("notificationMessage", "El telefono lleva 9 digitos");
		}

		Users user = userService.getUserByEmail(authentication.getName());
		
		Integer id = user.getId();
		String nombre = user.getNombre();
		String apellido = user.getApellido();
		String dni = user.getDni();
		String email = user.getEmail();
		String direccion = user.getDireccion();
		Integer telefono = user.getTelefono();
		String password = user.getPassword();
		//??
		Especialidad especialidad = user.getId_esp();
		TipoUser id_user = user.getId_tipouser();
		
		Users usuario = new Users();
		usuario.setId(id);
		usuario.setNombre(nombre);
		usuario.setApellido(apellido);
		usuario.setDni(dni);
		usuario.setEmail(email);
		usuario.setDireccion(direccion);
		usuario.setTelefono(telefono);
		usuario.setPassword(password);
		//??
		usuario.setId_esp(especialidad);
		usuario.setId_tipouser(id_user);
		
		model.addAttribute("user", usuario);
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mi cuenta");
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/cuenta.html");
		return "layout";
	}
	
	
	//MODIFICAR POSIBLEMENTE
	@PostMapping("/paciente/update/{id}")
	public String UpdateUser(@PathVariable Integer id, @ModelAttribute Users user) {
		
		
		if (String.valueOf(user.getTelefono()).length() < 9) {
			return "redirect:/healthylife/paciente/cuenta?number_error";
		}
		
		Optional<Users>optionalUser=userService.getOptional(id);
		user = optionalUser.get();
		userService.Update(user);
		return "redirect:/healthylife/paciente/cuenta?edit_success";
	}
	

	@PostMapping("/paciente/eliminar-cita")
	public String eliminarCita(@RequestParam("citaId") Integer citaId) {
		citaService.delete(citaId);
		return "redirect:/healthylife/paciente/citas?delete_success";
	}

	private boolean isAnyFieldEmpty(Cita cita) {
		return cita.getFecha_de_cita() == null;
	}

	private String getFirstEmptyField(Cita cita) {
		if (cita.getFecha_de_cita() == null) {
			return "fecha";
		}
		return "";
	}

}
