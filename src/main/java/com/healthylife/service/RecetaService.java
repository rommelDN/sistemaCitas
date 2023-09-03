package com.healthylife.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.healthylife.model.Receta;

public interface RecetaService {

	public List<Receta> ListasAllRecetas();
	public Receta create(Receta receta);
	public Receta ListarByidCitaAllRecetas(Integer id_cita);
	public List<Receta> findByidIn(List<Integer> idCitas);
	public List<Receta> findByid_paciente(Integer id_paciente);
	public List<Receta> findByIdPacienteAndEspecialidad(Integer id_paciente, String especialidad);
	public Page<Receta> PageByIdPaciente(Integer id_paciente, Pageable pageable);
	
	// Filtro de recetas para Pacientes
	public Page<Receta> PageRecetasFilterEsp(Integer id, String esp, Pageable pageable);

	public Page<Receta> PageRecetasOrderAsc(Integer id_pac, Pageable pageable);
}
