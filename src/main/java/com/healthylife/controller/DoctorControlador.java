package com.healthylife.controller;

import com.healthylife.model.UserApi;
import com.healthylife.model.ApiIP.API;
import com.healthylife.service.UserApiService;
import jakarta.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.RecetaApi;
import com.healthylife.model.TriajeAPi;
import com.healthylife.model.UserApi;
import com.healthylife.service.CitaApiService;
import com.healthylife.service.TriajeApiService;
import com.healthylife.service.UserApiService;

@Controller
@RequestMapping("/healthylife")
public class DoctorControlador {
	API api = new API();
	@Autowired
	private CitaApiService citaApiService;
	@Autowired
	private TriajeApiService triajeApiService;
	@Autowired
	private UserApiService userApiService;

	@GetMapping("/doctor")
    public String home(CitaAPI citaapi, Model model, HttpServletRequest request, Authentication authentication,
	   @RequestParam(required = false) String recet_success) {

		if (recet_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "La receta se agrego correctamente");
		}

        UserApi user = userApiService.getUserByEmail(authentication.getName());
        String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
        //lista de citas
        
        List<CitaAPI> listarCitas = citaApiService.ListarCitasByDoctor(user.getId());
		listarCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());
        
        Set<Integer> doctorIds = new HashSet<>();
        for (CitaAPI cita : listarCitas) {
			doctorIds.add(cita.getId_doctor());
		}
        Set<Integer> pacienteIds = new HashSet<>();
        for (CitaAPI cita : listarCitas) {
			pacienteIds.add(cita.getId_paciente());
		}
        List<TriajeAPi> listaTriajes = triajeApiService.ListarAllTriajes();
        Collections.sort(listaTriajes, Comparator.comparing(TriajeAPi::getFecha).reversed());
        
        model.addAttribute("listaTriajes", listaTriajes);
        List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		//atributos de la lista de citas, doctores y pacientes
		model.addAttribute("listarCitas", listarCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaPacientes", listaPacientes);
        
        String currentUrl = request.getRequestURI();
        model.addAttribute("title", "Doctor");
        model.addAttribute("subtitle", "Inicio");
        model.addAttribute("nombreUsuario", nombreUsuario);
        model.addAttribute("currentUrl", currentUrl);
        model.addAttribute("sidebar", "doctor/sidebar.html");
        model.addAttribute("content", "doctor/index.html");
        return "layout";
    }

	@GetMapping("/doctor/triajes")
	public String triajes(Model model, HttpServletRequest request, Authentication authentication) {
		UserApi user = userApiService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
		String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;

		String currentUrl = request.getRequestURI();
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Doctor");
		model.addAttribute("subtitle", "Triajes");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "doctor/sidebar.html");
		model.addAttribute("content", "doctor/triajes.html");
		return "layout";
	}

	@PostMapping("/doctor/filtrar-citas-estado")
	public String CitasPorEstado(@RequestParam("estado") String estado,Model model,HttpServletRequest request, Authentication authentication) {
		UserApi user = userApiService.getUserByEmail(authentication.getName());
        String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
		
        List<CitaAPI> Citas = citaApiService.ListarCitasByDoctor(user.getId());
        
        Set<Integer> doctorIds = new HashSet<>();
        for (CitaAPI cita : Citas) {
			doctorIds.add(cita.getId_doctor());
		}
        Set<Integer> pacienteIds = new HashSet<>();
        for (CitaAPI cita : Citas) {
			pacienteIds.add(cita.getId_paciente());
		}
        List<TriajeAPi> listaTriajes = triajeApiService.ListarAllTriajes();
        Collections.sort(listaTriajes, Comparator.comparing(TriajeAPi::getFecha).reversed());
        
        List<CitaAPI> listarCitas = new ArrayList<>(); //Array de citas vacio
        for(CitaAPI c : Citas) {
        	if(c.isEstado()==Boolean.parseBoolean(estado)) {
        		listarCitas.add(c);
        	}else if(estado.equals("todos")) {
        		return "redirect:/healthylife/doctor";
        	}
        }

		listarCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());

        model.addAttribute("listaTriajes", listaTriajes);
        List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		//atributos de la lista de citas, doctores y pacientes
		model.addAttribute("listarCitas", listarCitas);
		model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaPacientes", listaPacientes);
        
		String currentUrl = request.getRequestURI();
        model.addAttribute("title", "Doctor");
        model.addAttribute("subtitle", "Inicio");
        model.addAttribute("nombreUsuario", nombreUsuario);
        model.addAttribute("currentUrl", currentUrl);
        model.addAttribute("sidebar", "doctor/sidebar.html");
        model.addAttribute("content", "doctor/index.html");
		return "layout";
	}
	
	@PostMapping("/doctor/filtrar-citas-fecha")
	public String CitasPorFecha(@RequestParam("fecha") String fecha,Model model,HttpServletRequest request, Authentication authentication) {
		UserApi user = userApiService.getUserByEmail(authentication.getName());
        String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
        List<CitaAPI> listarCitas = citaApiService.ListarCitasByDoctor(user.getId());
        if(fecha.equals("descendente")) {
        	listarCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita).reversed());
        }else if(fecha.equals("ascendente")) {
        	listarCitas.sort(Comparator.comparing(CitaAPI::getFecha_de_cita));
        }
        
        Set<Integer> doctorIds = new HashSet<>();
        for (CitaAPI cita : listarCitas) {
			doctorIds.add(cita.getId_doctor());
		}
        Set<Integer> pacienteIds = new HashSet<>();
        for (CitaAPI cita : listarCitas) {
			pacienteIds.add(cita.getId_paciente());
		}
        List<UserApi> listaPacientes = userApiService.findByidIn(new ArrayList<>(pacienteIds));
		List<UserApi> listaDoctores = userApiService.findByidIn(new ArrayList<>(doctorIds));
		
        List<TriajeAPi> listaTriajes = triajeApiService.ListarAllTriajes();
        Collections.sort(listaTriajes, Comparator.comparing(TriajeAPi::getFecha).reversed());
        String currentUrl = request.getRequestURI();

        model.addAttribute("listaTriajes", listaTriajes);
        model.addAttribute("listaDoctores", listaDoctores);
		model.addAttribute("listaPacientes", listaPacientes);
        model.addAttribute("listarCitas", listarCitas);
        model.addAttribute("title", "Doctor");
        model.addAttribute("subtitle", "Inicio");
        model.addAttribute("nombreUsuario", nombreUsuario);
        model.addAttribute("currentUrl", currentUrl);
        model.addAttribute("sidebar", "doctor/sidebar.html");
        model.addAttribute("content", "doctor/index.html");
		return "layout";
	}

    @PostMapping("/guardar-receta")
    public String crearReceta(@ModelAttribute("receta") RecetaApi receta, Model model, HttpServletRequest request) throws ParseException {
    	RestTemplate restTemplate = new RestTemplate();
    	String apiUrl = api.getIP() + "/api/recetas/";
    	//obtenemos valores de los atributos del objeto receta
    	Integer id_cita = receta.getId_cita();
    	String diagnostico = receta.getDiagnostico();
    	String indicaciones = receta.getIndicaciones();
    	String recomendacion = receta.getRecomendacion();
    	
    	//json object:
    	JSONObject json = new JSONObject();
    	json.put("diagnostico", diagnostico);
    	json.put("indicaciones", indicaciones);
    	json.put("recomendacion", recomendacion);
    	json.put("id_cita", id_cita);
    	
    	
    	
    	HttpHeaders headers = new HttpHeaders();
    	headers.setContentType(MediaType.APPLICATION_JSON);
    	HttpEntity<String> requestEntity = new HttpEntity<>(json.toString(), headers);
    	ResponseEntity<String> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.POST, requestEntity, String.class);
    	if (responseEntity.getStatusCode().is2xxSuccessful()) {
    		//Update Cita
    		RestTemplate restTemplateCita = new RestTemplate();
    		
    		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    		
        	String idUpdate = Integer.toString(id_cita); //Id de la cita para actualizar el estado
        	
        	
        	String urlUpdate = api.getIP() + "/api/citas/"+id_cita;
        	CitaAPI citaUpdate = citaApiService.FindCitaById(id_cita);
        	Boolean estadoU = true;

        	Map<String, Object> atributosActualizar = new HashMap<>();
        	atributosActualizar.put("estado", estadoU);


        	HttpHeaders headersUpdate = new HttpHeaders();
        	headersUpdate.setContentType(MediaType.APPLICATION_JSON);

        	HttpEntity<Map<String, Object>> requestEntityUpdate = new HttpEntity<>(atributosActualizar, headersUpdate);

        	// Envía la solicitud PATCH a la URL especificada
        	restTemplateCita.put(urlUpdate, requestEntityUpdate, Void.class);
        	
			System.out.println("La receta se guardó correctamente.");
		} else {
			System.out.println("Error al guardar la receta: " + responseEntity.getStatusCode());
		}
    	return "redirect:/healthylife/doctor?recet_success";
    }

    @PostMapping("/doctor/triajeDNI")
    public String triajeDNI(@Valid @RequestParam("dni") @NotNull Integer dni,Model model, HttpServletRequest request,  Authentication authentication) {
    	UserApi user = userApiService.getUserByEmail(authentication.getName());
    	
    	
    	String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
    	//lista triaje
    	List<TriajeAPi> listaTriajes = triajeApiService.ListarByDNIAlltriaje(dni);
    	Collections.sort(listaTriajes, Comparator.comparing(TriajeAPi::getFecha).reversed()); //ordenar por ultimo triaje
    	if(!listaTriajes.isEmpty()) { //triajes no esta vacio
    		TriajeAPi triaje = listaTriajes.get(0);
    		Integer id = triaje.getId_user();
    		UserApi u = userApiService.findByid(id);
    		model.addAttribute("user", u);
        	model.addAttribute("triaje", triaje);
        	String currentUrl = request.getRequestURI();
        	model.addAttribute("currentUrl", currentUrl);
    	}else {
    		listaTriajes = Collections.emptyList();
    	}
    	
    	model.addAttribute("nombreUsuario", nombreUsuario);
    	String currentUrl = request.getRequestURI();
    	model.addAttribute("title", "Doctor");
        model.addAttribute("subtitle", "Triajes");
    	model.addAttribute("currentUrl", currentUrl);
        model.addAttribute("sidebar", "doctor/sidebar.html");
        model.addAttribute("content", "doctor/triajes.html");
    	return "layout";
    }
}