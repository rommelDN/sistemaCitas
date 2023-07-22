package com.healthylife.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.TriajeAPi;
import com.healthylife.model.UserApi;
import com.healthylife.model.ApiIP.API;
import com.healthylife.service.CitaApiService;
import com.healthylife.service.HorarioApiService;
import com.healthylife.service.TriajeApiService;
import com.healthylife.service.UserApiService;

@Controller
@RequestMapping("/healthylife")
public class AsistenteControlador {
	// Cambiar ip de Internet si no funiona
	API api = new API();

	@Autowired
	private UserApiService userApiService;
	@Autowired
	private HorarioApiService horarioApiService;
	@Autowired
	private CitaApiService citaApiService;
	@Autowired
	private TriajeApiService triajeApiService;

	@GetMapping("/asistente")
	public String home(CitaAPI citaapi, Model model, HttpServletRequest request, Authentication authentication,
	   @RequestParam(required = false) String triaje_success) {

		if (triaje_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "El triaje se agrego correctamente");
		}

		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		// Listar citas por ID
		List<CitaAPI> listarCitas = citaApiService.ListarAllCita();
		Collections.sort(listarCitas, Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());
		Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores

		for (CitaAPI cita : listarCitas) {
			doctorIds.add(cita.getId_doctor());

		}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes

		for (CitaAPI cita : listarCitas) {
			pacienteIds.add(cita.getId_paciente());
		}
		List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));

		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));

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

	@GetMapping("/asistente/triajes")
	public String Pacientes(Model model, HttpServletRequest request, Authentication authentication) {

		UserApi user = userApiService.getUserByEmail(authentication.getName());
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

	@PostMapping("/asistente/filtrar-cita-triaje")
	public String CitasPorTriaje(@RequestParam("triaje") String triaje, Model model, HttpServletRequest request, Authentication authentication) {
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		List<CitaAPI> Citas = citaApiService.ListarAllCita();
		Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores
		for (CitaAPI cita : Citas) {
			doctorIds.add(cita.getId_doctor());
		}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes
		for (CitaAPI cita : Citas) {
			pacienteIds.add(cita.getId_paciente());
		}
		List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		
		List<CitaAPI> listarCitas = new ArrayList<>(); //Lista vacia final
		for(CitaAPI cita : Citas) {
			if(cita.isTriaje()==Boolean.parseBoolean(triaje)) {
				listarCitas.add(cita);
			}
		}

		Collections.sort(listarCitas, Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());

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
		
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		
		List<CitaAPI> Citas = citaApiService.ListarCitasByDoctor(Integer.parseInt(id_doctor));
		//Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores
		//for (CitaAPI cita : Citas) {
		//	doctorIds.add(cita.getId_doctor());
		//}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes
		for (CitaAPI cita : Citas) {
			pacienteIds.add(cita.getId_paciente());
		}
		List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<UserApi> listaDoctores = userApiService.ListarUserDoc();
		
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
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		String currentUrl = request.getRequestURI();
		
		List<CitaAPI> listarCitas = citaApiService.ListarAllCita();
		if(orden.equals("Decendente")) {
			Collections.sort(listarCitas, Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());
		}else if(orden.equals("Ascendente")) {
			Collections.sort(listarCitas, Comparator.comparing(CitaAPI::getFecha_de_cita));
		}else if(orden.equals("Todos")) {
			return "redirect:/healthylife/asistente";
		}
		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes
		for (CitaAPI cita : listarCitas) {
			pacienteIds.add(cita.getId_paciente());
		}
		List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<UserApi> listaDoctores = userApiService.ListarUserDoc();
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
	public String creatTriaje(@ModelAttribute("triajeapi") TriajeAPi triajeapi, Model model,
			HttpServletRequest request, @RequestParam("id_cita") Integer id_cita) {

		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP() + "/api/triajes/";

		Integer id_user = triajeapi.getId_user();
		Integer edad = triajeapi.getEdad();
		String tipo_sanguineo = triajeapi.getTipo_sanguineo();
		Double talla = triajeapi.getTalla();
		Double peso = triajeapi.getPeso();
		Double IMC = triajeapi.getIMC();
		Integer presion_arterial = triajeapi.getPresion_arterial();
		String nivel = triajeapi.getNivel();
		String motivo = triajeapi.getMotivo();

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date fechaCreacion = new Date();
		String fechaCreacionString = dateFormat.format(fechaCreacion);

		JSONObject json = new JSONObject();
		json.put("id_user", id_user);
		json.put("edad", edad);
		json.put("tipo_sanguineo", tipo_sanguineo);
		json.put("talla", talla);
		json.put("peso", peso);
		json.put("IMC", IMC);
		json.put("presion_arterial", presion_arterial);
		json.put("fecha", fechaCreacionString);
		json.put("nivel", nivel);
		json.put("motivo", motivo);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<String> requestEntity = new HttpEntity<>(json.toString(), headers);
		ResponseEntity<String> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.POST, requestEntity,
				String.class);
		
		
		RestTemplate restTemplateCita = new RestTemplate();
		String urlUpdate = api.getIP() + "/api/citas/"+id_cita;
		Boolean estadoTriaje = true;
		Map<String, Object> atributosActualizar = new HashMap<>();
    	atributosActualizar.put("triaje", estadoTriaje);
    	HttpHeaders headersUpdate = new HttpHeaders();
    	headersUpdate.setContentType(MediaType.APPLICATION_JSON);
    	HttpEntity<Map<String, Object>> requestEntityUpdate = new HttpEntity<>(atributosActualizar, headersUpdate);
    	restTemplateCita.put(urlUpdate, requestEntityUpdate, Void.class);
    	
		if (responseEntity.getStatusCode().is2xxSuccessful()) {
			System.out.println("El Triaje se guardó correctamente.");
			return "redirect:/healthylife/asistente?triaje_success";
		} else {
			System.out.println("Error al guardar el Triaje: " + responseEntity.getStatusCode());
		}
		return "redirect:/healthylife/asistente?triaje_success";

	}
	
	@PutMapping("/citas/{id}")
	public String actualizarCita(@PathVariable("id") Integer id, Model model) {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP() + "/api/citas/" + id;
		JSONObject json = new JSONObject();
		json.put("estado", true);
		json.put("triaje", true);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> requestEntity = new HttpEntity<>(json.toString(), headers);

		ResponseEntity<String> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.PUT, requestEntity,
				String.class);

		if (responseEntity.getStatusCode().is2xxSuccessful()) {
			System.out.println("La cita se actualizó correctamente.");
		} else {
			System.out.println("Error al actualizar la cita: " + responseEntity.getStatusCode());
		}

		return "redirect:/healthylife/asistente";

	}

	@PostMapping("/asistente/triajeDNI")
	public String TriajeDNI(@RequestParam("dni") Integer dni, Model model, HttpServletRequest request,  Authentication authentication) {
		UserApi user = userApiService.getUserByEmail(authentication.getName());
    	
    	String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
        // Listar citas por ID
		List<CitaAPI> listarCitas = citaApiService.ListarAllCita();

		Set<Integer> pacienteIds = new HashSet<>(); // Almacena los IDs únicos de los pacientes

		for (CitaAPI cita : listarCitas) {
			pacienteIds.add(cita.getId_paciente());
		}
		List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<TriajeAPi> listaTriajes = triajeApiService.ListarByDNIAlltriaje(dni);
		List<TriajeAPi> listaTriajesAll = triajeApiService.ListarAllTriajes();
		Collections.sort(listaTriajes, Comparator.comparing(TriajeAPi::getFecha).reversed());

		String currentUrl = request.getRequestURI();
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("listaTriajes", listaTriajes);
		model.addAttribute("listaPacientes", listaPacientes);
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("subtitle", "Triajes");
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/triajes.html");
		return "layout";
	}

}
