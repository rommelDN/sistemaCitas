package com.healthylife.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.healthylife.model.Especialidad;

public interface EspecialidadService {
	
	public List<Especialidad> ListarAllEsp();
	public Especialidad create(Especialidad esp);
	public Especialidad FindById(Integer id_esp);
	
	/* Pagination
	public Page<Especialidad> PageEspecialidad(Pageable pageable);
	public Page<Especialidad> serchEspecialidad(String searchTerm, Pageable pageable);*/

}
