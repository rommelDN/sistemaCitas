package com.healthylife.service;

import java.util.List;

import com.healthylife.model.Horarios;

public interface HorariosService {
	
	public Horarios saveHorariosWithCheck(Horarios horarios);
	
	public List<Horarios>ListarAllHorario();
	public List<Horarios> ListarHorariosById(Integer id_doctor);

}
