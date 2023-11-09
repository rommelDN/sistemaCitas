package com.healthylife.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import java.text.ParseException;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthylife.model.Cita;
import com.healthylife.model.HistorialCli;
import com.healthylife.model.Receta;
import com.healthylife.model.Triaje;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.HistorialCliService;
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
	@Autowired
	private HistorialCliService historialCliService;

	@GetMapping("/doctor")
    public String home(Model model, HttpServletRequest request, Authentication authentication,
		@RequestParam(required = false) String dni,
		@RequestParam(required = false) String est,
		@RequestParam(required = false) String order,
	   	@RequestParam(required = false) String recet_success,
	   	@RequestParam(name = "page", defaultValue = "0") int page,
    	@RequestParam(name = "size", defaultValue = "9") int size) {
		if (recet_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "La receta se agrego correctamente");
		}
        Users user = userService.getUserByEmail(authentication.getName());
		Pageable pageable = PageRequest.of(page, size); 
		Page<Cita> citaPage;
		//MODIFICAR
		if(est != null && !est.isEmpty()){
			citaPage = citaService.DoctorPageCitasEstado(Boolean.parseBoolean(est), user.getId(), pageable);
		}else if(dni != null && !dni.isEmpty()){
			citaPage = citaService.DoctorPageCitasByDNI(user.getId(), dni, pageable);
		}else if(order != null && !order.isEmpty()){
			if(order.equals("asc")){
				citaPage = citaService.DoctorPageCitasAsc(user.getId(), pageable);
			}else{
				citaPage = citaService.ListarByIdDoctor(user.getId(), pageable);
			}
		}else{
			citaPage = citaService.ListarByIdDoctor(user.getId(), pageable);
		}
		model.addAttribute("citaPage", citaPage);
		model.addAttribute("order", order);
		model.addAttribute("estado", est);
		model.addAttribute("dni", dni);
        model.addAttribute("title", "Doctor");
        model.addAttribute("subtitle", "Inicio");
        model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
        model.addAttribute("currentUrl", request.getRequestURI());
        model.addAttribute("sidebar", "doctor/sidebar.html");
        model.addAttribute("content", "doctor/index.html");
        return "layout";
    }
	
	@GetMapping("/doctor/hisCli")
	public String hisCli(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(required = false, value = "dni") String dni,
			@RequestParam(required = false, value = "search") String search
			) {
		Users user = userService.getUserByEmail(authentication.getName());
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("title", "Doctor");
		model.addAttribute("subtitle", "Historial Clinico");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "doctor/sidebar.html");
		model.addAttribute("content", "doctor/hisCli.html");
		
		List<HistorialCli>listHistorialInfo=historialCliService.ListarByTipoAndDNI(search,dni);
		
    	if(!listHistorialInfo.isEmpty()) {
    	    model.addAttribute("historial", listHistorialInfo.get(0));
    	     
        	model.addAttribute("dni", dni);
    	}else {
    		listHistorialInfo = Collections.emptyList();
    	}
    	
    	
    	
		return "layout";
	}

	@GetMapping("/historial/detalle/{id}")
	@ResponseBody
	public String obtenerDetalleHistorial(@PathVariable Integer id) {
	    // El valor de 'id' ya es de tipo Integer, no es necesario convertirlo nuevamente
		
		String detalle = historialCliService.obtenerDetallePorId(id);
		

	    return detalle;
	}


	@GetMapping("/doctor/triajes")
	public String triajes(Model model, HttpServletRequest request, Authentication authentication,
			@RequestParam(required = false, value = "dni") String dni) {
		Users user = userService.getUserByEmail(authentication.getName());
		model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("title", "Doctor");
		model.addAttribute("subtitle", "Triajes");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "doctor/sidebar.html");
		model.addAttribute("content", "doctor/triajes.html");
		
		List<Triaje> listaTriajes = triajeService.ListarByDNIAlltriaje(dni);
    	Collections.sort(listaTriajes, Comparator.comparing(Triaje::getFecha).reversed()); //ordenar por ultimo triaje
    	if(!listaTriajes.isEmpty()) { //triajes no esta vacio
        	model.addAttribute("triaje", listaTriajes.get(0));
        	model.addAttribute("dni", dni);
    	}else {
    		listaTriajes = Collections.emptyList();
    	}
		return "layout";
	}

    @PostMapping("/guardar-receta")
    public String crearReceta(@ModelAttribute("receta") Receta receta, Model model, HttpServletRequest request) throws ParseException {
    	Cita id_cita = receta.getId_cita();
    	Receta newReceta = new Receta();
    	newReceta.setId_cita(receta.getId_cita());
    	newReceta.setDiagnostico(receta.getDiagnostico());
    	newReceta.setIndicaciones(receta.getIndicaciones());
    	newReceta.setRecomendacion(receta.getRecomendacion());
    	recetaService.create(newReceta);
        Cita citaUpdate = citaService.FindCitaById(id_cita.getId()); //Id de la cita para actualizar el estado
        
     // Crear un objeto JSON para almacenar la información del triaje
	    JSONObject triajeJson = new JSONObject();
	    triajeJson.put("diagnostico",receta.getDiagnostico());
	    triajeJson.put("Indicaciones",receta.getIndicaciones());
	    triajeJson.put("recomendacion",receta.getRecomendacion());

	    // Crear un nuevo objeto de HistorialClinico y establecer sus valores
	    HistorialCli historialClinico = new HistorialCli();
	    historialClinico.setUser(receta.getId_cita().getId_paciente());
	    historialClinico.setFecha_registro(new Date());
	    historialClinico.setTipo_regis("Receta");
	    historialClinico.setDetalle(triajeJson.toString());

	    // Guardar el objeto de HistorialClinico
	    historialCliService.create(historialClinico);
	    
        if(citaUpdate!=null) {
        	citaUpdate.setEstado(true);
        	citaService.create(citaUpdate);
        }
    	return "redirect:/healthylife/doctor?recet_success";
    }
    
    
    
}