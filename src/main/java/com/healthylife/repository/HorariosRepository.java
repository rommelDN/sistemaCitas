package com.healthylife.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Horarios;
@Repository
public interface HorariosRepository extends JpaRepository<Horarios, Integer> {
	
	@Query("SELECT h FROM Horarios h WHERE h.id_doctor.id = :id_doctor")
	List<Horarios> findAllByDoctorId(@Param("id_doctor") Integer id_doctor);

}
