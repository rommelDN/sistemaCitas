package com.healthylife.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.healthylife.model.Horarios;
import com.healthylife.service.HorariosService;

@RestController
public class HorariosController {

	@Autowired
	private HorariosService horariosService;

	@PostMapping("/horarios")
    public Horarios saveHorarios(@RequestBody Horarios horarios) {
        return horariosService.saveHorariosWithCheck(horarios);
    }
	
	
	
}
