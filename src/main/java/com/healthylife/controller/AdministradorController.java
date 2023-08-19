package com.healthylife.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.HorariosService;
import com.healthylife.service.TriajeService;
import com.healthylife.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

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
	private TriajeService triajeService;
	
	@GetMapping("/administrador")
	public String home(Model model,HttpServletRequest request, Authentication authentication) {
		
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		String currentUrl = request.getRequestURI();
		
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Inicio");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/index.html");
		return "layout";
		
	}
	
	@GetMapping("/administrador/horario")
	public String horarios(Model model,HttpServletRequest request, Authentication authentication) {
		
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		
		String currentUrl = request.getRequestURI();
		
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Horarios");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/horarios.html");
		return "layout";
	}
	
	@GetMapping("/administrador/doctores")
	public String doctor(Model model,HttpServletRequest request, Authentication authentication) {
		
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		
		String currentUrl = request.getRequestURI();
		
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Doctores");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/doctores.html");
		return "layout";
	}
	
	@GetMapping("/administrador/enfermeras")
	public String enfermeras(Model model,HttpServletRequest request, Authentication authentication) {
		
		Users user = userService.getUserByEmail(authentication.getName());
		String apellidoUser = user.getApellido();
        String nombreUser = user.getNombre();
		String nombreUsuario = nombreUser + " " + apellidoUser;
		
		
		String currentUrl = request.getRequestURI();
		
		model.addAttribute("nombreUsuario", nombreUsuario);
		model.addAttribute("title", "Administrador");
		model.addAttribute("subtitle", "Enfermeras");
		model.addAttribute("currentUrl", currentUrl);
		model.addAttribute("sidebar", "administrador/sidebar.html");
		model.addAttribute("content", "administrador/enfermeras.html");
		return "layout";
	}
	
	
	
	
}
