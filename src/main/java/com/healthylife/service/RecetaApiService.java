package com.healthylife.service;

import java.util.List;

import com.healthylife.model.RecetaApi;

public interface RecetaApiService {
	
	public List<RecetaApi> ListasAllRecetas();
	public RecetaApi create(RecetaApi receta);
	public List<RecetaApi> ListarByidAllRecetas(Integer id_cita);
	public List<RecetaApi> findByidIn(List<Integer> idCitas);
	public List<RecetaApi> findByid_paciente(Integer id_paciente);
	public List<RecetaApi> findByIdPacienteAndEspecialidad(Integer id_paciente, String especialidad);
}
