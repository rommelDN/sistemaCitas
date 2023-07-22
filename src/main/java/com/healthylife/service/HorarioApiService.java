package com.healthylife.service;

import java.util.List;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.HorarioApi;

public interface HorarioApiService {
	public List<HorarioApi>ListarAllHorario();

	public List<HorarioApi> ListarHorariosById(Integer id_doctor);
	
}
