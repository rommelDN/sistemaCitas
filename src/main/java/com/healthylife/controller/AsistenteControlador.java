package com.healthylife.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.healthylife.model.Cita;
import com.healthylife.model.HistorialCli;
import com.healthylife.model.Triaje;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.HistorialCliService;
import com.healthylife.service.HorariosService;
import com.healthylife.service.TriajeService;
import com.healthylife.service.UserService;
import org.json.simple.JSONObject;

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

	@Autowired
	private HistorialCliService historialCliService;
	
	public List<Users> ListarDoctores(){
		List<Cita> citas = citaService.ListarAllCita();
		List<Users> doctores = new ArrayList<Users>();
		for(Cita c : citas){
			if(!doctores.contains(c.getId_doctor())){
				doctores.add(c.getId_doctor());
			}
		}
		return doctores;
	}

	@GetMapping("/asistente")
	public String home(Cita cita, Model model, HttpServletRequest request, Authentication authentication,
	    @RequestParam(required = false) String triaje_success,
		@RequestParam(required = false) String dni,
		@RequestParam(required = false) String doctor,
		@RequestParam(required = false) String triaje,
		@RequestParam(required = false) String order,
	    @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "6") int size) {
		if (triaje_success != null) {
			model.addAttribute("showNotificationSuccess", true);
			model.addAttribute("notificationMessage", "El triaje se agrego correctamente");
		}
		Users user = userService.getUserByEmail(authentication.getName());
		Pageable pageable = PageRequest.of(page, size); 
		Page<Cita> citaPage;
		if(dni != null && !dni.isEmpty()){
			citaPage = citaService.AsistentePageCitasByDni(dni,user.getId_esp().getId(), pageable);
		}else if(doctor != null && !doctor.isEmpty()){
			citaPage = citaService.AsistentePageCitasFilterDoctor(Integer.parseInt(doctor),user.getId_esp().getId(), pageable);
		}else if(triaje != null && !triaje.isEmpty()){
			citaPage = citaService.AsistentePageCitasFilterTriaje(Boolean.parseBoolean(triaje),user.getId_esp().getId(), pageable);
		}else if(order != null && !order.isEmpty()){
			if(order.equals("asc")){
				citaPage = citaService.AsistentePageCitasFilterAsc(user.getId_esp().getId(),pageable);
			}else if(order.equals("desc")){
				citaPage = citaService.AsistentePageCitasFilterDesc(user.getId_esp().getId(),pageable);
			}else{
				return "redirect:/healthylife/asistente";
			}
		}else{
			citaPage = citaService.ListarByIdEsp(user.getId_esp().getId(),pageable);
		}
		model.addAttribute("citaPage", citaPage);
		model.addAttribute("order", order);
		model.addAttribute("triaje", triaje);
		model.addAttribute("doctor", doctor);

		//doctores in citas
		List<Users> doctores = userService.findDoctorsIdEsp(user.getId_esp().getId());
		
		model.addAttribute("doctores", doctores);
		model.addAttribute("dni", dni);
		model.addAttribute("nombreUsuario", user.getNombre() + " " +  user.getApellido());
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", request.getRequestURI());
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/index.html");
		return "layout";
	}
	
	@PostMapping("/guardar-triaje")
	public String creatTriaje(@ModelAttribute("triaje") Triaje triaje, Model model,
		HttpServletRequest request, @RequestParam(value="id_cita") Integer id_cita) {
		Triaje newTriaje = new Triaje();
		newTriaje.setId_user(triaje.getId_user());
		newTriaje.setEdad(triaje.getEdad());
		newTriaje.setTipo_sanguineo(triaje.getTipo_sanguineo());
		newTriaje.setTalla(triaje.getTalla());
		newTriaje.setPeso(triaje.getPeso());
		newTriaje.setImc(triaje.getImc());
		newTriaje.setPresion_arterial(triaje.getPresion_arterial());
		newTriaje.setNivel(triaje.getNivel());
		newTriaje.setMotivo(triaje.getMotivo());
		newTriaje.setFecha(new Date());
		triajeService.create(newTriaje);
		//Actualizar los campos estado y triaje del modelo cita al guardar un triaje
		
		
	    
    	Cita citas = citaService.FindCitaById(id_cita);
    	
    	// Crear un objeto JSON para almacenar la información del triaje
	    JSONObject triajeJson = new JSONObject();
	    triajeJson.put("edad", triaje.getEdad());
	    triajeJson.put("tipo_sanguineo", triaje.getTipo_sanguineo());
	    triajeJson.put("talla", triaje.getTalla());
	    triajeJson.put("peso", triaje.getPeso());
	    triajeJson.put("imc", triaje.getImc());
	    triajeJson.put("presion_arterial", triaje.getPresion_arterial());
	    triajeJson.put("nivel", triaje.getNivel());
	    triajeJson.put("motivo", triaje.getMotivo());

	    // Crear un nuevo objeto de HistorialClinico y establecer sus valores
	    HistorialCli historialClinico = new HistorialCli();
	    historialClinico.setUser(triaje.getId_user());
	    historialClinico.setFecha_registro(new Date());
	    historialClinico.setTipo_regis("Triaje");
	    historialClinico.setDetalle(triajeJson.toString());

	    // Guardar el objeto de HistorialClinico
	    historialCliService.create(historialClinico);
	    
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
	public String TriajeByDNI(@RequestParam(value = "dni", required = false) String dni,Model model, HttpServletRequest request,Authentication authentication,
		@RequestParam(name = "page", defaultValue = "0") int page,
		@RequestParam(name = "size", defaultValue = "3") int size) {
		Users user = userService.getUserByEmail(authentication.getName());
        Pageable pageable = PageRequest.of(page, size); 
		Page<Triaje> triajePage = triajeService.PageTriajesDNI(dni, pageable);
		model.addAttribute("triajePage",triajePage);
        model.addAttribute("nombreUsuario", user.getNombre() + " " + user.getApellido());
		model.addAttribute("currentUrl",  request.getRequestURI());
		model.addAttribute("title", "Asistente");
		model.addAttribute("subtitle", "Triajes");
		model.addAttribute("sidebar", "asistente/sidebar.html");
		model.addAttribute("content", "asistente/triajes.html");
		model.addAttribute("dni", dni);
		return "layout";
	}
}
