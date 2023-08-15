package com.healthylife.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Cita;

@Repository
public interface CitaRepository  extends JpaRepository<Cita, Integer>{
	
	@Query("SELECT c FROM Cita c WHERE c.id_paciente.id = :id_paciente")
	List<Cita> findAllByPacienteId(@Param("id_paciente") Integer id_paciente);
	
	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id = :id_doctor")
	List<Cita> findAllByIdDoctor(@Param("id_doctor") Integer id_doctor);

}
