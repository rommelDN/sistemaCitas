package com.healthylife.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.DoctorApi;
import com.healthylife.model.HorarioApi;
import com.healthylife.model.RecetaApi;
import com.healthylife.model.TriajeAPi;
import com.healthylife.model.UserApi;
import com.healthylife.model.ApiIP.API;
import com.healthylife.service.CitaApiService;
import com.healthylife.service.DoctorServicio;
import com.healthylife.service.HorarioApiService;
import com.healthylife.service.RecetaApiService;
import com.healthylife.service.UserApiService;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;

import org.springframework.util.MultiValueMap;

import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;

import java.text.SimpleDateFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpEntity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Set;
import java.util.logging.Logger;

@Controller

@RequestMapping("/healthylife")
public class PacienteControlador {

	// Cambiar ip de Internet si no funiona
	API api = new API();

	// @Autowired
	// private DoctorServicio doctorServicio;

	@Autowired
	private RecetaApiService recetaApiService;
	@Autowired
	private UserApiService userApiService;
	@Autowired
	private HorarioApiService horarioApiService;
	@Autowired
	private CitaApiService citaApiService;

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

		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		// List<DoctorApi> listaDoctores = doctorServicio.Listar();
		Set<String> yourSet = new HashSet<>();
		List<UserApi> listaDoctores = userApiService.ListarUserDoc();
		List<HorarioApi> listaHorarios = horarioApiService.ListarAllHorario();

		for (UserApi doctor : listaDoctores) {
			yourSet.add(doctor.getEspecialidad());
		}

		String currentUrl = request.getRequestURI();
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("idPaciente", user.getId());

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("doctores", listaDoctores);
		model.addAttribute("horarios", listaHorarios);
		model.addAttribute("nombreUsuario", nombreUsuario);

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

		List<HorarioApi> listaHorario = horarioApiService.ListarHorariosById(doctorId);

		UserApi user = userApiService.getUserByEmail(authentication.getName());
		UserApi doctor = userApiService.findByid(doctorId);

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
	public String horarios(@ModelAttribute("citaapi") @Validated CitaAPI citaapimodel, Model model, BindingResult result, HttpSession session) {

		// Validar campos vacios
		if (result.hasErrors() || isAnyFieldEmpty(citaapimodel)) {
			String firstEmptyField = getFirstEmptyField(citaapimodel);
			return "redirect:/healthylife/paciente?error_field=" + firstEmptyField;
		}

		// Validar fecha anterior a la fecha actual
		Date date = citaapimodel.getFecha_de_cita();
		Instant instant = date.toInstant();
		LocalDate citaDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate currentDate = LocalDate.now();

		if (citaDate.isBefore(currentDate)) {
			return "redirect:/healthylife/paciente?error_date";
		}

		Integer doctorId = citaapimodel.getId_doctor();
		Date citaDateTime = citaapimodel.getFecha_de_cita();
		session.setAttribute("doctorId", doctorId);
		session.setAttribute("citaDateTime", citaDateTime);
		return "redirect:/healthylife/paciente/horario";

	}

	@PostMapping("/guardar-cita")
	public String guardarCita(@ModelAttribute("citaapi") @Validated CitaAPI citaapi,
		  @RequestParam("date_cita") String dateCita, Model model) {

		List<UserApi> listaDoctores = userApiService.ListarUserDoc();
		model.addAttribute("doctores", listaDoctores);

		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP() + "/api/citas/";

		Integer id_paciente = citaapi.getId_paciente();
		Integer id_doctor = citaapi.getId_doctor();
		Date fechaCreacion = new Date();

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		String fechaCreacionString = dateFormat.format(fechaCreacion);

		System.out.println(dateCita);
		System.out.println(fechaCreacionString);

		JSONObject json = new JSONObject();
		json.put("id_paciente", id_paciente);
		json.put("id_doctor", id_doctor);
		json.put("estado", false);
		json.put("fecha_cita_creada", fechaCreacionString);
		json.put("fecha_de_cita", dateCita);
		json.put("triaje", false);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> requestEntity = new HttpEntity<>(json.toString(), headers);

		ResponseEntity<String> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.POST, requestEntity,
				String.class);

		if (responseEntity.getStatusCode().is2xxSuccessful()) {
			System.out.println("La cita se guardó correctamente.");
		} else {
			System.out.println("Error al guardar la cita: " + responseEntity.getStatusCode());
		}

		return "redirect:/healthylife/paciente/citas?create_success";
	}

	@GetMapping("/paciente/citas")
	public String citas(Model model, HttpServletRequest request, Authentication authentication,
		@RequestParam(required = false) String create_success,
		@RequestParam(required = false) String delete_success) {

		if (create_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "La cita se registro correctamente");
		}

		if (delete_success != null) {
			model.addAttribute("showNotificationWarning", true);
			model.addAttribute("notificationMessage", "La cita se cancelo correctamente");
		}

		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		// Listar citas por ID
		List<CitaAPI> listaCitas = citaApiService.ListarByidAllcitas(user.getId());
		listaCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());

		// Obtener lista de doctores por ID
		Set<Integer> doctorIds = userApiService.espCita(listaCitas);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("yourSet", yourSet);

		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/citas.html");
		return "layout";

	}

	@GetMapping("/paciente/recetas")
	public String recetas(RecetaApi recetaapi, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		//lista recetas
		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		List<CitaAPI> listaCitas = citaApiService.ListarByidAllcitas(user.getId());
		List<UserApi> doctores = userApiService.ListarUserDoc();

		// Obtener lista de doctores por ID
		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("doctores", doctores);
		model.addAttribute("listaRecetas", listaRecetas);

		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis recetas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/recetas.html");
		return "layout";
	}

	@PostMapping("/paciente/filtrar-cita-especialidad")
	public String filtrarcitasEspecialidad(@RequestParam("especialidad") String especialidad, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		List<CitaAPI> listaCitas = citaApiService.CitasByEspecialidadAndPaciente(especialidad, user.getId());
		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);
		listaCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("your", listaRecetas);
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/citas.html");
		return "layout";
	}

	@PostMapping("/paciente/filtrar-cita-estado")
	public String filtrarCitasEstado(@RequestParam("estado") String estado, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		List<CitaAPI> listaCitas = new ArrayList<>();
		
		List<CitaAPI> Citas = citaApiService.ListarByidAllcitas(user.getId());
		
		for(CitaAPI cita : Citas) {
			
			if(cita.isEstado()==Boolean.parseBoolean(estado)) {
				listaCitas.add(cita);
			}
		}
		
		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		listaCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/citas.html");
		return "layout";
	}
	
	@PostMapping("/paciente/filtrar-cita-triaje")
	public String filtrarCitasTriaje(@RequestParam("triaje") String triaje, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		List<CitaAPI> listaCitas = new ArrayList<>();
		
		List<CitaAPI> Citas = citaApiService.ListarByidAllcitas(user.getId());
		
		for(CitaAPI cita : Citas) {
			
			if(cita.isTriaje()==Boolean.parseBoolean(triaje)) {
				listaCitas.add(cita);
			}

		}
		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		listaCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/citas.html");
		return "layout";
	}

	@PostMapping("/paciente/filtrar-cita-fecha")
	public String filtrarCitasFecha(@RequestParam("fecha") String fecha, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		List<CitaAPI> listaCitas = citaApiService.ListarByidAllcitas(user.getId());
		
		if (fecha.equals("des")) {
	        // Orden descendente por fecha
	        listaCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());
	    } else if (fecha.equals("asc")) {
	        // Orden ascendente por fecha
	        listaCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita));
	    }

		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		model.addAttribute("yourSet", yourSet);
	    model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis citas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/citas.html");
		return "layout";
	}
	
	@PostMapping("/paciente/filtrar-receta-especialidad")
	public String FiltrarRecetaEspecialidad(@RequestParam("especialidad") String especialidad, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		List<RecetaApi> listaRecetas = recetaApiService.findByIdPacienteAndEspecialidad(user.getId(), especialidad);
		List<UserApi> doctores = userApiService.ListarUserDoc();
		List<CitaAPI> listaCitas = citaApiService.ListarAllCita();
		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("doctores", doctores);
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis recetas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/recetas.html");
		return "layout";
	}
	
	@PostMapping("/paciente/filtrar-receta-fecha")
	public String FiltrarRecetasPorFecha(@RequestParam("orden") String orden, Model model, HttpServletRequest request, Authentication authentication) {
		String currentUrl = request.getRequestURI();
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		List<RecetaApi> listaRecetas = recetaApiService.findByid_paciente(user.getId());
		List<UserApi> doctores = userApiService.ListarUserDoc();
		List<CitaAPI> listaCitas = citaApiService.ListarByidAllcitas(user.getId());
		if(orden.equals("reciente")) {
			Collections.reverse(listaRecetas);
		}else if(orden.equals("antiguo")) {
			return "redirect:/healthylife/paciente/recetas";
		}

		List<CitaAPI> listaCitasAll = citaApiService.ListarByidAllcitas(user.getId());
		Set<Integer> doctorIds = userApiService.espCita(listaCitasAll);
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		Set<String> yourSet = userApiService.espDoctor(listaDoctores);

		model.addAttribute("yourSet", yourSet);
		model.addAttribute("listaCitas", listaCitas);
		model.addAttribute("doctores", doctores);
		model.addAttribute("listaRecetas", listaRecetas);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mis recetas");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/recetas.html");
		return "layout";
	}

	//@PostMapping("/paciente-change")
	//public String change(@RequestParam("id") Integer id,
	//        @RequestParam("telefono") Integer telefono,
	//        @RequestParam("direccion") String direccion,
	//        @RequestParam("email") String email, Model model, HttpServletRequest request) {

	//	RestTemplate restTemplate = new RestTemplate();

	//	UserApi usuario = new UserApi();
	//	usuario.setId(id);
	//	usuario.setTelefono(telefono);
	//	usuario.setDireccion(direccion);
	//	usuario.setEmail(email);
		
	//	String apiUrl = api.getIP() + "/api/users/" + id;

		// Realizar la petición PUT a la API REST
	//	restTemplate.put(apiUrl, usuario);
		
		
	//	String currentUrl = request.getRequestURI();
	//	model.addAttribute("title", "Paciente");
	//	model.addAttribute("subtitle", "Mi cuenta");

	//	model.addAttribute("currentUrl", currentUrl);
	//	model.addAttribute("sidebar", "paciente/sidebar.html");
	//	model.addAttribute("content", "paciente/cuenta.html");
	//	return "redirect:/healthylife/paciente";

	//}
	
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

		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		Integer id = user.getId();
		String nombre = user.getNombre();
		String apellido = user.getApellido();
		Integer dni = user.getDni();
		String email = user.getEmail();
		String direccion = user.getDireccion();
		Integer telefono = user.getTelefono();
		String password = user.getPassword();
		String especialidad = user.getEspecialidad();
		Integer id_user = user.getId_user();
		
		UserApi usuario = new UserApi();
		usuario.setId(id);
		usuario.setNombre(nombre);
		usuario.setApellido(apellido);
		usuario.setDni(dni);
		usuario.setEmail(email);
		usuario.setDireccion(direccion);
		usuario.setTelefono(telefono);
		usuario.setPassword(password);
		usuario.setEspecialidad(especialidad);
		usuario.setId_user(id_user);
		
		
		model.addAttribute("user", usuario);
		model.addAttribute("nombreUsuario", nombreUsuario);
		String currentUrl = request.getRequestURI();
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("title", "Paciente");
		model.addAttribute("subtitle", "Mi cuenta");
		model.addAttribute("sidebar", "paciente/sidebar.html");
		model.addAttribute("content", "paciente/cuenta.html");
		return "layout";
	}
	
	@PostMapping("/paciente/update/{id}")
	public String UpdateUser(@PathVariable Integer id, @ModelAttribute UserApi user) {
		if (String.valueOf(user.getTelefono()).length() < 9) {
			return "redirect:/healthylife/paciente/cuenta?number_error";
		}
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP() + "/api/users/{id}";
		String id_user = Integer.toString(id);
		restTemplate.put(url, user,id_user);
		return "redirect:/healthylife/paciente/cuenta?edit_success";
	}

	@PostMapping("/paciente/eliminar-cita")
	public String eliminarCita(@RequestParam("citaId") Integer citaId) {
		citaApiService.delete(citaId);
		return "redirect:/healthylife/paciente/citas?delete_success";
	}

	private boolean isAnyFieldEmpty(CitaAPI citaapi) {
		return citaapi.getFecha_de_cita() == null;
	}

	private String getFirstEmptyField(CitaAPI citaapi) {
		if (citaapi.getFecha_de_cita() == null) {
			return "fecha";
		}
		return "";
	}

}
