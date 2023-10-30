package com.healthylife.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Horarios;
@Repository
public interface HorariosRepository extends JpaRepository<Horarios, Integer> {
	
	@Query("SELECT h FROM Horarios h WHERE h.id_doctor.id = :id_doctor")
	List<Horarios> findAllByDoctorId(@Param("id_doctor") Integer id_doctor);
	
	@Query("SELECT h FROM Horarios h WHERE h.id_doctor.id = :id_doctor AND h.dia = :dia")
	List<Horarios> findAllByDoctorIdAndDay(@Param("id_doctor") Integer id_doctor, LocalDate dia);
	
	@Query("SELECT h FROM Horarios h " +
		       "JOIN h.id_doctor doctor " +
		       "JOIN doctor.id_esp especialidad " +
		       "WHERE doctor.nombre LIKE %:searchTerm% OR " +
		             "doctor.apellido LIKE %:searchTerm% OR " +
		             "especialidad.nom_esp LIKE %:searchTerm% OR " +
		             "h.horario_entrada LIKE %:searchTerm% OR " +
		             "h.horario_salida LIKE %:searchTerm% OR " +
		             "h.turno LIKE %:searchTerm%")
	List<Horarios> searchHoraDoc(@Param("searchTerm") String searchTerm);

	
	
	@Query("SELECT h FROM Horarios h WHERE  h.dia = :searchTerm")
	List<Horarios>searchHoraFeh(@Param("searchTerm")LocalDate searchTerm);

	/* PAGE */
	@Query("SELECT h FROM Horarios h ORDER BY h.dia")
	Page<Horarios> PageFindAll(Pageable pageable);
	
	@Query("SELECT h FROM Horarios h " +
		       "JOIN h.id_doctor doctor " +
		       "JOIN doctor.id_esp especialidad " +
		       "WHERE doctor.nombre LIKE %:searchTerm% OR " +
		             "doctor.apellido LIKE %:searchTerm% OR " +
		             "especialidad.nom_esp LIKE %:searchTerm% OR " +
		             "h.horario_entrada LIKE %:searchTerm% OR " +
		             "h.horario_salida LIKE %:searchTerm% OR " +
		             "h.turno LIKE %:searchTerm%")
	Page<Horarios> PagesearchHoraDoc(@Param("searchTerm") String searchTerm, Pageable pageable);

	
	@Query("SELECT h FROM Horarios h WHERE  h.dia = :searchTerm")
	Page<Horarios> PagesearchHoraFeh(@Param("searchTerm") LocalDate searchTerm, Pageable pageable);
	
	@Query("SELECT h FROM Horarios h WHERE h.dia = :fecha AND h.id_doctor.id = :idDoctor")
    List<Horarios> findByDiaAndIdDoctor(@Param("fecha") LocalDate fecha, @Param("idDoctor") Integer idDoctor);
	
	
}