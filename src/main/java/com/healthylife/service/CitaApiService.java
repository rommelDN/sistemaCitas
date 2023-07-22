package com.healthylife.service;

import java.util.List;

import com.healthylife.model.CitaAPI;

public interface CitaApiService {
	public List<CitaAPI> ListarAllCita();
	public CitaAPI create(CitaAPI cita);
	public List<CitaAPI> ListarByidAllcitas(Integer id_paciente);
	public List<CitaAPI> ListarCitasByEspecialidad(String especialidad);
	public List<CitaAPI> ListarCitasByDoctor(Integer id_doctor);
	public List<CitaAPI> CitasByEspecialidadAndPaciente(String especialidad, Integer id_paciente);
	public void delete(Integer citaId);
	public CitaAPI FindCitaById(Integer id_cita);
}
