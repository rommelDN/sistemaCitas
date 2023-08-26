package com.healthylife.service;

import java.time.LocalDate;
import java.util.List;

import com.healthylife.model.Horarios;

public interface HorariosService {
	
	public Horarios saveHorariosWithCheck(Horarios horarios);
	
	public List<Horarios>ListarAllHorario();
	public List<Horarios> ListarHorariosById(Integer id_doctor);
	
	public List<Horarios>serchHora(String searchTerm);
	public List<Horarios>searchFecha(LocalDate searchDate);
	
}
