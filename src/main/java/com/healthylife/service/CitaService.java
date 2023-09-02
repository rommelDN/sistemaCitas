package com.healthylife.service;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.healthylife.model.Cita;

public interface CitaService {

	public List<Cita> ListarAllCita();
	public Cita create(Cita cita);
	public List<Cita> ListarByidAllcitas(Integer id_paciente);
	//public List<Cita> ListarCitasByEspecialidad(String especialidad);
	public List<Cita> ListarCitasByDoctor(Integer id_doctor);
	//public List<Cita> CitasByEspecialidadAndPaciente(String especialidad, Integer id_paciente);
	public void delete(Integer citaId);
	public Cita FindCitaById(Integer id_cita);
	
	public Page<Cita> searchCita(String searchTerm, Pageable pageable);
	public List<Cita>searchCitaFech(Date searchDate);
	
	public Page<Cita> ListarAllCitas(Pageable pageable);
	public Page<Cita> ListarByIdPaciente(Integer id, Pageable pageable);
	public Page<Cita> ListarByIdDoctor(Integer id, Pageable pageable);
	//public Page<Cita> PageListarByEspecialidad(Integer id_doctor, Integer id_paciente, Pageable pageable);
	
	/* -------------- Filtro de citas - Pacientes ------------ */
	public Page<Cita> PageCitasByEspecialidadAndUser(String especialidad, Integer id, Pageable pageable);
	public Page<Cita> PageCitasByEstadoAndUser(Boolean estado, Integer id_paciente, Pageable pageable);
	public Page<Cita> PageCitasByTriajeAndUser(Boolean triaje, Integer id_paciente, Pageable pageable);
	public Page<Cita> PageCitasByFechaDesc(Integer id_paciente, Pageable pageable);
	public Page<Cita> PageCitasByFechaAsc(Integer id_paciente, Pageable pageable);
	
}
