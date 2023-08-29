package com.healthylife.controller;

import jakarta.servlet.http.HttpServletRequest;

// import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
// import org.springframework.http.HttpEntity;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.HttpMethod;
// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.text.ParseException;
// import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
// import java.util.Date;
// import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
// import java.util.Map;
import java.util.Set;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
// import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.healthylife.model.Cita;
import com.healthylife.model.Receta;
import com.healthylife.model.Triaje;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.RecetaService;
import com.healthylife.service.TriajeService;
import com.healthylife.service.UserService;


@Controller
@RequestMapping("/healthylife")
public class DoctorControlador {
	
	@Autowired
	private CitaService citaService;
	@Autowired
	private TriajeService triajeService;
	@Autowired
	private UserService userService;
	@Autowired
	private RecetaService recetaService;

	@GetMapping("/doctor")
    public String home(Cita citaapi, Model model, HttpServletRequest request, Authentication authentication,
	   	@RequestParam(required = false) String recet_success,
	   	@RequestParam(name = "page", defaultValue = "0") int page,
    	@RequestParam(name = "size", defaultValue = "6") int size) {

		if (recet_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "La receta se agrego correctamente");
		}

        Users user = userService.getUserByEmail(authentication.getName());
        String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
        //lista de citas
        
        List<Cita> listarCitas = citaService.ListarCitasByDoctor(user.getId());
		listarCitas.sort(Comparator.comparing(Cita::getFecha_de_cita).reversed());

		// PAGE
		Pageable pageable = PageRequest.of(page, size); 
		Page<Cita> citaPage = citaService.ListarByIdDoctor(user.getId(), pageable);
		model.addAttribute("citaPage", citaPage);
        
        // Set<Integer> doctorIds = new HashSet<>();
        // for (Cita cita : listarCitas) {
		// 	Users doctor = cita.getId_doctor();
		// 	Integer doctorId = doctor.getId();
		// 	doctorIds.add(doctorId);
		// }
        Set<Integer> pacienteIds = new HashSet<>();
        for (Cita cita : listarCitas) {
			Users paciente = cita.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
        List<Triaje> listaTriajes = triajeService.ListarAllTriajes();
        Collections.sort(listaTriajes, Comparator.comparing(Triaje::getFecha).reversed());
        
        model.addAttribute("listaTriajes", listaTriajes);
        List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));
		//List<Users> listaDoctores = userService.findByidIn(new ArrayList<>(doctorIds));
		//atributos de la lista de citas, doctores y pacientes
		model.addAttribute("listarCitas", listarCitas);
		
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
		Users user = userService.getUserByEmail(authentication.getName());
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
		Users user = userService.getUserByEmail(authentication.getName());
        String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
		
        List<Cita> Citas = citaService.ListarCitasByDoctor(user.getId());
        
        Set<Integer> doctorIds = new HashSet<>();
        for (Cita cita : Citas) {
        	Users doctor = cita.getId_doctor();
			Integer doctorId = doctor.getId();
			doctorIds.add(doctorId);
		}
        Set<Integer> pacienteIds = new HashSet<>();
        for (Cita cita : Citas) {
        	Users paciente = cita.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
        List<Triaje> listaTriajes = triajeService.ListarAllTriajes();
        Collections.sort(listaTriajes, Comparator.comparing(Triaje::getFecha).reversed());
        
        List<Cita> listarCitas = new ArrayList<>(); //Array de citas vacio
        for(Cita c : Citas) {
        	if(c.isEstado()==Boolean.parseBoolean(estado)) {
        		listarCitas.add(c);
        	}else if(estado.equals("todos")) {
        		return "redirect:/healthylife/doctor";
        	}
        }

		listarCitas.sort(Comparator.comparing(Cita::getFecha_de_cita).reversed());

        model.addAttribute("listaTriajes", listaTriajes);
        List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));
		List<Users> listaDoctores = userService.findByidIn(new ArrayList<>(doctorIds));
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
		Users user = userService.getUserByEmail(authentication.getName());
        String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
        List<Cita> listarCitas = citaService.ListarCitasByDoctor(user.getId());
        if(fecha.equals("descendente")) {
        	listarCitas.sort(Comparator.comparing(Cita::getFecha_de_cita).reversed());
        }else if(fecha.equals("ascendente")) {
        	listarCitas.sort(Comparator.comparing(Cita::getFecha_de_cita));
        }
        
        Set<Integer> doctorIds = new HashSet<>();
        for (Cita cita : listarCitas) {
        	Users doctor = cita.getId_doctor();
			Integer doctorId = doctor.getId();
			doctorIds.add(doctorId);
		}
        Set<Integer> pacienteIds = new HashSet<>();
        for (Cita cita : listarCitas) {
        	Users paciente = cita.getId_paciente();
			Integer pacienteId = paciente.getId();
			pacienteIds.add(pacienteId);
		}
        List<Users> listaPacientes = userService.findByidIn(new ArrayList<>(pacienteIds));
		List<Users> listaDoctores = userService.findByidIn(new ArrayList<>(doctorIds));
		
        List<Triaje> listaTriajes = triajeService.ListarAllTriajes();
        Collections.sort(listaTriajes, Comparator.comparing(Triaje::getFecha).reversed());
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
    public String crearReceta(@ModelAttribute("receta") Receta receta, Model model, HttpServletRequest request) throws ParseException {
    	
    	//obtenemos valores de los atributos del objeto receta
    	
    	
    	Cita id_cita = receta.getId_cita();
    	String diagnostico = receta.getDiagnostico();
    	String indicaciones = receta.getIndicaciones();
    	String recomendacion = receta.getRecomendacion();
    	
    	Receta newReceta = new Receta();
    	
    	newReceta.setId_cita(id_cita);
    	newReceta.setDiagnostico(diagnostico);
    	newReceta.setIndicaciones(indicaciones);
    	newReceta.setRecomendacion(recomendacion);
    	
    	recetaService.create(newReceta);
    	
    	Integer idCitaInt = id_cita.getId();
        Cita citaUpdate = citaService.FindCitaById(idCitaInt); //Id de la cita para actualizar el estado
        if(citaUpdate!=null) {
        	citaUpdate.setEstado(true);
        	citaService.create(citaUpdate);
        	
        }
    	
    	return "redirect:/healthylife/doctor?recet_success";
    }

    @PostMapping("/doctor/triajeDNI")
    public String triajeDNI(@Valid @RequestParam("dni") @NotNull Integer dni,Model model, HttpServletRequest request,  Authentication authentication) {
    	Users user = userService.getUserByEmail(authentication.getName());
    	
    	
    	String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
        String nombreUsuario = nombreUser + " " + apellidoUser;
    	//lista triaje
    	List<Triaje> listaTriajes = triajeService.ListarByDNIAlltriaje(dni);
    	Collections.sort(listaTriajes, Comparator.comparing(Triaje::getFecha).reversed()); //ordenar por ultimo triaje
    	if(!listaTriajes.isEmpty()) { //triajes no esta vacio
    		Triaje triaje = listaTriajes.get(0);
    		Users id = triaje.getId_user();
    		Integer id1 = id.getId();
    		Users u = userService.findByid(id1);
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