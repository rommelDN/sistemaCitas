package com.healthylife.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.healthylife.model.Horarios;

public interface HorariosService {
	
	public Horarios saveHorariosWithCheck(Horarios horarios);
	
	public List<Horarios>ListarAllHorario();
	public List<Horarios> ListarHorariosByIdAndDay(Integer id_doctor, LocalDate dia);
	public List<Horarios> ListarHorariosById(Integer id_doctor);
	
	public List<Horarios>serchHora(String searchTerm);
	public List<Horarios>searchFecha(LocalDate searchDate);
	
	public Page<Horarios> PageAllHorarios(Pageable pageable);
	public Page<Horarios> PageserchHora(String searchTerm, Pageable pageable);
	public Page<Horarios> PagesearchFecha(LocalDate searchDate, Pageable pageable);
	

	public boolean existeHorarioParaFechaYDoctor(LocalDate fecha, Integer idDoctor);

	public void eliminarHora(Integer id);
}
