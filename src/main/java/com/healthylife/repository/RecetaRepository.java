package com.healthylife.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Receta;

@Repository
public interface RecetaRepository  extends JpaRepository<Receta, Integer> {
	
	@Query("SELECT r FROM Receta r WHERE r.id_cita.id = :id_cita")
	Receta findByidAllRecetas (@Param("id_cita" )Integer id_cita);
	
	@Query("SELECT  r FROM  Receta r  WHERE r.id_cita.id_paciente.id = :id_paciente")
	List<Receta> findByPacienteId(@Param("id_paciente")Integer id_paciente);
	
	/* Page Receta */
	@Query("SELECT  r FROM  Receta r  WHERE r.id_cita.id_paciente.id = :id_paciente ORDER BY r.id_cita DESC")
	Page<Receta> findAllByIdPaciente(Integer id_paciente, Pageable pageable);

}
