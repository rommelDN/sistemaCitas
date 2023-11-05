package com.healthylife.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
	
	@Query("SELECT c FROM Cita c " +
		       "JOIN c.id_doctor doctor " +
		       "JOIN doctor.id_esp especialidad " +
		       "WHERE c.id_paciente.nombre LIKE %:searchTerm% OR " +
		             "c.id_paciente.apellido LIKE %:searchTerm% OR " +
		             "doctor.nombre LIKE %:searchTerm% OR " +
		             "doctor.apellido LIKE %:searchTerm% OR " +
		             "especialidad.nom_esp LIKE %:searchTerm%")
		Page<Cita> searchCita(@Param("searchTerm") String searchTerm, Pageable pageable);
	
	
	@Query("SELECT c FROM Cita c WHERE "+
			"c.fecha_cita_creada =:searchDate OR "+
			"c.fecha_de_cita =:searchDate ")
	List<Cita>searchCitaDate(@Param("searchDate")Date searchDate);

	/* PAGE */
	@Query("SELECT c FROM Cita c ORDER BY c.fecha_de_cita DESC")
	Page<Cita> findAll(Pageable pageable);
	
	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id_esp.id = :id_esp ORDER BY c.id DESC")
	Page<Cita> findByIdEsp(Integer id_esp, Pageable pageable); //para pacientes
	
	@Query("SELECT c FROM Cita c WHERE c.id_paciente.id = :id_paciente ORDER BY c.fecha_cita_creada DESC")
	Page<Cita> findByIdPaciente(Integer id_paciente, Pageable pageable); //para pacientes

	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id = :id_doctor AND c.triaje = true ORDER BY c.id DESC")
	Page<Cita> findByIdDoctor(@Param("id_doctor") Integer id_doctor, Pageable pageable); //para doctores
	
	// Filtrar citas por especialidad
	@Query("SELECT c FROM Cita c " +
		       "JOIN c.id_doctor doctor " +
		       "JOIN doctor.id_esp especialidad " +
		       "WHERE especialidad.nom_esp LIKE %:especialidad%")
	Page<Cita> PageCitasByEspecialidad(@Param("especialidad") String especialidad, Pageable pageable);

	
	
	// -------------filtrar citas por especialidad - paciente
	@Query("SELECT c FROM Cita c " +
		       "JOIN c.id_doctor doctor " +
		       "JOIN doctor.id_esp especialidad " +
		       "WHERE especialidad.nom_esp LIKE %:especialidad% AND " +
		             "c.id_paciente.id = :id_paciente " +
		       "ORDER BY c.fecha_cita_creada DESC")
	Page<Cita> PageCitasByEspecialidadUser(@Param("especialidad") String especialidad, @Param("id_paciente") Integer id_paciente, Pageable pageable);

	
	@Query("SELECT c FROM Cita c WHERE c.estado = :estado AND c.id_paciente.id = :id_paciente ORDER BY c.fecha_cita_creada DESC")
	Page<Cita> PageCitasByEstadoUser(@Param("estado") Boolean estado, @Param("id_paciente") Integer id_paciente, Pageable pageable);

	@Query("SELECT c FROM Cita c WHERE c.triaje = :triaje AND c.id_paciente.id = :id_paciente ORDER BY c.fecha_cita_creada DESC")
	Page<Cita> PageCitasByTriajeUser(@Param("triaje") Boolean triaje, @Param("id_paciente") Integer id_paciente, Pageable pageable);

	@Query("SELECT c FROM Cita c WHERE c.id_paciente.id = :id_paciente ORDER BY c.fecha_de_cita DESC")
	Page<Cita> PageCitasFilterFechaDesc(Integer id_paciente, Pageable pageable); 
	@Query("SELECT c FROM Cita c WHERE c.id_paciente.id = :id_paciente ORDER BY c.fecha_de_cita ASC")
	Page<Cita> PageCitasFilterFechaAsc(Integer id_paciente, Pageable pageable); 
	
	//-------------------- DOCTORES---------------------
	@Query("SELECT c FROM Cita c WHERE c.estado = :estado AND c.id_doctor.id = :id_doctor AND c.triaje = true ORDER BY c.id DESC")
	Page<Cita> DoctorPageCitasEstado( @Param("estado") Boolean estado, @Param("id_doctor") Integer id_doctor, Pageable pageable);
	
	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id = :id_doctor AND c.triaje = true AND c.triaje = true ORDER BY c.fecha_de_cita ASC")
	Page<Cita> DoctorPageCitasAsc(@Param("id_doctor") Integer id_doctor, Pageable pageable);

	// Buscar citas de pacientes por dni - DOCTOR
	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id = :id_doctor AND c.id_paciente.dni = :dni AND c.triaje = true ORDER BY c.fecha_de_cita DESC")
	Page<Cita> DoctorCitasDniUsuario(@Param("id_doctor") Integer id_doctor, @Param("dni") String dni, Pageable pageable);

	// ---------Asistente---------
	@Query("SELECT c FROM Cita c WHERE c.id_paciente.dni = :dni AND c.id_doctor.id_esp.id = :id_esp ORDER BY c.fecha_de_cita DESC")
	Page<Cita> AsistenteCitasDniPaciente(@Param("dni") String dni,Integer id_esp, Pageable pageable);

	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id_esp.id = :id_esp ORDER BY c.fecha_de_cita DESC")
	Page<Cita> AsistenteFilterCitasDesc(Integer id_esp,Pageable pageable);

	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id_esp.id = :id_esp ORDER BY c.fecha_de_cita ASC")
	Page<Cita> AsistenteFilterCitasAsc(Integer id_esp,Pageable pageable);

	@Query("SELECT c FROM Cita c WHERE c.triaje = :triaje AND c.id_doctor.id_esp.id = :id_esp ORDER BY c.fecha_de_cita DESC")
	Page<Cita> AsistenteFilterCitasTriaje(@Param("triaje") Boolean triaje,Integer id_esp, Pageable pageable);

	@Query("SELECT c FROM Cita c WHERE c.id_doctor.id = :id_doctor AND c.id_doctor.id_esp.id = :id_esp ORDER BY c.fecha_de_cita DESC")
	Page<Cita> AsistenteFilterCitasIdDoctor(@Param("id_doctor") Integer id_doctor,Integer id_esp, Pageable pageable);

	//@Query("SELECT COUNT(c) FROM Cita c WHERE c.id_horario.id = :id")
	//Integer countByHorarioId(Integer id);
}
