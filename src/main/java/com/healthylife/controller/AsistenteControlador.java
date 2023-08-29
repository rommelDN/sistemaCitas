package com.healthylife.controller;

//import java.math.BigDecimal;
//import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
//import java.util.HashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
//import java.util.Map;
//import java.util.Optional;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;

//import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
//import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
//import org.springframework.web.client.RestTemplate;

import com.healthylife.model.Cita;
import com.healthylife.model.Triaje;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.HorariosService;
import com.healthylife.service.TriajeService;
import com.healthylife.service.UserService;

@Controller
@RequestMapping("/healthylife")
public class AsistenteControlador {
	

	@Autowired
	private UserService userService;
	@Autowired
	private HorariosService horarioService;
	@Autowired
	private CitaService citaService;
	@Autowired
	private TriajeService triajeService;

	@GetMapping("/asistente")
	public String home(Cita cita, Model model, HttpServletRequest request, Authentication authentication,
	   @RequestParam(required = false) String triaje_success,
	   @RequestParam(name = "page", defaultValue = "0") int page,
       @RequestParam(name = "size", defaultValue = "6") int size) {

		if (triaje_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "El triaje se agrego correctamente");
		}

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		// PAGE
		Pageable pageable = PageRequest.of(page, size); 
		Page<Cita> citaPage = citaService.ListarAllCitas(pageable);
		model.addAttribute("citaPage", citaPage);
		
		// Listar citas por ID
		List<Cita> listarCitas = citaService.ListarAllCita();
		Collections.sort(listarCitas, Comparator.comparing(Cita::getFecha_de_cita).reversed());
		Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores

		for (Cita citas : listarCitas) {
			Users doctor = citas.getId_doctor();
			Integer doctorId = doctor.getId();
			doctorIds.add(doctorId);
			
		}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes

		for (Cita citas : listarCitas) {
			Users paciente = citas.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
		List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));

		List<Users> listaDoctores = userService.findByidIn(new ArrayList<>(doctorIds));

		String currentUrl = request.getRequestURI();

		model.addAttribute("listarCitas", listarCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaPacientes", listaPacientes);
		model.addAttribute("nombreUsuario", nombreUsuario);

		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/index.html");
		return "layout";
	}

	/*
	@GetMapping("/asistente/triajes")
	public String Pacientes(Model model, HttpServletRequest request, Authentication authentication) {

		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		String currentUrl = request.getRequestURI();

		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Triajes");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/triajes.html");
		return "layout";
	}
	*/

	@PostMapping("/asistente/filtrar-cita-triaje")
	public String CitasPorTriaje(@RequestParam("triaje") String triaje, Model model, HttpServletRequest request, Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		List<Cita> Citas = citaService.ListarAllCita();
		Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores
		for (Cita cita : Citas) {
			Users doctor = cita.getId_doctor();
			Integer doctorId = doctor.getId();
			doctorIds.add(doctorId);

		}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes
		for (Cita citas : Citas) {
			Users paciente = citas.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
		List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));
		List<Users> listaDoctores = userService.findByidIn(new ArrayList<>(doctorIds));
		
		List<Cita> listarCitas = new ArrayList<>(); //Lista vacia final
		for(Cita cita : Citas) {
			if(cita.isTriaje()==Boolean.parseBoolean(triaje)) {
				listarCitas.add(cita);
			}
		}

		Collections.sort(listarCitas, Comparator.comparing(Cita::getFecha_de_cita).reversed());

		model.addAttribute("listarCitas", listarCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaPacientes", listaPacientes);
		String currentUrl = request.getRequestURI();
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/index.html");
		return "layout";
	}
	
	@PostMapping("/asistente/filtrar-cita-doctor")
	public String CitasPorDoctor(@RequestParam("id_doctor") String id_doctor, Model model, HttpServletRequest request, Authentication authentication) {
		
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		
		List<Cita> Citas = citaService.ListarCitasByDoctor(Integer.parseInt(id_doctor));
		//Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores
		//for (CitaAPI cita : Citas) {
		//	doctorIds.add(cita.getId_doctor());
		//}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes
		for (Cita citas : Citas) {
			Users paciente = citas.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
		List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));
		List<Users> listaDoctores = userService.ListarUserDoc();
		
		//model.addAttribute("doctores", listaDoctores2);
		
		model.addAttribute("listarCitas", Citas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaPacientes", listaPacientes);
		String currentUrl = request.getRequestURI();
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/index.html");
		return "layout";
	}
	
	@PostMapping("/asistente/filtrar-cita-fecha")
	public String CitasPorFecha(@RequestParam("orden") String orden, Model model, HttpServletRequest request, Authentication authentication) {
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		String currentUrl = request.getRequestURI();
		
		List<Cita> listarCitas = citaService.ListarAllCita();
		if(orden.equals("Decendente")) {
			Collections.sort(listarCitas, Comparator.comparing(Cita::getFecha_de_cita).reversed());
		}else if(orden.equals("Ascendente")) {
			Collections.sort(listarCitas, Comparator.comparing(Cita::getFecha_de_cita));
		}else if(orden.equals("Todos")) {
			return "redirect:/healthylife/asistente";
		}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes
		for (Cita cita : listarCitas) {
			Users paciente = cita.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
		List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));
		List<Users> listaDoctores = userService.ListarUserDoc();
		model.addAttribute("listaPacientes", listaPacientes);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listarCitas", listarCitas);
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/index.html");
		return "layout";
	}
	
	@PostMapping("/guardar-triaje")
	public String creatTriaje(@ModelAttribute("triaje") Triaje triaje, Model model,
			HttpServletRequest request, @RequestParam("id_cita") Integer id_cita) {


		
		
		Users id_user = triaje.getId_user();
		Integer edad = triaje.getEdad();
		String tipo_sanguineo = triaje.getTipo_sanguineo();
		Double talla = triaje.getTalla();
		Double peso = triaje.getPeso();
		Double imc = triaje.getImc();
		Integer presion_arterial = triaje.getPresion_arterial();
		String nivel = triaje.getNivel();
		String motivo = triaje.getMotivo();

		Triaje newTriaje = new Triaje();
		newTriaje.setId_user(id_user);
		newTriaje.setEdad(edad);
		newTriaje.setTipo_sanguineo(tipo_sanguineo);
		newTriaje.setTalla(talla);
		newTriaje.setPeso(peso);
		newTriaje.setImc(imc);
		newTriaje.setPresion_arterial(presion_arterial);
		newTriaje.setNivel(nivel);
		newTriaje.setMotivo(motivo);
		newTriaje.setFecha(new Date());
		triajeService.create(newTriaje);
		

		
		//Actualizar los campos estado y triaje del modelo cita al guardar un triaje
    	Cita citas = citaService.FindCitaById(id_cita);
    	if(citas !=null) {
    		citas.setTriaje(true);
    		citaService.create(citas);
    	}
		
		return "redirect:/healthylife/asistente?triaje_success";

	}
	
	@PutMapping("/citas/{id}")
	public String actualizarCita(@PathVariable("id") Integer id, Model model) {
		
		Cita citas = citaService.FindCitaById(id);
		if(citas!=null) {
			citas.setEstado(true);
			citas.setTriaje(true);
			citaService.create(citas);
		}
		
		return "redirect:/healthylife/asistente";

	}

	@GetMapping("asistente/triajes/DNI")
	public String TriajeByDNI(@RequestParam(value = "dni", required = false) Integer dni,
			Model model, 
			HttpServletRequest request,
			Authentication authentication,
			@RequestParam(name = "page", defaultValue = "0") int page,
		    @RequestParam(name = "size", defaultValue = "3") int size) {
		
		Users user = userService.getUserByEmail(authentication.getName());
    	String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
        String currentUrl = request.getRequestURI();
        
        // Page Triaje
        Pageable pageable = PageRequest.of(page, size); 
		Page<Triaje> triajePage = triajeService.PageTriajesDNI(dni, pageable);
		
		model.addAttribute("triajePage",triajePage);
        model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Triajes");
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/triajes.html");
		model.addAttribute("dni", dni);
		return "layout";
	}

}
